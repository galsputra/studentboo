package com.ubaya.studentboo.util

import android.content.Context
import android.content.SharedPreferences

class SessionManager(private val context: Context) {

    companion object {
        const val SHARED_FILE = "com.ubaya.studentboo"
        const val KEY_USER_ID = "user_id"
        const val KEY_NAMA = "nama"
    }

    private fun getShared(): SharedPreferences {
        return context.getSharedPreferences(SHARED_FILE, Context.MODE_PRIVATE)
    }

    fun saveSession(userId: Int, nama: String) {
        val editor: SharedPreferences.Editor = getShared().edit()
        editor.putInt(KEY_USER_ID, userId)
        editor.putString(KEY_NAMA, nama)
        editor.apply()
    }

    fun getUserId(): Int {
        return getShared().getInt(KEY_USER_ID, 0)
    }

    fun getNama(): String {
        return getShared().getString(KEY_NAMA, "") ?: ""
    }

    fun isLoggedIn(): Boolean {
        return getUserId() != 0
    }

    fun clear() {
        val editor: SharedPreferences.Editor = getShared().edit()
        editor.clear()
        editor.apply()
    }
}