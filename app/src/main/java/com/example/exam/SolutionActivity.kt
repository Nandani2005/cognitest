package com.example.exam
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Html
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.cloudsoft.easyfind.common.Constants
import com.example.cognigent.R
import com.example.cognigent.homepage
import com.example.recycleview.Que
import com.google.gson.Gson

class SolutionActivity : AppCompatActivity() {

    var globalPosition = 0
    lateinit var btnPrevious: TextView
    lateinit var solClose: TextView
    lateinit var btnNext: TextView
    lateinit var question: TextView
    lateinit var option1: TextView
    lateinit var option2: TextView
    lateinit var option3: TextView
    lateinit var option4: TextView

    lateinit var que_img: ImageView
    lateinit var question2: TextView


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
    lateinit var solNDetails: TextView
    lateinit var solnOption: TextView

    lateinit var matching_layout: LinearLayout
    lateinit var arrayList: Array<Que>

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_solution)

        val jsonString = intent.getStringExtra("myArrayJson")
        val gson = Gson()
        arrayList = gson.fromJson(jsonString, Array<Que>::class.java)
        solNDetails = findViewById<TextView>(R.id.solNDetails)
        solnOption = findViewById<TextView>(R.id.solnOption)
        solClose = findViewById<TextView>(R.id.solClose)
        title1 = findViewById<TextView>(R.id.title1)
        title2 = findViewById<TextView>(R.id.title2)
        content1 = findViewById<TextView>(R.id.content1)
        content2 = findViewById<TextView>(R.id.content2)
        content1b = findViewById<TextView>(R.id.content1b)
        content2b = findViewById<TextView>(R.id.content2b)
        content1c = findViewById<TextView>(R.id.content1c)
        content2c = findViewById<TextView>(R.id.content2c)
        content1d = findViewById<TextView>(R.id.content1d)
        content2d = findViewById<TextView>(R.id.content2d)
        val preview = findViewById<TextView>(R.id.preview)

        que_img = findViewById<ImageView>(R.id.que_img)
        question2 = findViewById<TextView>(R.id.question2)
        matching_layout = findViewById<LinearLayout>(R.id.matching_layout)
        val langauageChange = findViewById<TextView>(R.id.langauageChange)
        question = findViewById<TextView>(R.id.question)
        option1 = findViewById<TextView>(R.id.option1)
        option2 = findViewById<TextView>(R.id.option2)
        option3 = findViewById<TextView>(R.id.option3)
        option4 = findViewById<TextView>(R.id.option4)
        btnNext = findViewById<Button>(R.id.btnNext)
        btnPrevious = findViewById<Button>(R.id.btnPrevious)

        val testSeriesName = findViewById<TextView>(R.id.testSeriesName)
        val test_Series_Name = intent.getStringExtra("TEST_SERIES_NAME")
        testSeriesName.text = "Answer Sheet"

        setQuestions()
        preview.text="Chart"
        preview.setOnClickListener {

         /*  val intnt= Intent(this, PiChartActivity::class.java)
            startActivity(intnt)*/
        }
        btnNext.setOnClickListener {

            globalPosition++
            hideShowButtons()
            if (globalPosition < arrayList.size) {
                setQuestions()
            } else {
                Toast.makeText(this@SolutionActivity, "Last Question", Toast.LENGTH_SHORT).show()
            }
        }
        solClose.setOnClickListener {
            val intnt= startActivity(Intent(this, homepage::class.java))
        }
        btnPrevious.setOnClickListener {

            if (globalPosition != 0) {

                globalPosition--
                setQuestions()

            } else {
                Toast.makeText(
                    this@SolutionActivity,
                    "Already in zero position",
                    Toast.LENGTH_SHORT
                )
                    .show()
            }
        }

        langauageChange.setOnClickListener {
            Constants.isEnglish = !Constants.isEnglish
            setQuestions()

        }
    }


    private fun setQuestions() {
        solNDetails.visibility=View.VISIBLE
        solnOption.visibility=View.VISIBLE
        Glide.with(this).load("").into(que_img)
        question.text = ""
        solnOption.text = "Correct Answer:-  "+arrayList[globalPosition].CorrectAnswer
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
        val queArr = arrayList[globalPosition].que.split("##")
        val op1Arr = arrayList[globalPosition].opt1.split("##")
        val op2Arr = arrayList[globalPosition].opt2.split("##")
        val op3Arr = arrayList[globalPosition].opt3.split("##")
        val op4Arr = arrayList[globalPosition].opt4.split("##")
        val correctOption = arrayList[globalPosition].CorrectAnswer.trim()
       val isTrue= arrayList[globalPosition].isSelected.lowercase().trim() == arrayList[globalPosition].CorrectAnswer.lowercase().trim()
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

        val CorrectAnswerDetailsArr = arrayList[globalPosition].CorrectAnswerDetails.split("##")


        if (Constants.isEnglish) {
            question.text = Html.fromHtml(
                "" + (globalPosition + 1) + ". " + queArr[0],
                Html.FROM_HTML_MODE_COMPACT
            )
            solNDetails.text = "Answer Details:- "+CorrectAnswerDetailsArr[0]
            option1.text = "A.  " + op1Arr[0]
            option2.text = "B.  " + op2Arr[0]
            option3.text = "C.  " + op3Arr[0]
            option4.text = "D.  " + op4Arr[0]
        } else {
            solNDetails.text = "Answer Details:- "+CorrectAnswerDetailsArr[1]
            question.text = Html.fromHtml(
                "" + (globalPosition + 1) + ". " + queArr[1],
                Html.FROM_HTML_MODE_COMPACT
            )

            option1.text = "A. " + op1Arr[1]
            option2.text = "B. " + op2Arr[1]
            option3.text = "C. " + op3Arr[1]
            option4.text = "D.  " + op4Arr[1]
        }
        option1.setBackgroundColor(Color.TRANSPARENT)
        option2.setBackgroundColor(Color.TRANSPARENT)
        option3.setBackgroundColor(Color.TRANSPARENT)
        option4.setBackgroundColor(Color.TRANSPARENT)

        if (arrayList[globalPosition].isSelected == "A") {
            if (arrayList[globalPosition].CorrectAnswer.lowercase().trim() == "a") {
                option1.setBackgroundColor(Color.GREEN)
            } else {
                option1.setBackgroundColor(Color.RED)
            }
        } else if (arrayList[globalPosition].isSelected == "B") {
            if (arrayList[globalPosition].CorrectAnswer.lowercase().trim() == "b") {
                option2.setBackgroundColor(Color.GREEN)
            } else {
                option2.setBackgroundColor(Color.RED)
            }
        } else if (arrayList[globalPosition].isSelected == "C") {
            if (arrayList[globalPosition].CorrectAnswer.lowercase().trim() == "c") {
                option3.setBackgroundColor(Color.GREEN)
            } else {
                option3.setBackgroundColor(Color.RED)
            }
        } else if (arrayList[globalPosition].isSelected == "D") {
            if (arrayList[globalPosition].CorrectAnswer.lowercase().trim() == "d") {
                option4.setBackgroundColor(Color.GREEN)
            } else {
                option4.setBackgroundColor(Color.RED)
            }

        } else {

        }
        hideShowButtons()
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