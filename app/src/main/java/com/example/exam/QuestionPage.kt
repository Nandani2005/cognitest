package com.example.exam

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Html
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.cloudsoft.easyfind.common.Constants
import com.cloudsoft.easyfind.common.Questions
import com.example.cognigent.R
import com.example.cognigent.R.*
import com.example.cognigent.preview

import com.example.recycleview.Que
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import org.json.JSONArray
import org.json.JSONObject

class QuestionPage : AppCompatActivity() {

    var arrayList = ArrayList<Que>()

    var globalPosition = 0
    lateinit var timerTv: TextView
    lateinit var submitTestTv: TextView
    lateinit var btnPrevious: TextView
    lateinit var previewBtn: TextView
    lateinit var btnNext: TextView
    lateinit var question: TextView
    lateinit var option1: RadioButton
    lateinit var option2: RadioButton
    lateinit var option3: RadioButton
    lateinit var option4: RadioButton
    lateinit var radioGroup: RadioGroup

    lateinit var que_img: ImageView
    lateinit var question2: TextView

    lateinit var marks: TextView
    lateinit var isNegativemarks: TextView

    lateinit var title1: TextView
    lateinit var title2: TextView
    lateinit var content1: TextView
    lateinit var content2: TextView
    lateinit var content1b: TextView
    lateinit var content2b: TextView
    lateinit var content1c: TextView
    lateinit var content2c: TextView
    lateinit var content1d: TextView
    lateinit var content2d: TextView

    lateinit var matching_layout: LinearLayout
    lateinit var desc_linear: LinearLayout
    val countdownDuration = (1000L * 60 * 10) // 10 seconds*60*5
    val countDownInterval = 1000L // 1 second

