package com.middle3.historyquiz

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val generator = GeminiQuizGenerator()

    private lateinit var apiKeyInput: EditText
    private lateinit var chapterSpinner: Spinner
    private lateinit var countSpinner: Spinner
    private lateinit var generateButton: Button
    private lateinit var fallbackButton: Button
    private lateinit var statusText: TextView

    private lateinit var quizCardLayout: LinearLayout
    private lateinit var progressText: TextView
    private lateinit var typeBadgeText: TextView
    private lateinit var questionText: TextView
    private lateinit var optionsRadioGroup: RadioGroup
    private lateinit var shortAnswerInput: EditText
    private lateinit var submitAnswerButton: Button
    private lateinit var feedbackText: TextView
    private lateinit var nextButton: Button

    private val chapters = listOf(
        "전체 단원 (1~3단원)",
        "1단원: 열강의 침략과 주권 수호 운동",
        "2단원: 일제의 식민지 지배와 민족 운동의 전개",
        "3단원: 현대 세계의 변화와 평화를 위한 노력"
    )
    private val counts = listOf(3, 6, 9)

    private var questions: List<QuizQuestion> = emptyList()
    private var currentIndex = 0
    private var score = 0
    private var answeredCurrent = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("quiz_prefs", MODE_PRIVATE)
        val scrollView = ScrollView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(40, 48, 40, 64)
        }

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val titleView = TextView(this).apply {
            text = "중3 역사 AI 퀴즈"
            textSize = 24f
            setTextColor(Color.BLACK)
            setPadding(0, 0, 0, 24)
        }
        rootLayout.addView(titleView)

        val apiLabel = TextView(this).apply {
            text = "Gemini API 키"
            textSize = 14f
        }
        rootLayout.addView(apiLabel)

        apiKeyInput = EditText(this).apply {
            hint = "AIza... 키 입력"
            setText(prefs.getString("gemini_api_key", "") ?: "")
            setSingleLine(true)
        }
        rootLayout.addView(apiKeyInput)

        val saveKeyButton = Button(this).apply {
            text = "API 키 저장"
            setOnClickListener {
                val key = apiKeyInput.text.toString().trim()
                prefs.edit().putString("gemini_api_key", key).apply()
                Toast.makeText(this@MainActivity, "API 키가 저장되었습니다.", Toast.LENGTH_SHORT).show()
            }
        }
        rootLayout.addView(saveKeyButton)

        val chapterLabel = TextView(this).apply {
            text = "단원 선택"
            textSize = 14f
            setPadding(0, 20, 0, 6)
        }
        rootLayout.addView(chapterLabel)

        chapterSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, chapters)
        }
        rootLayout.addView(chapterSpinner)

        val countLabel = TextView(this).apply {
            text = "문항 수 선택"
            textSize = 14f
            setPadding(0, 16, 0, 6)
        }
        rootLayout.addView(countLabel)

        countSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                counts.map { "${it}문제" }
            )
            setSelection(1) // 기본 6문제
        }
        rootLayout.addView(countSpinner)

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 20, 0, 12)
        }

        generateButton = Button(this).apply {
            text = "AI 문제 생성"
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                val key = apiKeyInput.text.toString().trim()
                prefs.edit().putString("gemini_api_key", key).apply()
                val selectedChapter = chapters[chapterSpinner.selectedItemPosition]
                val selectedCount = counts[countSpinner.selectedItemPosition]
                startAiQuiz(key, selectedChapter, selectedCount)
            }
        }

        fallbackButton = Button(this).apply {
            text = "기본 6문제 풀기"
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                loadQuestions(generator.fallbackQuestions(), "기본 샘플 6문제를 불러왔습니다.")
            }
        }

        buttonRow.addView(generateButton)
        buttonRow.addView(fallbackButton)
        rootLayout.addView(buttonRow)

        statusText = TextView(this).apply {
            text = "단원과 문항 수를 고른 뒤 AI 문제 생성을 눌러주세요."
            textSize = 14f
            setPadding(0, 8, 0, 24)
        }
        rootLayout.addView(statusText)

        quizCardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F5F7FA"))
            setPadding(28, 28, 28, 28)
            visibility = View.GONE
        }

        progressText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.DKGRAY)
        }
        typeBadgeText = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.parseColor("#1A56DB"))
            setPadding(0, 6, 0, 12)
        }
        questionText = TextView(this).apply {
            textSize = 18f
            setTextColor(Color.BLACK)
            setPadding(0, 0, 0, 18)
        }
        optionsRadioGroup = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }
        shortAnswerInput = EditText(this).apply {
            hint = "정답 키워드를 입력하세요"
            setSingleLine(true)
            visibility = View.GONE
        }
        submitAnswerButton = Button(this).apply {
            text = "정답 확인"
            setOnClickListener { checkCurrentAnswer() }
        }
        feedbackText = TextView(this).apply {
            textSize = 14f
            setPadding(0, 16, 0, 16)
            visibility = View.GONE
        }
        nextButton = Button(this).apply {
            text = "다음 문제"
            visibility = View.GONE
            setOnClickListener { moveToNextQuestion() }
        }

        quizCardLayout.addView(progressText)
        quizCardLayout.addView(typeBadgeText)
        quizCardLayout.addView(questionText)
        quizCardLayout.addView(optionsRadioGroup)
        quizCardLayout.addView(shortAnswerInput)
        quizCardLayout.addView(submitAnswerButton)
        quizCardLayout.addView(feedbackText)
        quizCardLayout.addView(nextButton)

        rootLayout.addView(quizCardLayout)
        scrollView.addView(rootLayout)
        setContentView(scrollView)
    }

    private fun startAiQuiz(apiKey: String, chapter: String, count: Int) {
        generateButton.isEnabled = false
        fallbackButton.isEnabled = false
        statusText.text = "AI가 중3 역사 문제 ${count}개를 만드는 중입니다..."

        lifecycleScope.launch {
            val result = generator.generateQuestions(apiKey, chapter, count)
            generateButton.isEnabled = true
            fallbackButton.isEnabled = true

            result.onSuccess { generated ->
                loadQuestions(generated, "AI가 ${generated.size}문제를 생성했습니다.")
            }.onFailure { err ->
                statusText.text = "AI 생성 실패 (${err.message ?: "오류"}). 기본 6문제로 전환하려면 '기본 6문제 풀기'를 누르세요."
            }
        }
    }

    private fun loadQuestions(list: List<QuizQuestion>, message: String) {
        questions = list
        currentIndex = 0
        score = 0
        statusText.text = message
        quizCardLayout.visibility = View.VISIBLE
        showQuestion(0)
    }

    private fun showQuestion(index: Int) {
        val q = questions[index]
        answeredCurrent = false

        progressText.text = "문제 ${index + 1} / ${questions.size} · ${q.chapter}"
        typeBadgeText.text = when (q.type) {
            QuestionType.MCQ -> "유형: 객관식 (4지선다)"
            QuestionType.OX -> "유형: OX 퀴즈"
            QuestionType.SHORT -> "유형: 단답형"
        }
        questionText.text = q.question

        optionsRadioGroup.removeAllViews()
        optionsRadioGroup.clearCheck()
        shortAnswerInput.text.clear()
        feedbackText.visibility = View.GONE
        nextButton.visibility = View.GONE
        submitAnswerButton.isEnabled = true

        when (q.type) {
            QuestionType.MCQ, QuestionType.OX -> {
                optionsRadioGroup.visibility = View.VISIBLE
                shortAnswerInput.visibility = View.GONE
                q.options.forEach { optionLabel ->
                    val rb = RadioButton(this).apply {
                        text = optionLabel
                        textSize = 15f
                        setPadding(8, 12, 8, 12)
                    }
                    optionsRadioGroup.addView(rb)
                }
            }
            QuestionType.SHORT -> {
                optionsRadioGroup.visibility = View.GONE
                shortAnswerInput.visibility = View.VISIBLE
            }
        }
    }

    private fun checkCurrentAnswer() {
        if (answeredCurrent || questions.isEmpty()) return
        val q = questions[currentIndex]

        val userAnswer: String? = when (q.type) {
            QuestionType.MCQ, QuestionType.OX -> {
                val checkedId = optionsRadioGroup.checkedRadioButtonId
                if (checkedId == -1) {
                    Toast.makeText(this, "보기를 하나 선택해 주세요.", Toast.LENGTH_SHORT).show()
                    return
                }
                findViewById<RadioButton>(checkedId)?.text?.toString()?.trim()
            }
            QuestionType.SHORT -> {
                val typed = shortAnswerInput.text.toString().trim()
                if (typed.isEmpty()) {
                    Toast.makeText(this, "정답을 입력해 주세요.", Toast.LENGTH_SHORT).show()
                    return
                }
                typed
            }
        }

        val normalizedUser = normalizeText(userAnswer ?: "")
        val normalizedCorrect = normalizeText(q.answer)
        val isCorrect = normalizedUser == normalizedCorrect ||
            (q.type == QuestionType.SHORT && normalizedCorrect.contains(normalizedUser) && normalizedUser.length >= 2)

        if (isCorrect) {
            score++
            feedbackText.setTextColor(Color.parseColor("#0E7A0D"))
            feedbackText.text = "정답입니다! (정답: ${q.answer})\n해설: ${q.explanation}"
        } else {
            feedbackText.setTextColor(Color.parseColor("#C81E1E"))
            feedbackText.text = "오답입니다. 정답은 '${q.answer}'입니다.\n해설: ${q.explanation}"
        }

        answeredCurrent = true
        submitAnswerButton.isEnabled = false
        feedbackText.visibility = View.VISIBLE
        nextButton.visibility = View.VISIBLE
        nextButton.text = if (currentIndex + 1 < questions.size) "다음 문제" else "결과 보기"
    }

    private fun moveToNextQuestion() {
        if (currentIndex + 1 < questions.size) {
            currentIndex++
            showQuestion(currentIndex)
        } else {
            optionsRadioGroup.visibility = View.GONE
            shortAnswerInput.visibility = View.GONE
            submitAnswerButton.visibility = View.GONE
            nextButton.visibility = View.GONE
            progressText.text = "퀴즈 완료!"
            typeBadgeText.text = ""
            questionText.text = "총 ${questions.size}문제 중 ${score}문제를 맞혔습니다."
            feedbackText.setTextColor(Color.BLACK)
            feedbackText.text = "다시 풀려면 위에서 단원과 문항 수를 고른 뒤 버튼을 눌러주세요."
            feedbackText.visibility = View.VISIBLE
        }
    }

    private fun normalizeText(input: String): String {
        return input.replace("\\s+".toRegex(), "").lowercase()
    }
}
