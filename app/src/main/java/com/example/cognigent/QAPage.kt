package com.example.cognigent

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Html
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.cloudsoft.easyfind.common.Constants
import com.example.cognigent.R
import com.example.cognigent.preview
import com.example.exam.SolutionActivity
import com.example.recycleview.Que
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import org.json.JSONArray

class QAPage : AppCompatActivity() {

    var arrayList = ArrayList<Que>()
    var globalPosition = 0
    var subjectName = ""

    // Views from new XML
    lateinit var timerTv: TextView
    lateinit var submitBtn: Button
    lateinit var changeLangBtn: Button
    lateinit var attemptedCount: TextView
    lateinit var btnPrevious: Button
    lateinit var btnPreview: Button
    lateinit var btnNext: Button

    lateinit var questionText: TextView
    lateinit var questionImage: ImageView
    lateinit var matchingLayout: LinearLayout
    lateinit var option1: RadioButton
    lateinit var option2: RadioButton
    lateinit var option3: RadioButton
    lateinit var option4: RadioButton
    lateinit var radioGroup: RadioGroup

    lateinit var correctAnswerText: TextView
    lateinit var descriptionText: TextView

    // Matching layout items
    lateinit var matchItemA1: TextView
    lateinit var matchItemA2: TextView
    lateinit var matchItemA3: TextView
    lateinit var matchItemB1: TextView
    lateinit var matchItemB2: TextView
    lateinit var matchItemB3: TextView

    val countdownDuration = (1000L * 60 * 10) // 10 minutes
    val countDownInterval = 1000L // 1 second

