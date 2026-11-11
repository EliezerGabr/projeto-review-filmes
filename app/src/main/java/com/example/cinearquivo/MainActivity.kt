package com.example.cinearquivo

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var movieList: ListView
    private lateinit var emptyText: TextView
    private lateinit var countText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        movieList = findViewById(R.id.movieList)
        emptyText = findViewById(R.id.emptyText)
        countText = findViewById(R.id.countText)
        val name = intent.getStringExtra("email")?.substringBefore('@')
        if (!name.isNullOrBlank()) findViewById<TextView>(R.id.greetingText).text = "Oi, $name.\nO que ficou?"

        findViewById<MaterialButton>(R.id.addMovieButton).setOnClickListener {
            startActivity(Intent(this, AddMovieActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val movies = AppDatabase.get(applicationContext).movieDao().getAll()
            emptyText.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
            movieList.visibility = if (movies.isEmpty()) View.GONE else View.VISIBLE
            countText.text = when (movies.size) {
                0 -> "Sua história na tela grande começa aqui."
                1 -> "1 filme guardado no seu diário"
                else -> "${movies.size} filmes guardados no seu diário"
            }
            movieList.adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_list_item_1,
                movies.map { movie ->
                    buildString {
                        append(movie.title)
                        append("\n★ ${movie.rating}/10  ·  ${movie.watchedOn}")
                        if (movie.platform.isNotBlank()) append("  ·  ${movie.platform}")
                        if (movie.note.isNotBlank()) append("\n“${movie.note}”")
                    }
                }
            )
        }
    }
}
