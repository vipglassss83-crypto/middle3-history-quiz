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
    MCQ,
    OX,
    SHORT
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
            val baseUrl = "[https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent](https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent)"
            val endpoint = URL("$baseUrl?key=${apiKey.trim()}")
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
            val stream = if (responseCode in 20
