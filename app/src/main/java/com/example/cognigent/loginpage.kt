package com.example.cognigent

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.DBHelper
import com.example.cognigent.common.Common

class loginpage : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Auto-login if session exists
        val savedEmail = Common.getString(this, "EMAIL")
        val savedName = Common.getString(this, "NAME")

        if (!savedEmail.isNullOrEmpty()) {
            if (savedEmail == "admin@gmail.com") {
                startActivity(Intent(this, AddQuestionActivity::class.java))
                finish()
                return
            } else {
                val dbHelper = DBHelper(this)
                val user = dbHelper.getUserNameAndCourse(savedEmail)

                if (user != null) {
                    val intent = Intent(this, coursePage::class.java)
                    intent.putExtra("name", savedName)
                    intent.putExtra("email", savedEmail)
                    startActivity(intent)
                    finish()
                    return
                } else {
                    // 🚨 Account deleted → clear session
                    Common.clearAll(this)
                }
            }
        }

        // If not logged in → show login/signup screen
        setContentView(R.layout.activity_loginpage)

        val dbHelper = DBHelper(this)

        val btnLogin = findViewById<TextView>(R.id.loginbtn)
        val SignUptab = findViewById<TextView>(R.id.signupbtn)
        val loginUnderline = findViewById<View>(R.id.loginUnderline)
        val signupUnderline = findViewById<View>(R.id.signupUnderline)

        val loginLayout = findViewById<LinearLayout>(R.id.signInLayout)
        val signUpLayout = findViewById<LinearLayout>(R.id.signUpLayout)

        // default → show login
        loginLayout.visibility = View.VISIBLE
        signUpLayout.visibility = View.GONE
        loginUnderline.visibility = View.VISIBLE
        signupUnderline.visibility = View.GONE

        btnLogin.setOnClickListener {
            loginLayout.visibility = View.VISIBLE
            signUpLayout.visibility = View.GONE
            loginUnderline.visibility = View.VISIBLE
            signupUnderline.visibility = View.GONE
        }

        SignUptab.setOnClickListener {
            loginLayout.visibility = View.GONE
            signUpLayout.visibility = View.VISIBLE
            loginUnderline.visibility = View.GONE
            signupUnderline.visibility = View.VISIBLE
        }

        // 🔹 Login
        val loginEmail = findViewById<EditText>(R.id.logInEmail)
        val loginPassword = findViewById<EditText>(R.id.logInPassword)
        val login = findViewById<Button>(R.id.logIn)

        login.setOnClickListener {
            val email = loginEmail.text.toString().trim()
            val password = loginPassword.text.toString().trim()

            if (email == "admin@gmail.com") {
                Common.putString(this, "EMAIL", email)
                Common.putString(this, "NAME", "Admin")

                startActivity(Intent(this, AddQuestionActivity::class.java))
                finish()
            } else if (dbHelper.checkUser(email, password)) {
                val user = dbHelper.getUserNameAndCourse(email)

                if (user != null) {
                    Common.putString(this, "EMAIL", email)
                    Common.putString(this, "NAME", user.first)

                    val intent = Intent(this, coursePage::class.java)
                    intent.putExtra("name", user.first)
                    intent.putExtra("email", email)
                    startActivity(intent)
                    finish()
                } else {
                    // 🚨 Deleted account
                    Toast.makeText(this, "Your account was deleted. Please sign up again.", Toast.LENGTH_LONG).show()
                    Common.clearAll(this)

                    loginLayout.visibility = View.GONE
                    signUpLayout.visibility = View.VISIBLE
                    loginUnderline.visibility = View.GONE
                    signupUnderline.visibility = View.VISIBLE
                }
            } else {
                Toast.makeText(this, "Invalid login", Toast.LENGTH_SHORT).show()
            }
        }

        // 🔹 Signup
        val signUp = findViewById<Button>(R.id.signUp)
        val name = findViewById<EditText>(R.id.name)
        val email = findViewById<EditText>(R.id.signUpEmail)
        val pass = findViewById<EditText>(R.id.signUpPassword)
        val confirm = findViewById<EditText>(R.id.signUpPasswordCon)
        val strengthText = findViewById<TextView>(R.id.passwordStrength)

        // ✅ Real-time password strength checker
        pass.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val password = s.toString()
                if (password.isEmpty()) {
                    strengthText.visibility = View.GONE
                } else {
                    strengthText.visibility = View.VISIBLE
                    val strength = getPasswordStrength(password)
                    strengthText.text = strength.first
                    strengthText.setTextColor(strength.second)
                }
            }
        })

        signUp.setOnClickListener {
            val enteredName = name.text.toString().trim()
            val enteredEmail = email.text.toString().trim()
            val password = pass.text.toString()
            val confirmPassword = confirm.text.toString()

            if (enteredName.isEmpty() || enteredEmail.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            } else if (!isPasswordValid(password)) {
                Toast.makeText(this, "Password must contain at least 1 capital letter, 1 number, and 1 special character", Toast.LENGTH_LONG).show()
            } else if (dbHelper.isEmailRegistered(enteredEmail)) {
                Toast.makeText(this, "User already exists", Toast.LENGTH_SHORT).show()
            } else {
                val success = dbHelper.insertUser(enteredName, enteredEmail, password)
                if (success) {
                    Common.putString(this, "EMAIL", enteredEmail)
                    Common.putString(this, "NAME", enteredName)

                    val intent = Intent(this, coursePage::class.java)
                    intent.putExtra("name", enteredName)
                    intent.putExtra("email", enteredEmail)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Signup failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // 🔹 Forget password
        val forget = findViewById<TextView>(R.id.forgetpass)
        forget.setOnClickListener {
            startActivity(Intent(this, forgetPassword::class.java))
        }
    }

    // ✅ Password validation (at least 1 capital, 1 number, 1 special char)
    private fun isPasswordValid(password: String): Boolean {
        val regex = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@\$!%*?&]).{6,}$".toRegex()
        return regex.matches(password)
    }

    // ✅ Password strength function
    private fun getPasswordStrength(password: String): Pair<String, Int> {
        var strengthPoints = 0

        if (password.length >= 6) strengthPoints++
        if (password.matches(".*[A-Z].*".toRegex())) strengthPoints++
        if (password.matches(".*[0-9].*".toRegex())) strengthPoints++
        if (password.matches(".*[@\$!%*?&].*".toRegex())) strengthPoints++

        return when (strengthPoints) {
            0, 1 -> Pair("Weak", android.graphics.Color.RED)
            2 -> Pair("Medium", android.graphics.Color.parseColor("#FFA500")) // Orange
            3 -> Pair("Strong", android.graphics.Color.parseColor("#228B22")) // Green
            4 -> Pair("Very Strong", android.graphics.Color.parseColor("#006400")) // Dark Green
            else -> Pair("Weak", android.graphics.Color.RED)
        }
    }
}