    private val resultForPreview =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            val data = result.data
            if (result.resultCode == RESULT_OK && data != null)
                globalPosition = data.getIntExtra("position", 0)
            setQuestions()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qapage) // updated XML root file name

        subjectName = intent.getStringExtra("subjectName").toString()

        // Bind new XML IDs
        timerTv = findViewById(R.id.timer)
        submitBtn = findViewById(R.id.submitButton)
        changeLangBtn = findViewById(R.id.changeLangButton)
        attemptedCount = findViewById(R.id.attemptedCount)
        btnPrevious = findViewById(R.id.btnPrevious)
        btnPreview = findViewById(R.id.btnPreview)
        btnNext = findViewById(R.id.btnNext)

        questionText = findViewById(R.id.questionText)
        questionImage = findViewById(R.id.questionImage)
        matchingLayout = findViewById(R.id.matchingLayout)
        option1 = findViewById(R.id.option1)
        option2 = findViewById(R.id.option2)
        option3 = findViewById(R.id.option3)
        option4 = findViewById(R.id.option4)
        radioGroup = findViewById(R.id.optionsGroup)

        correctAnswerText = findViewById(R.id.correctAnswerText)
        descriptionText = findViewById(R.id.descriptionText)

        matchItemA1 = findViewById(R.id.matchItemA1)
        matchItemA2 = findViewById(R.id.matchItemA2)
        matchItemA3 = findViewById(R.id.matchItemA3)
        matchItemB1 = findViewById(R.id.matchItemB1)
        matchItemB2 = findViewById(R.id.matchItemB2)
        matchItemB3 = findViewById(R.id.matchItemB3)

        // Load questions by subject
        arrayList = when (subjectName) {
            "C Programming" -> getQuestionsByCourseType("bca_c")
            "bca_cpp" -> getQuestionsByCourseType("bca_cpp")
            "bca_java" -> getQuestionsByCourseType("bca_java")
            "bca_dsa" -> getQuestionsByCourseType("bca_dsa")
            else -> ArrayList()
        }

        setQuestions()
        countdownTimer(countdownDuration, countDownInterval, ::updateTimerText, ::onFinish)

        // Buttons
        btnNext.setOnClickListener {
            saveSelection()
            globalPosition++
            hideShowButtons()
            if (globalPosition < arrayList.size) {
                setQuestions()
            } else {
                Toast.makeText(this, "Last Question", Toast.LENGTH_SHORT).show()
            }
        }

        btnPrevious.setOnClickListener {
            saveSelection()
            if (globalPosition != 0) {
                globalPosition--
                setQuestions()
            } else {
                Toast.makeText(this, "Already in zero position", Toast.LENGTH_SHORT).show()
            }
        }

        btnPreview.setOnClickListener {
            saveSelection()
            val intnt = Intent(this, preview::class.java)
            val gson = Gson()
            val jsonString = gson.toJson(arrayList)
            intnt.putExtra("arr", jsonString)
            resultForPreview.launch(intnt)
        }

        submitBtn.setOnClickListener {
            submittestAlert()
        }
        changeLangBtn.setOnClickListener {
            Constants.isEnglish = !Constants.isEnglish
            setQuestions()
        }
    }

    private fun saveSelection() {
        when {
            option1.isChecked -> arrayList[globalPosition].isSelected = "A"
            option2.isChecked -> arrayList[globalPosition].isSelected = "B"
            option3.isChecked -> arrayList[globalPosition].isSelected = "C"
            option4.isChecked -> arrayList[globalPosition].isSelected = "D"
        }
    }

    private fun setQuestions() {
        val q = arrayList[globalPosition]

        // Reset views
        questionText.text = ""
        radioGroup.clearCheck()
        option1.text = ""
        option2.text = ""
        option3.text = ""
        option4.text = ""
        questionImage.visibility = View.GONE
        matchingLayout.visibility = View.GONE
        correctAnswerText.visibility = View.GONE
        descriptionText.visibility = View.GONE

        // Show question
        val queArr = q.que.split("##")
        val op1Arr = q.opt1.split("##")
        val op2Arr = q.opt2.split("##")
        val op3Arr = q.opt3.split("##")
        val op4Arr = q.opt4.split("##")

        if (Constants.isEnglish) {
            questionText.text = Html.fromHtml("${globalPosition + 1}. ${queArr[0]}")
            option1.text = "A. ${op1Arr[0]}"
            option2.text = "B. ${op2Arr[0]}"
            option3.text = "C. ${op3Arr[0]}"
            option4.text = "D. ${op4Arr[0]}"
        } else {
            questionText.text = Html.fromHtml("${globalPosition + 1}. ${queArr[1]}")
            option1.text = "A. ${op1Arr[1]}"
            option2.text = "B. ${op2Arr[1]}"
            option3.text = "C. ${op3Arr[1]}"
            option4.text = "D. ${op4Arr[1]}"
        }

        // Image question
        if (q.queType == "2") {
            questionImage.visibility = View.VISIBLE
            Glide.with(this).load(q.queImage).into(questionImage)
        }

        // Matching type
        if (q.queType == "3" || q.queType == "4") {
            matchingLayout.visibility = View.VISIBLE
            matchItemA1.text = q.name1
            matchItemA2.text = q.name2
            matchItemA3.text = q.name3
            matchItemB1.text = q.value1
            matchItemB2.text = q.value2
            matchItemB3.text = q.value3
        }

        // Restore selection
        when (q.isSelected) {
            "A" -> option1.isChecked = true
            "B" -> option2.isChecked = true
            "C" -> option3.isChecked = true
            "D" -> option4.isChecked = true
        }

        // Attempted count
        val attempted = arrayList.count { it.isSelected != "0" }
        attemptedCount.text = "Attempted: $attempted/${arrayList.size}"

        hideShowButtons()
    }

    private fun submittestAlert() {
        saveSelection()

        var finalScore = 0
        val totalQuestions = arrayList.size
        var attempted = 0

        for (que in arrayList) {
            if (que.isSelected != "0")
                attempted++

            val selected = que.isSelected.trim().lowercase()
            val correct = que.CorrectAnswer.trim().lowercase()

            if (selected == correct) {
                finalScore++  // +1 for each correct
            }
        }

        // Inflate result popup layout
        val view = layoutInflater.inflate(R.layout.result_popup, null)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(view)
        dialog.setCanceledOnTouchOutside(false)

        // Bind views
        val scoreMsg = view.findViewById<TextView>(R.id.scoremsg)
        val scoreText = view.findViewById<TextView>(R.id.score)
        val btnGoHome = view.findViewById<Button>(R.id.go_home)
        val btnSolutions = view.findViewById<Button>(R.id.solution)

        // Show results
        scoreMsg.text = "Attempted $attempted / $totalQuestions Questions"
        scoreText.text = "Marks Achieved: $finalScore / $totalQuestions"

        btnGoHome.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, homepage::class.java))
            finish()
        }

        btnSolutions.setOnClickListener {
            dialog.dismiss()
            val intnt = Intent(this, SolutionActivity::class.java)
            val gson = Gson()
            val jsonString = gson.toJson(arrayList)
            intnt.putExtra("myArrayJson", jsonString)
            startActivity(intnt)
            finish()

        }

        dialog.show()
    }






    private fun showTestResult(result: String) {
        val view = layoutInflater.inflate(R.layout.result_popup, null)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(view)
        val tvScore = view.findViewById<TextView>(R.id.score)
        val btnSeeSolutions = view.findViewById<Button>(R.id.solution)
        val btnGoHome = view.findViewById<Button>(R.id.go_home)

        tvScore.text = result
        btnGoHome.setOnClickListener {
            dialog.dismiss()
            finish()
        }
        btnSeeSolutions.setOnClickListener {
            dialog.dismiss()
            val intnt = Intent(this, SolutionActivity::class.java)
            val gson = Gson()
            val jsonString = gson.toJson(arrayList)
            intnt.putExtra("myArrayJson", jsonString)
            startActivity(intnt)
            finish()
        }
        dialog.show()
    }

    // Timer
    fun countdownTimer(
        millisInFuture: Long,
        countDownInterval: Long,
        onTick: (Long) -> Unit,
        onFinish: () -> Unit
    ) {
        object : CountDownTimer(millisInFuture, countDownInterval) {
            override fun onTick(millisUntilFinished: Long) {
                onTick(millisUntilFinished)
            }

            override fun onFinish() {
                submittestAlert()
            }
        }.start()
    }

    fun updateTimerText(timeRemaining: Long) {
        val minutes = timeRemaining / 60000
        val seconds = (timeRemaining % 60000) / 1000
        timerTv.text = String.format("Time %02d:%02d", minutes, seconds)
    }

    fun onFinish() {
        timerTv.text = "00:00"
        Toast.makeText(this, "Time Out", Toast.LENGTH_LONG).show()
        onBackPressedDispatcher.onBackPressed()
    }

    fun hideShowButtons() {
        btnPrevious.visibility = if (globalPosition == 0) View.INVISIBLE else View.VISIBLE
        btnNext.visibility = if (globalPosition == arrayList.size - 1) View.INVISIBLE else View.VISIBLE
    }

    // Fetch questions
    fun getQuestionsByCourseType(courseType: String): ArrayList<Que> {
        val jsonStr = assets.open("questionsheet.json").bufferedReader().use { it.readText() }
        val questionList = ArrayList<Que>()
        val jsonArray = JSONArray(jsonStr)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            if (obj.optString("coursetype") == courseType) {
                val que = Que(
                    que = obj.optString("que"),
                    opt1 = obj.optString("opt1"),
                    opt2 = obj.optString("opt2"),
                    opt3 = obj.optString("opt3"),
                    opt4 = obj.optString("opt4"),
                    CorrectAnswer = obj.optString("CorrectAnswer"),
                    CorrectAnswerDetails = obj.optString("CorrectAnswerDetails"),
                    queImage = obj.optString("queImage"),
                    title1 = obj.optString("title1"),
                    title2 = obj.optString("title2"),
                    name1 = obj.optString("name1"),
                    name2 = obj.optString("name2"),
                    name3 = obj.optString("name3"),
                    name4 = obj.optString("name4"),
                    value1 = obj.optString("value1"),
                    value2 = obj.optString("value2"),
                    value3 = obj.optString("value3"),
                    value4 = obj.optString("value4"),
                    examName = obj.optString("coursetype"),
                    queType = obj.optString("queType"),
                    isSelected = "0",
                    que1 = "",
                    marks = "1",
                    duration = "",
                    negativeMarks = "0",
                    startDate = "",
                    endDate = "",
                    testType = ""
                )
                questionList.add(que)
            }
        }
        return questionList
    }
}
