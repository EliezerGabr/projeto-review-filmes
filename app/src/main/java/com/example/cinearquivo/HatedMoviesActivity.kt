package com.example.cinearquivo

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class HatedMoviesActivity : AppCompatActivity() {
    private lateinit var hatedMovieList: ListView
    private lateinit var hatedEmptyText: TextView
    private lateinit var hatedCountText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_CineArquivo_Diary)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hated_movies)
        if (!setupMovieNavigation(this, R.id.navigationHated)) return

        hatedMovieList = findViewById(R.id.hatedMovieList)
        hatedEmptyText = findViewById(R.id.hatedEmptyText)
        hatedCountText = findViewById(R.id.hatedCountText)

        findViewById<MaterialButton>(R.id.backFromHatedButton).setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadHated()
    }

    private fun loadHated() {
        val userId = AuthSession(this).userId
        if (userId == 0) return
        lifecycleScope.launch {
            val hated = AppDatabase.get(applicationContext).movieDao().getHated(userId)
            hatedEmptyText.visibility = if (hated.isEmpty()) View.VISIBLE else View.GONE
            hatedMovieList.visibility = if (hated.isEmpty()) View.GONE else View.VISIBLE
            hatedCountText.text = when (hated.size) {
                0 -> getString(R.string.hated_empty_count)
                1 -> "1 filme odiado no seu diário"
                else -> "${hated.size} filmes odiados no seu diário"
            }
            hatedMovieList.adapter = ArrayAdapter(
                this@HatedMoviesActivity,
                android.R.layout.simple_list_item_1,
                hated.map { movie ->
                    buildString {
                        append(movie.title)
                        append("\n★ ")
                        append(getString(R.string.diary_rating_value, movie.rating / 2f))
                        append("  ·  ${movie.watchedOn}")
                        if (movie.platform.isNotBlank()) append("  ·  ${movie.platform}")
                        if (movie.note.isNotBlank()) append("\n“${movie.note}”")
                    }
                }
            )
        }
    }
}
