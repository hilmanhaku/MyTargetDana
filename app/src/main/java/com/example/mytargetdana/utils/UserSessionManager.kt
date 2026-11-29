package com.example.mytargetdana.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.mytargetdana.model.User

class UserSessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    fun saveUserSession(uid: String, username: String, displayName: String, photoUrl: String = "") {
        prefs.edit()
            .putString("KEY_UID", uid)
            .putString("KEY_USERNAME", username)
            .putString("KEY_DISPLAY_NAME", displayName)
            .putString("KEY_PHOTO_URL", photoUrl)
            .putBoolean("KEY_IS_LOGGED_IN", true)
            .apply()
    }

    fun getUserSession(): User? {
        val isLoggedIn = prefs.getBoolean("KEY_IS_LOGGED_IN", false)
        if (!isLoggedIn) return null

        val uid = prefs.getString("KEY_UID", "local_user_1") ?: "local_user_1"
        val username = prefs.getString("KEY_USERNAME", "User") ?: "User"
        val displayName = prefs.getString("KEY_DISPLAY_NAME", username) ?: username
        val photoUrl = prefs.getString("KEY_PHOTO_URL", "") ?: ""

        return User(
            uid = uid,
            username = username,
            displayName = displayName,
            photoUrl = photoUrl
        )
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean("KEY_IS_LOGGED_IN", false)

    fun logout() {
        prefs.edit().clear().apply()
    }
}
