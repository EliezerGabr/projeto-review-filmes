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

class FavoriteMoviesActivity : AppCompatActivity() {
    private lateinit var favMovieList: ListView
    private lateinit var favEmptyText: TextView
    private lateinit var favCountText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_CineArquivo_Diary)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorite_movies)
        if (!setupMovieNavigation(this, R.id.navigationFavorites)) return

        favMovieList = findViewById(R.id.favMovieList)
        favEmptyText = findViewById(R.id.favEmptyText)
        favCountText = findViewById(R.id.favCountText)

        findViewById<MaterialButton>(R.id.backFromFavButton).setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        val userId = AuthSession(this).userId
        if (userId == 0) return
        lifecycleScope.launch {
            val favorites = AppDatabase.get(applicationContext).movieDao().getFavorites(userId)
            favEmptyText.visibility = if (favorites.isEmpty()) View.VISIBLE else View.GONE
            favMovieList.visibility = if (favorites.isEmpty()) View.GONE else View.VISIBLE
            favCountText.text = when (favorites.size) {
                0 -> getString(R.string.favorites_empty_count)
                1 -> "1 filme favorito no seu diário"
                else -> "${favorites.size} filmes favoritos no seu diário"
            }
            favMovieList.adapter = ArrayAdapter(
                this@FavoriteMoviesActivity,
                android.R.layout.simple_list_item_1,
                favorites.map { movie ->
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
