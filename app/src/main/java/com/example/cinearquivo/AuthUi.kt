package com.example.cinearquivo

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

fun setupAuthScreen(activity: AppCompatActivity) {
    WindowCompat.setDecorFitsSystemWindows(activity.window, false)
    val form = activity.findViewById<View>(R.id.authForm)
    ViewCompat.setOnApplyWindowInsetsListener(form) { view, insets ->
        val space = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
                or WindowInsetsCompat.Type.displayCutout()
        )
        view.setPadding(space.left, space.top, space.right, space.bottom)
        insets
    }
}
