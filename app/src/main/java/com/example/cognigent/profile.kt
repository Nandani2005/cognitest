package com.example.cognigent

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.DBHelper
import com.example.cognigent.common.Common

class profile : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var email: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        email = intent.getStringExtra("email") ?: ""
        dbHelper = DBHelper(this)
        val newSubject = intent.getStringExtra("newSubject")
        val user = dbHelper.getUserNameAndCourse(email)

        findViewById<TextView>(R.id.profilename).text = "Name: " + user?.first
        findViewById<TextView>(R.id.profileemail).text = "Email: " + email
        findViewById<TextView>(R.id.profilecourse).text = "Course: " + user?.second

        // 🔹 Bottom nav → Progress
        findViewById<ImageView>(R.id.nav_progress).setOnClickListener {
            startActivity(Intent(this, progress::class.java).apply {
                putExtra("email", email)
                putExtra("newSubject", user?.second)
            })
        }

        // 🔹 Bottom nav → Home
        findViewById<ImageView>(R.id.nav_home).setOnClickListener {
            startActivity(Intent(this, homepage::class.java).apply {
                putExtra("email", email)
            })
        }

        // 🔹 Back button → Home
        findViewById<TextView>(R.id.backIc).setOnClickListener {
            startActivity(Intent(this, homepage::class.java).apply {
                putExtra("email", email)
            })
        }

        // 🔹 Edit profile
        findViewById<TextView>(R.id.editbtn).setOnClickListener {
            val intent = Intent(this, EditProfile::class.java)
            intent.putExtra("email", email)
            startActivity(intent)
        }

        // 🔹 Logout
        findViewById<TextView>(R.id.logout).setOnClickListener {
            showLogoutPopup()
        }

        // 🔹 Delete account
        findViewById<TextView>(R.id.deleteId).setOnClickListener {
            showDeletePopup()
        }
    }

    // ✅ Logout popup
    private fun showLogoutPopup() {
        val inflater = layoutInflater
        val popupView = inflater.inflate(R.layout.logout_popup, null)

        val popupWindow = PopupWindow(
            popupView,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            true
        )

        popupWindow.showAtLocation(findViewById(android.R.id.content), Gravity.CENTER, 0, 0)

        val confirmBtn = popupView.findViewById<Button>(R.id.yesButton)
        val cancelBtn = popupView.findViewById<Button>(R.id.noButton)

        confirmBtn.setOnClickListener {
            popupWindow.dismiss()
            Common.clearAll(this) // only clear session
            val intent = Intent(this, loginpage::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        }

        cancelBtn.setOnClickListener {
            popupWindow.dismiss()
        }
    }

    // ✅ Delete popup
    private fun showDeletePopup() {
        val inflater = layoutInflater
        val popupView = inflater.inflate(R.layout.delete_popup, null) // reuse same layout

        val popupWindow = PopupWindow(
            popupView,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            true
        )

        popupWindow.showAtLocation(findViewById(android.R.id.content), Gravity.CENTER, 0, 0)

        val confirmBtn = popupView.findViewById<Button>(R.id.yesButton)
        val cancelBtn = popupView.findViewById<Button>(R.id.noButton)

        confirmBtn.setOnClickListener {
            popupWindow.dismiss()
            val deleted = dbHelper.deleteUserId(email)
            if (deleted) {
                Common.clearAll(this) // clear session also
                Toast.makeText(this, "Account deleted permanently", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, loginpage::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            } else {
                Toast.makeText(this, "Failed to delete account", Toast.LENGTH_SHORT).show()
            }
        }

        cancelBtn.setOnClickListener {
            popupWindow.dismiss()
        }
    }
}
