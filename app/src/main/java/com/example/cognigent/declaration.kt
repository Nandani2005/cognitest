package com.example.cognigent

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

import com.example.exam.QuestionPage
import com.example.recycleview.Que
import org.json.JSONArray
import kotlin.math.log


class declaration : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_declaration)
        val close= findViewById<Button>(R.id.closetab)
        val chkbox = findViewById<CheckBox>(R.id.checkbox)
        val startbtn = findViewById<Button>(R.id.startbtn)
        val testNo = intent.getStringExtra("testNo")
        val subjectName = intent.getStringExtra("subjectName")

        close.setOnClickListener {
           finish()
        }
        startbtn.setOnClickListener {

            if (chkbox.isChecked == true) {
                val trf= Intent(this, QAPage::class.java)
                trf.putExtra("testNO", testNo)
                trf.putExtra("subjectName", subjectName)
                startActivity(trf)
                finish()
            } else {
            //    getQuestionsByCourseType("mba_fin")
                Toast.makeText(this, "Please tick the CheckBox", Toast.LENGTH_SHORT).show()
            }
        }
    }




}