    private val resultForPreview =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            val data = result.data
            if (result.resultCode == RESULT_OK && data != null)
                globalPosition = data.getIntExtra("position", 0)
            setQuestions()
        }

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
                    negativeMarks = "",
                    startDate = "",
                    endDate = "",
                    testType = ""
                )
                questionList.add(que)
                Log.d("Arrayposition", obj.toString())
            }
        }

        return questionList
    }
    var subjectName=""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(layout.question_page_dashbard)
        subjectName = intent.getStringExtra("subjectName").toString()
        desc_linear = findViewById(id.desc_linear)
        title1 = findViewById<TextView>(id.title1)
        marks = findViewById<TextView>(id.marks)
        isNegativemarks = findViewById<TextView>(id.isNegativemarks)
        title2 = findViewById<TextView>(id.title2)
        content1 = findViewById<TextView>(id.content1)
        content2 = findViewById<TextView>(id.content2)
        content1b = findViewById<TextView>(id.content1b)
        content2b = findViewById<TextView>(id.content2b)
        content1c = findViewById<TextView>(id.content1c)
        content2c = findViewById<TextView>(id.content2c)
        content1d = findViewById<TextView>(id.content1d)
        content2d = findViewById<TextView>(id.content2d)

        que_img = findViewById<ImageView>(id.que_img)
        question2 = findViewById<TextView>(id.question2)
        matching_layout = findViewById<LinearLayout>(id.matching_layout)
        val langauageChange = findViewById<TextView>(id.langauageChange)
        submitTestTv = findViewById<TextView>(id.submitTestTv)
        timerTv = findViewById<TextView>(id.timerTv)
        previewBtn = findViewById<TextView>(id.preview)
        question = findViewById<TextView>(id.question)
        option1 = findViewById<RadioButton>(id.option1)
        option2 = findViewById<RadioButton>(id.option2)
        option3 = findViewById<RadioButton>(id.option3)
        option4 = findViewById<RadioButton>(id.option4)
        btnNext = findViewById<Button>(id.btnNext)
        btnPrevious = findViewById<Button>(id.btnPrevious)
        radioGroup = findViewById<RadioGroup>(id.radioGroup)

        val testSeriesName = findViewById<TextView>(id.testSeriesName)
        val test_Series_Name = intent.getStringExtra("TEST_SERIES_NAME")

        testSeriesName.text = test_Series_Name





        if(subjectName.equals("C Programming")){
            arrayList= getQuestionsByCourseType("bca_c")
        }else if(subjectName.equals("bca_cpp")){
            arrayList= getQuestionsByCourseType("bca_cpp")
        }else if(subjectName.equals("bca_java")){
            arrayList= getQuestionsByCourseType("bca_java")
        }else if(subjectName.equals("bca_dsa")){
            arrayList= getQuestionsByCourseType("bca_dsa")
        }
        setQuestions()

        btnNext.setOnClickListener {

            if (option1.isChecked) {
                arrayList[globalPosition].isSelected = "A"
            } else if (option2.isChecked) {
                arrayList[globalPosition].isSelected = "B"
            } else if (option3.isChecked) {
                arrayList[globalPosition].isSelected = "C"
            } else if (option4.isChecked) {
                arrayList[globalPosition].isSelected = "D"
            }
            globalPosition++
            hideShowButtons()
            if (globalPosition < arrayList.size) {
                setQuestions()
            } else {
                Toast.makeText(this@QuestionPage, "Last Question", Toast.LENGTH_SHORT).show()
            }
        }
        submitTestTv.setOnClickListener {
            submittestAlert()
        }

        btnPrevious.setOnClickListener {

            if (option1.isChecked) {
                arrayList[globalPosition].isSelected = "A"
            } else if (option2.isChecked) {
                arrayList[globalPosition].isSelected = "B"
            } else if (option3.isChecked) {
                arrayList[globalPosition].isSelected = "C"
            } else if (option4.isChecked) {
                arrayList[globalPosition].isSelected = "D"
            }

            if (globalPosition != 0) {

                globalPosition--
                setQuestions()

            } else {
                Toast.makeText(this@QuestionPage, "Already in zero position", Toast.LENGTH_SHORT)
                    .show()
            }
        }
        countdownTimer(countdownDuration, countDownInterval, ::updateTimerText, ::onFinish)
        previewBtn.setOnClickListener {

            if (option1.isChecked) {
                arrayList[globalPosition].isSelected = "A"
            } else if (option2.isChecked) {
                arrayList[globalPosition].isSelected = "B"
            } else if (option3.isChecked) {
                arrayList[globalPosition].isSelected = "C"
            } else if (option4.isChecked) {
                arrayList[globalPosition].isSelected = "D"
            }


           /* val intent = Intent(this, preview::class.java)
            intent.putExtra("arr", atdArray)
            startActivityForResult(intent, 1)*/



            val intnt = Intent(this, preview::class.java)
            val gson = Gson()
            val jsonString = gson.toJson(arrayList)
            intnt.putExtra("arr", jsonString)
            resultForPreview.launch(intnt)

        }

        langauageChange.setOnClickListener {
            Constants.isEnglish = !Constants.isEnglish
           setQuestions()

        }
    }

    private fun submittestAlert() {

        if (option1.isChecked) {
            arrayList[globalPosition].isSelected = "A"
        } else if (option2.isChecked) {
            arrayList[globalPosition].isSelected = "B"
        } else if (option3.isChecked) {
            arrayList[globalPosition].isSelected = "C"
        } else if (option4.isChecked) {
            arrayList[globalPosition].isSelected = "D"
        }

        val view = layoutInflater.inflate(layout.close_popup, null)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(view)
        dialog.setCanceledOnTouchOutside(false)
        val exitBtn = view.findViewById<Button>(id.yesButton)
        val ContinueBtn = view.findViewById<Button>(id.noButton)
        exitBtn.setOnClickListener {
            dialog.dismiss()
            //arrayList<Que>()
            var finalOwnedMarks=0
            var totalMarks=0
            for (queWithDtls in arrayList) {
                totalMarks=totalMarks+queWithDtls.marks.toInt()
                if (queWithDtls.isSelected.lowercase() =="0"){}
               else if (queWithDtls.isSelected.lowercase().trim() == queWithDtls.CorrectAnswer.lowercase().trim()) {
                    finalOwnedMarks = finalOwnedMarks + queWithDtls.marks.toInt()
                } else {
                    finalOwnedMarks = finalOwnedMarks - queWithDtls.negativeMarks.toInt()
                }
            }
            Log.d("Result", finalOwnedMarks.toString())
            showTestResult("You have scored "+finalOwnedMarks+" out of "+ totalMarks+" marks.")
        }
        ContinueBtn.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()

    }
    private fun showTestResult(result: String) {

        val view = layoutInflater.inflate(layout.result_popup, null)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(view)
        val tvScore = view.findViewById<TextView>(R.id.score)
        val btnSeeSolutions = view.findViewById<Button>(R.id.solution)
        val btnGoHome = view.findViewById<Button>(R.id.go_home)

        tvScore.text=result
        btnGoHome.setOnClickListener {
            dialog.dismiss()
            finish()
        }
        btnSeeSolutions.setOnClickListener {
            dialog.dismiss()
           val intnt= Intent(this@QuestionPage, SolutionActivity::class.java)
            val gson = Gson()
            val jsonString = gson.toJson(arrayList)
            intnt.putExtra("myArrayJson", jsonString)
          startActivity(intnt)
            finish()
        }
        dialog.show()

    }


    private fun setQuestions() {
        Glide.with(this).load("").into(que_img)
        question.text = ""
        option1.text = ""
        option2.text = ""
        option3.text = ""
        option4.text = ""
        question2.text = ""

        title1.text = ""
        title2.text = ""

        content1.text = ""
        content2.text = ""
        content1b.text = ""
        content2b.text = ""
        content1c.text = ""
        content2c.text = ""
        content1d.text = ""
        content2d.text = ""
       // marks.text="+ve Marks: "+arrayList[globalPosition].marks
    //    isNegativemarks.text="-ve Marks: "+arrayList[globalPosition].negativeMarks
        val queArr = arrayList[globalPosition].que.split("##")
        val op1Arr = arrayList[globalPosition].opt1.split("##")
        val op2Arr = arrayList[globalPosition].opt2.split("##")
        val op3Arr = arrayList[globalPosition].opt3.split("##")
        val op4Arr = arrayList[globalPosition].opt4.split("##")
        val CorrectAnswerDetailsArr = arrayList[globalPosition].CorrectAnswerDetails.split("##")

        try {
            val que1Arr = arrayList[globalPosition].que1.split("##")

            if (Constants.isEnglish) {
                question2.text = que1Arr[0]
            } else {
                question2.text = que1Arr[1]
            }

        } catch (e: Exception) {

        }


        if (arrayList[globalPosition].queType == "1") {
            que_img.visibility = View.GONE
            matching_layout.visibility = View.GONE
            question2.visibility = View.GONE
        } else if (arrayList[globalPosition].queType == "2") {
            matching_layout.visibility = View.GONE
            question2.visibility = View.GONE
            que_img.visibility = View.VISIBLE
            Glide.with(this).load(arrayList[globalPosition].queImage).into(que_img)
        } else if (arrayList[globalPosition].queType == "3") {
            que_img.visibility = View.VISIBLE
            matching_layout.visibility = View.GONE
            question2.visibility = View.VISIBLE
            Glide.with(this).load(arrayList[globalPosition].queImage).into(que_img)
        } else if (arrayList[globalPosition].queType == "4") {
            que_img.visibility = View.GONE
            question2.visibility = View.GONE
            matching_layout.visibility = View.VISIBLE
            val title1Arr = arrayList[globalPosition].title1.split("##")
            val title2Arr = arrayList[globalPosition].title2.split("##")
            val name1Arr = arrayList[globalPosition].name1.split("##")
            val value1Arr = arrayList[globalPosition].value1.split("##")
            val name2Arr = arrayList[globalPosition].name2.split("##")
            val value2Arr = arrayList[globalPosition].value2.split("##")
            val name3Arr = arrayList[globalPosition].name3.split("##")
            val value3Arr = arrayList[globalPosition].value3.split("##")
            val name4Arr = arrayList[globalPosition].name4.split("##")
            val value4Arr = arrayList[globalPosition].value4.split("##")
            if (Constants.isEnglish) {
                title1.text = title1Arr[0]
                title2.text = title2Arr[0]

                content1.text = name1Arr[0]
                content2.text = value1Arr[0]
                content1b.text = name2Arr[0]
                content2b.text = value2Arr[0]
                content1c.text = name3Arr[0]
                content2c.text = value3Arr[0]
                content1d.text = name4Arr[0]
                content2d.text = value4Arr[0]


            } else {
                title1.text = title1Arr[1]
                title2.text = title2Arr[1]

                content1.text = name1Arr[1]
                content2.text = value1Arr[1]
                content1b.text = name2Arr[1]
                content2b.text = value2Arr[1]
                content1c.text = name3Arr[1]
                content2c.text = value3Arr[1]
                content1d.text = name4Arr[1]
                content2d.text = value4Arr[1]
            }

        } else if (arrayList[globalPosition].queType == "5") {
            que_img.visibility = View.GONE
            question2.visibility = View.VISIBLE
            matching_layout.visibility = View.VISIBLE
            val title1Arr = arrayList[globalPosition].title1.split("##")
            val title2Arr = arrayList[globalPosition].title2.split("##")
            val name1Arr = arrayList[globalPosition].name1.split("##")
            val value1Arr = arrayList[globalPosition].value1.split("##")
            val name2Arr = arrayList[globalPosition].name2.split("##")
            val value2Arr = arrayList[globalPosition].value2.split("##")
            val name3Arr = arrayList[globalPosition].name3.split("##")
            val value3Arr = arrayList[globalPosition].value3.split("##")
            val name4Arr = arrayList[globalPosition].name4.split("##")
            val value4Arr = arrayList[globalPosition].value4.split("##")
            if (Constants.isEnglish) {
                title1.text = title1Arr[0]
                title2.text = title2Arr[0]

                content1.text = name1Arr[0]
                content2.text = value1Arr[0]
                content1b.text = name2Arr[0]
                content2b.text = value2Arr[0]
                content1c.text = name3Arr[0]
                content2c.text = value3Arr[0]
                content1d.text = name4Arr[0]
                content2d.text = value4Arr[0]


            } else {
                title1.text = title1Arr[1]
                title2.text = title2Arr[1]

                content1.text = name1Arr[1]
                content2.text = value1Arr[1]
                content1b.text = name2Arr[1]
                content2b.text = value2Arr[1]
                content1c.text = name3Arr[1]
                content2c.text = value3Arr[1]
                content1d.text = name4Arr[1]
                content2d.text = value4Arr[1]
            }
        }


        if (Constants.isEnglish) {
            question.text = Html.fromHtml("" + (globalPosition+1) + ". " + queArr[0], Html.FROM_HTML_MODE_COMPACT)
            option1.text = "A.  "+op1Arr[0]
            option2.text = "B.  "+op2Arr[0]
            option3.text = "C.  "+op3Arr[0]
            option4.text = "D.  "+op4Arr[0]
        } else {
            question.text = Html.fromHtml("" + (globalPosition+1) + ". " + queArr[1], Html.FROM_HTML_MODE_COMPACT)

            option1.text = "A. "+op1Arr[1]
            option2.text = "B. "+op2Arr[1]
            option3.text = "C. "+op3Arr[1]
            option4.text = "D.  "+op4Arr[1]
        }

        if (arrayList[globalPosition].isSelected == "A") {
            option1.isChecked = true
        } else if (arrayList[globalPosition].isSelected == "B") {
            option2.isChecked = true
        } else if (arrayList[globalPosition].isSelected == "C") {
            option3.isChecked = true
        } else if (arrayList[globalPosition].isSelected == "D") {
            option4.isChecked = true
        } else {
            radioGroup.clearCheck()
        }
        hideShowButtons()
    }

    fun countdownTimer(
        millisInFuture: Long,
        countDownInterval: Long,
        onTick: (Long) -> Unit,
        onFinish: () -> Unit
    ) {
        object : CountDownTimer(millisInFuture, countDownInterval) {
            override

            fun

                    onTick(millisUntilFinished: Long) {
                onTick(millisUntilFinished) // Convert milliseconds to seconds
            }

            override fun onFinish() {
                submittestAlert()

            }
        }.start()
    }

    fun updateTimerText(timeRemaining: Long) {
        convertMillisecondToMinutesAndSeconds(timeRemaining)
    }

    fun convertMillisecondToMinutesAndSeconds(milliseconds: Long)/*: Pair<Long, Long>*/ {
        val minutes = milliseconds / 60000
        val remainingMilliseconds = milliseconds % 60000
        val seconds = remainingMilliseconds / 1000
        timerTv.text = "Time  0" + minutes + ":" + seconds
        // return Pair(minutes, seconds)
    }

    fun onFinish() {
        timerTv.text = "00:00"
        Toast.makeText(this, "Time Out", Toast.LENGTH_LONG).show()
        onBackPressed()
    }

    fun hideShowButtons() {
        if (globalPosition == 0)
            btnPrevious.visibility = View.INVISIBLE
        else if (globalPosition == (arrayList.size - 1))
            btnNext.visibility = View.INVISIBLE
        else {
            btnNext.visibility = View.VISIBLE
            btnPrevious.visibility = View.VISIBLE
        }
    }
}