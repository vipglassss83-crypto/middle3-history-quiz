package com.middle3.historyquiz

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

data class HistoryQuiz(
    val question: String,
    val options: List<String>,
    val answerIndex: Int,
    val explanation: String
)

data class HistoryUnit(
    val id: Int,
    val title: String,
    val eraTag: String,
    val artTheme: String,
    val causeText: String,
    val flowText: String,
    val resultText: String,
    val quizzes: List<HistoryQuiz>
)

class MainActivity : AppCompatActivity() {

    private val units: List<HistoryUnit> = listOf(
        HistoryUnit(
            id = 1,
            title = "1단원. 흥선 대원군과 개항",
            eraTag = "19세기 후반 · 조선",
            artTheme = "OPENING",
            causeText = "서구 열강과 일본이 통상을 요구하며 무력을 앞세워 문을 열라고 압박했어요.",
            flowText = "흥선 대원군은 척화비를 세우며 통상 수교 거부 정책을 펼쳤지만, 이후 강화도 조약(1876)이 체결되며 문호가 열렸어요.",
            resultText = "최초의 근대적 조약이라는 의미가 있지만, 불평등 조약 성격이 강해 조선 경제와 주권이 흔들리는 계기가 되었어요.",
            quizzes = listOf(
                HistoryQuiz(
                    question = "1876년 조선이 일본과 맺은 최초의 근대적 조약으로, 불평등 조약 성격을 띤 것은?",
                    options = listOf("강화도 조약", "조·미 수호 통상 조약", "시모노세키 조약", "한일 병합 조약"),
                    answerIndex = 0,
                    explanation = "1876년 강화도 조약은 조선이 맺은 최초의 근대적 조약이지만, 부산 등 3개 항구 개항과 영사 재판권 등 불평등한 내용이 담겨 있어요."
                ),
                HistoryQuiz(
                    question = "흥선 대원군이 서양 세력과의 통상 반대를 알리기 위해 전국 주요 길목에 세운 것은?",
                    options = listOf("호패", "척화비", "동국지도", "대동여지도"),
                    answerIndex = 1,
                    explanation = "흥선 대원군은 서양과 통상하지 말자는 뜻을 분명히 하기 위해 척화비를 세웠어요."
                )
            )
        ),
        HistoryUnit(
            id = 2,
            title = "2단원. 근대화 운동과 동학농민운동",
            eraTag = "1884~1894 · 개혁과 항쟁",
            artTheme = "REFORM",
            causeText = "개항 이후 외국 상품 유입과 관리들의 부패로 농민 생활이 어려워지고, 급진·온건 개화파의 갈등도 깊어졌어요.",
            flowText = "갑신정변(1884)이 짧은 기간에 그친 뒤, 1894년 동학농민운동이 일어나 폐정 개혁을 요구하며 반봉건·반침략 기치를 내걸었어요.",
            resultText = "농민군의 요구가 담긴 집강소 설치와 폐정 개혁안이 추진되었고, 청·일 양국 군대가 개입하며 청일 전쟁으로 이어졌어요.",
            quizzes = listOf(
                HistoryQuiz(
                    question = "1894년 농민들이 탐관오리의 수탈과 외세 침략에 맞서 일으킨 운동은?",
                    options = listOf("갑신정변", "동학농민운동", "을미의병", "애국계몽운동"),
                    answerIndex = 1,
                    explanation = "1894년 동학농민운동은 보국안민과 제폭구민을 내세우며 부패한 정치와 외세의 침략에 맞선 대규모 농민 항쟁이에요."
                ),
                HistoryQuiz(
                    question = "동학농민운동 당시 농민군이 전라도 지역에 설치해 치안과 개혁을 맡았던 자치 기구는?",
                    options = listOf("집강소", "의정부", "통리기무아문", "독립협회"),
                    answerIndex = 0,
                    explanation = "전주 화약 이후 전라도 각 지역에 집강소를 설치해 폐정 개혁을 직접 실천하려 했어요."
                )
            )
        ),
        HistoryUnit(
            id = 3,
            title = "3단원. 일제 식민지 지배와 독립운동",
            eraTag = "1910~1945 · 국권 회복",
            artTheme = "INDEPENDENCE",
            causeText = "일제는 헌병 경찰 통치와 토지 조사 사업, 산미 증식 계획 등으로 조선의 자원과 인력을 수탈했어요.",
            flowText = "국내에서는 3·1 운동(1919)을 계기로 대한민국 임시정부가 수립되었고, 만주·연해주 등에서는 무장 독립 투쟁이 이어졌어요.",
            resultText = "각지의 독립운동은 광복의 밑거름이 되었고, 대한민국 임시정부는 민주공화제 정부로서 현대 대한민국의 법통을 이어갔어요.",
            quizzes = listOf(
                HistoryQuiz(
                    question = "1919년 전국적으로 일어나 국내외 독립운동과 대한민국 임시정부 수립의 계기가 된 사건은?",
                    options = listOf("6·10 만세 운동", "3·1 운동", "광주 학생 항일 운동", "신간회 창립"),
                    answerIndex = 1,
                    explanation = "1919년 3·1 운동은 온 국민이 참여한 독립운동으로, 이후 대한민국 임시정부가 수립되는 중요한 계기가 되었어요."
                ),
                HistoryQuiz(
                    question = "일제가 식량 부족 문제를 해결한다는 명목으로 조선의 쌀 생산량을 늘려 반출하려 한 정책은?",
                    options = listOf("산미 증식 계획", "회사령 폐지", "황국 신민화 정책", "국가 총동원법"),
                    answerIndex = 0,
                    explanation = "산미 증식 계획은 쌀 수탈을 목적으로 시행되어 오히려 조선 농민의 식량 사정을 더 어렵게 만들었어요."
                )
            )
        )
    )

