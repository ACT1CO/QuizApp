package ru.student.quizapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader

class QuizActivity : AppCompatActivity() {
    private val questionList = mutableListOf<Question>()
    private var currentIndex = 0
    private var score = 0
    private lateinit var answerButtons: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        loadQuestionsFromAssets()
        if (questionList.isEmpty()) {
            Toast.makeText(this, R.string.load_error, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        currentIndex = savedInstanceState?.getInt("currentIndex") ?: 0
        score = savedInstanceState?.getInt("score") ?: 0
        answerButtons = listOf(
            findViewById(R.id.btnAnswer1),
            findViewById(R.id.btnAnswer2),
            findViewById(R.id.btnAnswer3),
            findViewById(R.id.btnAnswer4)
        )
        answerButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                if (index == questionList[currentIndex].correctIndex) score++
                currentIndex++
                showQuestion()
            }
        }
        showQuestion()
    }

    private fun showQuestion() {
        if (currentIndex >= questionList.size) {
            AlertDialog.Builder(this)
                .setTitle(R.string.quiz_complete)
                .setMessage(getString(R.string.result, score, questionList.size))
                .setPositiveButton(R.string.back_to_menu) { _, _ -> finish() }
                .setOnCancelListener { finish() }
                .show()
            return
        }

        val question = questionList[currentIndex]
        findViewById<TextView>(R.id.tvProgress).text =
            getString(R.string.progress, currentIndex + 1, questionList.size)
        findViewById<TextView>(R.id.tvQuestion).text = question.questionText
        answerButtons.forEachIndexed { index, button ->
            button.text = question.options[index]
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("currentIndex", currentIndex)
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
