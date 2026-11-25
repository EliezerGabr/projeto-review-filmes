package com.example.cinearquivo

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity

class AuthSession(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences("auth_session", Context.MODE_PRIVATE)

    val userId: Int get() = preferences.getInt("user_id", 0)
    val name: String get() = preferences.getString("name", "").orEmpty()

    fun signIn(activity: AppCompatActivity, user: User) {
        preferences.edit().putInt("user_id", user.id).putString("name", user.name).apply()
        openScreen(activity, MainActivity::class.java)
    }

    fun signOut(activity: AppCompatActivity) {
        preferences.edit().clear().apply()
        openScreen(activity, LoginActivity::class.java)
    }

    fun requireUser(activity: AppCompatActivity): Int {
        if (userId == 0) openScreen(activity, LoginActivity::class.java)
        return userId
    }

    private fun openScreen(activity: AppCompatActivity, destination: Class<*>) {
        activity.startActivity(Intent(activity, destination).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        ))
        activity.finish()
    }
}
