package ru.student.quizapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader

class QuizActivity : AppCompatActivity() {
    private val questionList = mutableListOf<Question>()
    private lateinit var tvQuestionCount: TextView
    private lateinit var tvQuestionText: TextView
    private lateinit var btnOptions: List<Button>
    private var currentQuestionIndex = 0
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        tvQuestionCount = findViewById(R.id.tvProgress)
        tvQuestionText = findViewById(R.id.tvQuestion)
        btnOptions = listOf(
            findViewById(R.id.btnAnswer1),
            findViewById(R.id.btnAnswer2),
            findViewById(R.id.btnAnswer3),
            findViewById(R.id.btnAnswer4)
        )

        loadQuestionsFromAssets()
        if (questionList.isEmpty()) {
            Toast.makeText(this, R.string.load_error, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        currentQuestionIndex = savedInstanceState?.getInt("currentQuestionIndex") ?: 0
        score = savedInstanceState?.getInt("score") ?: 0
        showNextQuestion()

        btnOptions.forEachIndexed { index, button ->
            button.setOnClickListener { checkAnswer(index) }
        }
    }

    private fun showNextQuestion() {
        if (currentQuestionIndex >= questionList.size) {
            val resultIntent = Intent(this, ResultActivity::class.java)
            resultIntent.putExtra(ResultActivity.EXTRA_SCORE, score)
            resultIntent.putExtra(ResultActivity.EXTRA_TOTAL, questionList.size)
            startActivity(resultIntent)
            finish()
            return
        }

        val question = questionList[currentQuestionIndex]
        tvQuestionCount.text = getString(R.string.progress, currentQuestionIndex + 1, questionList.size)
        tvQuestionText.text = question.questionText
        btnOptions.forEachIndexed { index, button ->
            button.text = question.options[index]
        }
    }

    private fun checkAnswer(selectedIndex: Int) {
        if (currentQuestionIndex >= questionList.size) return
        val question = questionList[currentQuestionIndex]
        if (selectedIndex == question.correctIndex) {
            score++
        }
        currentQuestionIndex++
        showNextQuestion()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("currentQuestionIndex", currentQuestionIndex)
        outState.putInt("score", score)
    }

    private fun loadQuestionsFromAssets() {
        questionList.clear()
        try {
            BufferedReader(InputStreamReader(assets.open("questions.txt"), Charsets.UTF_8)).use { reader ->
                while (true) {
                    val line = reader.readLine() ?: break
                    val parts = line.removePrefix("\uFEFF").split("|").map { it.trim() }
                    if (parts.size != 6 || parts.any { it.isEmpty() }) continue

                    val correctIndex = parts[5].toIntOrNull() ?: continue
                    if (correctIndex !in 0..3) continue

                    val options = parts.subList(1, 5)
                    questionList.add(Question(parts[0], options, correctIndex))
                }
            }
        } catch (e: IOException) {
            questionList.clear()
        }
    }
}
