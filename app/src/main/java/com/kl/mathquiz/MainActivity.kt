package com.kl.mathquiz

import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private var score = 0
    private var totalQues = 0
    private var timeRemain = 60
    private var quizStart = false
    private var initialTimer : Long = 60_000
    private var countDownStep: Long = 1_000
    private var currQuestion: String = ""
    private lateinit var countDownTimer: CountDownTimer
    private lateinit var answerButton: Button
    private lateinit var startButton: Button
    private lateinit var scoreBoard: TextView
    private lateinit var timeBoard: TextView
    private lateinit var questionBox: TextView
    private lateinit var answerBox: EditText
    private var questionGenerator = QuizGenerator(100)
    private lateinit var appBackground: ConstraintLayout

    private val TAG = MainActivity::class.java.simpleName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        assignItems()
        setDefaultBackground()
        buttonActions()
        appOrientation(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SCORE_KEY, score)
        outState.putInt(TOTAL_QUESTION_KEY, totalQues)
        outState.putInt(TIME_LEFT_KEY, timeRemain)
        outState.putString(CURRENT_QUESTION_KEY, currQuestion)
        outState.putBoolean(BEGIN_QUIZ_KEY, quizStart)
        outState.putParcelable(QUIZ_GENERATOR_KEY, questionGenerator)
        countDownTimer.cancel()

        Log.d(TAG, "onSaveInstanceState: current question: $currQuestion")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "On destroy called")
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.about_item){
            showInfo()
        }
        return true
    }

    private fun assignItems(){
        timeBoard = findViewById(R.id.quiz_timer)
        questionBox = findViewById(R.id.question_text)
        scoreBoard = findViewById(R.id.quiz_score)
        answerBox = findViewById(R.id.answer_num)
        answerButton = findViewById(R.id.answer_button)
        startButton = findViewById(R.id.start_button)
        appBackground = findViewById(R.id.main)
    }

    private fun buttonActions(){
        startButton.setOnClickListener {
            if (!quizStart) {
                startQuiz()
            } else {
                countDownTimer.cancel()
                resetQuiz()
                endQuiz()
            }
        }

        answerButton.setOnClickListener {
            if (quizStart){
                submitAnswer()
            }
        }
    }

    private fun nextQuestion(){
        val question = getString(R.string.question_text,
            questionGenerator.createQuestion() + " = ")
        currQuestion = question
        questionBox.text = question
    }

    private fun startQuiz(){
        resetQuiz()
        countDownTimer.start()
        nextQuestion()
        quizStart = true

        startButton.text = getString(R.string.end_button)
    }

    private fun endQuiz(){
        startButton.text = getString(R.string.start_button)
        var announceStr = ""
        if (totalQues != 0) {
            val scorePoint = (score * 1.0 / totalQues) * 100
            announceStr = getString(R.string.end_quiz_message, scorePoint)
        } else {
            announceStr = getString(R.string.no_answer_attempt)
        }
        Toast.makeText(
            this,
            announceStr,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun appOrientation(savedInstanceState: Bundle?){
        if (savedInstanceState != null){
            score = savedInstanceState.getInt(SCORE_KEY)
            totalQues = savedInstanceState.getInt(TOTAL_QUESTION_KEY)
            timeRemain = savedInstanceState.getInt(TIME_LEFT_KEY)
            currQuestion = savedInstanceState.getString(CURRENT_QUESTION_KEY).toString()
            quizStart = savedInstanceState.getBoolean(BEGIN_QUIZ_KEY)

            savedInstanceState.getParcelable<QuizGenerator>(QUIZ_GENERATOR_KEY)?.let {
                questionGenerator = it
            }
            restoreQuiz()
        } else {
            resetQuiz()
        }
    }

    private fun submitAnswer(){
        val userAnswerStr = answerBox.text.toString()
        val userAnswer: Float? = userAnswerStr.toFloatOrNull()

        if (userAnswer != null){
            if (questionGenerator.compareAnswer(userAnswer)){
                score++
                setCorrectAnswerBackground()
            } else {
                setWrongAnswerBackground()
            }
        } else {
            setWrongAnswerBackground()
        }

        totalQues++

        val userScore = getString(R.string.your_score, score, totalQues)
        scoreBoard.text = userScore
        nextQuestion()
        answerBox.text.clear()

        android.os.Handler(mainLooper).postDelayed({
            setDefaultBackground()
        }, 250)
    }

    private fun restoreQuiz(){
        Log.d(TAG, "restoredQuiz called, current question: $currQuestion, score: $score / $totalQues")

        val scorePoint = getString(R.string.your_score, score, totalQues)
        scoreBoard.text = scorePoint

        val timeLeft = getString(R.string.time_Left, timeRemain)
        timeBoard.text = timeLeft

        startButton.text = if (!quizStart) getString(R.string.start_button) else
            getString(R.string.end_button)

        questionBox.text = currQuestion

        countDownTimer = object: CountDownTimer((timeRemain * 1_000).toLong(),
            countDownStep){
            override fun onTick(millisUntilFinished: Long) {
                timeRemain = millisUntilFinished.toInt() / 1_000

                val timeRemainStr = getString(R.string.time_Left, timeRemain)
                timeBoard.text = timeRemainStr
            }

            override fun onFinish() {
                endQuiz()
            }
        }

        if (quizStart) {
            countDownTimer.start()
        }

    }

    private fun resetQuiz(){
        score = 0
        totalQues = 0
        timeRemain = 60

        answerBox.text.clear()
        val questionBoxStr = getString(R.string.question_text, "Question")
        questionBox.text = questionBoxStr

        val initialScore = getString(R.string.your_score, score, totalQues)
        scoreBoard.text = initialScore

        val initialTime = getString(R.string.time_Left, timeRemain)
        timeBoard.text = initialTime

        countDownTimer = object : CountDownTimer(initialTimer, countDownStep){
            override fun onTick(millisUntilFinished: Long) {
                timeRemain = millisUntilFinished.toInt() / 1_000
                val timeRemainStr = getString(R.string.time_Left, timeRemain)
                timeBoard.text = timeRemainStr
            }

            override fun onFinish() {
                endQuiz()
            }
        }
        quizStart = false
    }

    private fun showInfo(){
        val dialogTitle = getString(R.string.about, BuildConfig.VERSION_NAME)
        val dialogMsg = getString(R.string.about_msg)

        var builder = AlertDialog.Builder(this)
        builder.setTitle(dialogTitle)
        builder.setMessage(dialogMsg)
        builder.create().show()
    }

    private fun setDefaultBackground(){
        appBackground.setBackgroundColor(getColor(R.color.white))
    }

    private fun setCorrectAnswerBackground(){
        appBackground.setBackgroundColor(getColor(R.color.correct_answer))
    }

    private fun setWrongAnswerBackground(){
        appBackground.setBackgroundColor(getColor(R.color.wrong_answer))
    }

    companion object {
        private const val TIME_LEFT_KEY = "TIME_LEFT_KEY"
        private const val SCORE_KEY = "SCORE_KEY"
        private const val TOTAL_QUESTION_KEY = "TOTAL_QUESTION_KEY"
        private const val CURRENT_QUESTION_KEY = "CURRENT_QUESTION_KEY"
        private const val BEGIN_QUIZ_KEY = "BEGIN_QUIZ_KEY"
        private const val QUIZ_GENERATOR_KEY = "QUIZ_GENERATOR_KEY"
    }
}

