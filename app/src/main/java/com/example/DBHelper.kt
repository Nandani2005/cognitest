package com.example

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "CognigentDB"
        private const val DATABASE_VERSION = 2
        private const val TABLE_USERS = "users"

        private const val COL_ID = "id"
        private const val COL_NAME = "name"
        private const val COL_EMAIL = "email"
        private const val COL_PASSWORD = "password"
        private const val COL_COURSE = "course"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = """
            CREATE TABLE $TABLE_USERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_EMAIL TEXT UNIQUE NOT NULL,
                $COL_PASSWORD TEXT NOT NULL,
                $COL_COURSE TEXT
            )
        """.trimIndent()
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ✅ Insert new user (SignUp)
    fun insertUser(name: String, email: String, password: String, course: String = ""): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_EMAIL, email)
            put(COL_PASSWORD, password)
            put(COL_COURSE, course) // will be empty initially
        }
        val result = db.insert(TABLE_USERS, null, values)
        db.close()
        return result != -1L
    }

    // ✅ Login check
    fun checkUser(email: String, password: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE $COL_EMAIL=? AND $COL_PASSWORD=?",
            arrayOf(email, password)
        )
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    // ✅ Check if email already registered
    fun isEmailRegistered(email: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS WHERE $COL_EMAIL=?", arrayOf(email))
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    // ✅ Get username & course by email
    fun getUserNameAndCourse(email: String): Pair<String, String>? {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_NAME, $COL_COURSE FROM $TABLE_USERS WHERE $COL_EMAIL=?",
            arrayOf(email)
        )
        var result: Pair<String, String>? = null
        if (cursor.moveToFirst()) {
            val name = cursor.getString(0)
            val course = cursor.getString(1)
            result = Pair(name, course)
        }
        cursor.close()
        db.close()
        return result
    }

    // ✅ Get password (for EditProfile prefill if needed)
    fun getPassword(email: String): String? {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_PASSWORD FROM $TABLE_USERS WHERE $COL_EMAIL=?",
            arrayOf(email)
        )
        var password: String? = null
        if (cursor.moveToFirst()) {
            password = cursor.getString(0)
        }
        cursor.close()
        db.close()
        return password
    }

    // ✅ Update profile WITH password change
    fun updateUserProfileWithEmailChange(
        oldEmail: String,
        newEmail: String,
        newName: String,
        newCourse: String,
        newPassword: String
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_EMAIL, newEmail)
            put(COL_NAME, newName)
            put(COL_COURSE, newCourse)
            put(COL_PASSWORD, newPassword)
        }
        val result = db.update(TABLE_USERS, values, "$COL_EMAIL=?", arrayOf(oldEmail))
        db.close()
        return result > 0
    }
    fun updateCourse(email: String, newCourse: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_COURSE, newCourse)
        }
        val result = db.update(TABLE_USERS, values, "$COL_EMAIL=?", arrayOf(email))
        db.close()
        return result > 0
    }
    // ✅ Update password for a user
    fun updatePassword(email: String, newPassword: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_PASSWORD, newPassword)
        }
        val result = db.update(TABLE_USERS, values, "$COL_EMAIL=?", arrayOf(email))
        db.close()
        return result > 0
    }


    // ✅ Update profile WITHOUT password change
    fun updateUserProfileWithEmailChangeNoPassword(
        oldEmail: String,
        newEmail: String,
        newName: String,
        newCourse: String
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_EMAIL, newEmail)
            put(COL_NAME, newName)
            put(COL_COURSE, newCourse)
        }
        val result = db.update(TABLE_USERS, values, "$COL_EMAIL=?", arrayOf(oldEmail))
        db.close()
        return result > 0
    }

    // ✅ Permanently delete account
    fun deleteUserId(email: String): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_USERS, "$COL_EMAIL=?", arrayOf(email))
        db.close()
        return result > 0
    }
}
