package com.example.cinearquivo

import android.content.Intent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

fun setupMovieNavigation(activity: AppCompatActivity, currentItem: Int): Boolean {
    if (AuthSession(activity).requireUser(activity) == 0) return false
    WindowCompat.setDecorFitsSystemWindows(activity.window, false)
    val screen = activity.findViewById<View>(R.id.movieScreen)
    ViewCompat.setOnApplyWindowInsetsListener(screen) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        // O espaco das barras ja foi aplicado na tela inteira.
        WindowInsetsCompat.CONSUMED
    }

    val navigation = activity.findViewById<BottomNavigationView>(R.id.movieNavigation)
    navigation.selectedItemId = currentItem
    navigation.setOnItemSelectedListener { item ->
        if (item.itemId == currentItem) return@setOnItemSelectedListener true

        val destination = when (item.itemId) {
            R.id.navigationDiary -> MainActivity::class.java
            R.id.navigationFavorites -> FavoriteMoviesActivity::class.java
            R.id.navigationHated -> HatedMoviesActivity::class.java
            else -> return@setOnItemSelectedListener false
        }
        val intent = Intent(activity, destination).addFlags(
            Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        )
        activity.startActivity(intent)
        if (currentItem != R.id.navigationDiary) activity.finish()

        // Cada Activity mantem selecionada a sua propria aba.
        false
    }
    return true
}
