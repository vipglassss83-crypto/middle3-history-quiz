package com.middle3.historyquiz

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

enum class QuestionType {
    MCQ,   // 객관식 4지선다
    OX,    // OX형
    SHORT  // 단답형
}

data class QuizQuestion(
    val chapter: String,
    val type: QuestionType,
    val question: String,
    val options: List<String>,
    val answer: String,
    val explanation: String
)

class GeminiQuizGenerator {

    suspend fun generateQuestions(
        apiKey: String,
        chapter: String,
        count: Int = 6
    ): Result<List<QuizQuestion>> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("API 키를 먼저 입력해 주세요."))
        }

        val prompt = """
            너는 중학교 3학년 역사 퀴즈 출제자야.
            단원: "$chapter"
            문항 수: ${count}개 (그림/도표 없이 텍스트만으로 풀 수 있게 출제)
            유형 비율: 객관식(MCQ, 보기 4개), OX(OX, 보기 ["O", "X"]), 단답형(SHORT, 보기 [])을 골고루 섞어줘.

            반드시 아래 JSON 배열 형식으로만 응답하고, 마크다운 코드블록(```json)이나 부가 설명은 절대 붙이지 마.
            [
              {
                "chapter": "$chapter",
                "type": "MCQ",
                "question": "문제 내용",
                "options": ["보기1", "보기2", "보기3", "보기4"],
                "answer": "정답 텍스트",
                "explanation": "짧고 명확한 해설"
              }
            ]
        """.trimIndent()

        try {
            val endpoint = URL(
                "[https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$](https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$){apiKey.trim()}"
            )
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                doOutput = true
                connectTimeout = 15000
                readTimeout = 25000
            }

            val body = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject().put("responseMimeType", "application/json")
                )
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }

            val responseCode = conn.responseCode
            val stream = if (responseCode in 200..299) conn.inputStream else conn.errorStream
            val rawResponse = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            conn.disconnect()

            if (responseCode !in 200..299) {
                return@withContext Result.failure(RuntimeException("API 오류 ($responseCode):$rawResponse"))
            }

            val parsed = parseGeminiResponse(rawResponse, chapter)
            if (parsed.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("생성된 문제가 비어 있습니다."))
            }

            Result.success(parsed)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseGeminiResponse(rawResponse: String, fallbackChapter: String): List<QuizQuestion> {
        val root = JSONObject(rawResponse)
        val candidates = root.optJSONArray("candidates") ?: return emptyList()
        if (candidates.length() == 0) return emptyList()

        val parts = candidates.getJSONObject(0)
            .optJSONObject("content")
            ?.optJSONArray("parts") ?: return emptyList()
        if (parts.length() == 0) return emptyList()

        val textPayload = parts.getJSONObject(0).optString("text", "")
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val arrayStart = textPayload.indexOf('[')
        val arrayEnd = textPayload.lastIndexOf(']')
        if (arrayStart == -1 || arrayEnd <= arrayStart) return emptyList()

        val jsonArray = JSONArray(textPayload.substring(arrayStart, arrayEnd + 1))
        val result = mutableListOf<QuizQuestion>()

        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)
            val typeStr = item.optString("type", "MCQ").uppercase()
            val qType = when (typeStr) {
                "OX" -> QuestionType.OX
                "SHORT" -> QuestionType.SHORT
                else -> QuestionType.MCQ
            }

            val optionsList = mutableListOf<String>()
            val optArray = item.optJSONArray("options")
            if (optArray != null) {
                for (j in 0 until optArray.length()) {
                    optionsList.add(optArray.optString(j))
                }
            }

            val normalizedOptions = when (qType) {
                QuestionType.OX -> if (optionsList.size >= 2) optionsList else listOf("O", "X")
                QuestionType.SHORT -> emptyList()
                QuestionType.MCQ -> optionsList
            }

            val questionText = item.optString("question").trim()
            val answerText = item.optString("answer").trim()
            if (questionText.isNotEmpty() && answerText.isNotEmpty()) {
                result.add(
                    QuizQuestion(
                        chapter = item.optString("chapter", fallbackChapter).ifBlank { fallbackChapter },
                        type = qType,
                        question = questionText,
                        options = normalizedOptions,
                        answer = answerText,
                        explanation = item.optString("explanation", "해설이 제공되지 않았습니다.").trim()
                    )
                )
            }
        }
        return result
    }

    fun fallbackQuestions(): List<QuizQuestion> = listOf(
        QuizQuestion(
            chapter = "1단원: 열강의 침략과 주권 수호 운동",
            type = QuestionType.MCQ,
            question = "1876년 일본과 체결한 최초의 근대적 조약으로, 영사 재판권과 해안 측량권 등의 불평등 조항을 포함한 조약은?",
            options = listOf("조미 수호 통상 조약", "강화도 조약", "제물포 조약", "시모노세키 조약"),
            answer = "강화도 조약",
            explanation = "강화도 조약은 조선이 맺은 최초의 근대 조약이지만 치외법권(영사 재판권) 등 불평등한 내용을 담고 있습니다."
        ),
        QuizQuestion(
            chapter = "1단원: 열강의 침략과 주권 수호 운동",
            type = QuestionType.OX,
            question = "독립 협회는 관민 공동회를 열어 헌의 6조를 결의하고 자주독립과 내정 개혁을 촉구하였다.",
            options = listOf("O", "X"),
            answer = "O",
            explanation = "독립 협회는 만민 공동회와 관민 공동회를 이끌며 자주국권과 자유민권 운동을 전개했습니다."
        ),
        QuizQuestion(
            chapter = "2단원: 일제의 식민지 지배와 민족 운동의 전개",
            type = QuestionType.SHORT,
            question = "1910년대 일제가 토지 소유권을 신고제로 바꾸어 신고하지 않은 토지 등을 조선 총독부 소유로 삼은 사업은?",
            options = emptyList(),
            answer = "토지 조사 사업",
            explanation = "토지 조사 사업으로 식민 통치 기반과 재정을 확보했으나 많은 농민이 소유권을 잃고 소작농이 되었습니다."
        ),
        QuizQuestion(
            chapter = "2단원: 일제의 식민지 지배와 민족 운동의 전개",
            type = QuestionType.MCQ,
            question = "1919년 3·1 운동을 계기로 수립된 민주공화제 임시 정부는?",
            options = listOf("대한제국", "대한민국 임시 정부", "조선 건국 동맹", "신민회"),
            answer = "대한민국 임시 정부",
            explanation = "대한민국 임시 정부는 삼권 분립에 기초한 민주공화제를 채택하고 연통제·교통국을 운영했습니다."
        ),
        QuizQuestion(
            chapter = "3단원: 현대 세계의 변화와 평화를 위한 노력",
            type = QuestionType.OX,
            question = "제2차 세계 대전 이후 미국과 소련을 중심으로 냉전 체제가 형성되었다.",
            options = listOf("O", "X"),
            answer = "O",
            explanation = "자본주의 진영의 미국과 사회주의 진영의 소련이 대립하며 냉전 체제가 이어졌습니다."
        ),
        QuizQuestion(
            chapter = "3단원: 현대 세계의 변화와 평화를 위한 노력",
            type = QuestionType.SHORT,
            question = "제2차 세계 대전 이후 국제 평화와 안전 유지를 위해 1945년에 창설된 국제기구의 명칭은?",
            options = emptyList(),
            answer = "국제 연합",
            explanation = "국제 연맹의 한계를 보완하여 1945년 10월 국제 연합(UN)이 창설되었습니다."
        )
    )
}