    private var currentUnitIndex = 0
    private var currentQuizIndex = 0
    private var quizScore = 0
    private var answeredCurrentQuiz = false

    private lateinit var artView: HistoryArtView
    private lateinit var tvUnitBadge: TextView
    private lateinit var tvSummaryBox: TextView
    private lateinit var tvQuizProgress: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var tvExplanation: TextView
    private lateinit var optionButtons: List<Button>
    private lateinit var btnNextQuiz: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dp = resources.displayMetrics.density
        fun px(value: Int): Int = (value * dp).toInt()

        val rootScroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(245, 247, 251))
            isFillViewport = true
        }

        val mainColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(px(16), px(16), px(16), px(28))
        }
        rootScroll.addView(mainColumn)

        mainColumn.addView(TextView(this).apply {
            text = "중3 역사 한눈에 요약 + 퀴즈"
            textSize = 21f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.rgb(24, 32, 52))
        })
        mainColumn.addView(TextView(this).apply {
            text = "그림으로 흐름을 잡고, 퀴즈로 바로 확인해 보세요."
            textSize = 13f
            setTextColor(Color.rgb(92, 102, 122))
            setPadding(0, px(4), 0, px(12))
        })

        val unitRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, px(12))
        }
        units.forEachIndexed { idx, unit ->
            val tabBtn = Button(this).apply {
                text = "${unit.id}단원"
                textSize = 13f
                setTypeface(typeface, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(0, px(44), 1f).apply {
                    if (idx < units.lastIndex) marginEnd = px(8)
                }
                setOnClickListener {
                    selectUnit(idx)
                }
            }
            unitRow.addView(tabBtn)
        }
        mainColumn.addView(unitRow)

        val summaryCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(px(14), px(14), px(14), px(14))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = px(16).toFloat()
            }
        }

        tvUnitBadge = TextView(this).apply {
            textSize = 16f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.rgb(33, 64, 128))
            setPadding(0, 0, 0, px(8))
        }
        summaryCard.addView(tvUnitBadge)

        artView = HistoryArtView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                px(136)
            ).apply {
                bottomMargin = px(10)
            }
        }
        summaryCard.addView(artView)

        tvSummaryBox = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.rgb(42, 48, 60))
            setLineSpacing(px(4).toFloat(), 1.15f)
        }
        summaryCard.addView(tvSummaryBox)
        mainColumn.addView(summaryCard)

        val quizCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(px(14), px(14), px(14), px(14))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = px(16).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = px(14)
            }
        }

        tvQuizProgress = TextView(this).apply {
            textSize = 13f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.rgb(26, 115, 232))
            setPadding(0, 0, 0, px(4))
        }
        quizCard.addView(tvQuizProgress)

        tvQuestion = TextView(this).apply {
            textSize = 15f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.rgb(24, 30, 44))
            setLineSpacing(px(3).toFloat(), 1.15f)
            setPadding(0, 0, 0, px(10))
        }
        quizCard.addView(tvQuestion)

        val createdButtons = mutableListOf<Button>()
        for (i in 0 until 4) {
            val optBtn = Button(this).apply {
                textSize = 14f
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                setPadding(px(14), px(10), px(14), px(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = px(8)
                }
                setOnClickListener { handleAnswerSelected(i) }
            }
            createdButtons.add(optBtn)
            quizCard.addView(optBtn)
        }
        optionButtons = createdButtons

        tvExplanation = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.rgb(55, 65, 81))
            setLineSpacing(px(3).toFloat(), 1.15f)
            setPadding(px(10), px(10), px(10), px(10))
            background = GradientDrawable().apply {
                setColor(Color.rgb(239, 244, 255))
                cornerRadius = px(10).toFloat()
            }
            visibility = View.GONE
        }
        quizCard.addView(tvExplanation)

        btnNextQuiz = Button(this).apply {
            text = "다음 문제"
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                px(46)
            ).apply {
                topMargin = px(10)
            }
            setOnClickListener { handleNextClicked() }
        }
        quizCard.addView(btnNextQuiz)

        mainColumn.addView(quizCard)
        setContentView(rootScroll)

        selectUnit(0)
    }

    private fun selectUnit(index: Int) {
        currentUnitIndex = index.coerceIn(0, units.lastIndex)
        currentQuizIndex = 0
        quizScore = 0
        answeredCurrentQuiz = false

        val unit = units[currentUnitIndex]
        tvUnitBadge.text = "${unit.title} · ${unit.eraTag}"
        artView.setTheme(unit.artTheme)
        tvSummaryBox.text = buildString {
            appendLine("• 배경: ${unit.causeText}")
            appendLine("• 전개: ${unit.flowText}")
            append("• 핵심 결과: ${unit.resultText}")
        }
        renderQuiz()
    }

    private fun renderQuiz() {
        val unit = units[currentUnitIndex]
        val total = unit.quizzes.size
        answeredCurrentQuiz = false
        tvExplanation.visibility = View.GONE

        if (currentQuizIndex >= total) {
            tvQuizProgress.text = "단원 퀴즈 완료! (${quizScore} / ${total * 10}점)"
            tvQuestion.text = "이번 단원 퀴즈를 모두 풀었어요. 다시 도전하거나 다른 단원을 골라 보세요!"
            optionButtons.forEach { it.visibility = View.GONE }
            btnNextQuiz.text = "이 단원 다시 풀기"
            return
        }

        val quiz = unit.quizzes[currentQuizIndex]
        tvQuizProgress.text = "문제 ${currentQuizIndex + 1} / $total · 현재 점수: ${quizScore}점"
        tvQuestion.text = quiz.question
        btnNextQuiz.text = if (currentQuizIndex == total - 1) "결과 보기" else "다음 문제"

        optionButtons.forEachIndexed { idx, btn ->
            btn.visibility = View.VISIBLE
            btn.isEnabled = true
            btn.text = "${idx + 1}. ${quiz.options[idx]}"
            btn.background = GradientDrawable().apply {
                setColor(Color.rgb(235, 240, 250))
                cornerRadius = (10 * resources.displayMetrics.density)
            }
            btn.setTextColor(Color.rgb(28, 35, 50))
        }
    }

    private fun handleAnswerSelected(selectedIdx: Int) {
        if (answeredCurrentQuiz) return
        val unit = units[currentUnitIndex]
        val quiz = unit.quizzes.getOrNull(currentQuizIndex) ?: return
        answeredCurrentQuiz = true

        val isCorrect = selectedIdx == quiz.answerIndex
        if (isCorrect) {
            quizScore += 10
        }

        val dp = resources.displayMetrics.density
        optionButtons.forEachIndexed { idx, btn ->
            btn.isEnabled = false
            val bgColor = when {
                idx == quiz.answerIndex -> Color.rgb(209, 250, 229)
                idx == selectedIdx && !isCorrect -> Color.rgb(254, 226, 226)
                else -> Color.rgb(243, 244, 246)
            }
            btn.background = GradientDrawable().apply {
                setColor(bgColor)
                cornerRadius = 10f * dp
            }
        }

        val prefix = if (isCorrect) "정답이에요! (+10점)" else "아쉬워요, 다시 짚어볼까요?"
        tvExplanation.text = "$prefix\n${quiz.explanation}"
        tvExplanation.visibility = View.VISIBLE
    }

    private fun handleNextClicked() {
        val unit = units[currentUnitIndex]
        if (currentQuizIndex >= unit.quizzes.size) {
            selectUnit(currentUnitIndex)
            return
        }
        currentQuizIndex += 1
        renderQuiz()
    }
}

class HistoryArtView(context: Context) : View(context) {

    private var themeKey = "OPENING"

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        strokeCap = Paint.Cap.ROUND
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(30, 41, 59)
        textSize = 32f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    fun setTheme(theme: String) {
        themeKey = theme
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        bgPaint.color = Color.rgb(232, 241, 255)
        canvas.drawRoundRect(RectF(0f, 0f, w, h), 24f, 24f, bgPaint)

        when (themeKey) {
            "OPENING" -> {
                shapePaint.color = Color.rgb(186, 230, 253)
                canvas.drawRect(0f, h * 0.72f, w, h, shapePaint)

                strokePaint.color = Color.rgb(30, 58, 138)
                strokePaint.strokeWidth = 7f
                val leftDoor = RectF(w * 0.34f, h * 0.24f, w * 0.49f, h * 0.72f)
                val rightDoor = RectF(w * 0.51f, h * 0.24f, w * 0.66f, h * 0.72f)
                canvas.drawRect(leftDoor, strokePaint)
                canvas.drawRect(rightDoor, strokePaint)
                canvas.drawText("1876 개항과 조약", 28f, 44f, labelPaint)
            }
            "REFORM" -> {
                shapePaint.color = Color.rgb(254, 243, 199)
                canvas.drawCircle(w * 0.78f, h * 0.32f, h * 0.16f, shapePaint)

                strokePaint.color = Color.rgb(180, 83, 9)
                strokePaint.strokeWidth = 7f
                val arrowPath = Path().apply {
                    moveTo(w * 0.22f, h * 0.72f)
                    lineTo(w * 0.48f, h * 0.48f)
                    lineTo(w * 0.58f, h * 0.58f)
                    lineTo(w * 0.78f, h * 0.34f)
                }
                canvas.drawPath(arrowPath, strokePaint)
                canvas.drawText("1894 개혁과 농민운동", 28f, 44f, labelPaint)
            }
            else -> {
                shapePaint.color = Color.rgb(254, 226, 226)
                canvas.drawCircle(w * 0.50f, h * 0.46f, h * 0.24f, shapePaint)

                shapePaint.color = Color.rgb(220, 38, 38)
                canvas.drawCircle(w * 0.50f, h * 0.46f, h * 0.11f, shapePaint)
                canvas.drawText("주권 수호와 독립운동", 28f, 44f, labelPaint)
            }
        }
    }
}
