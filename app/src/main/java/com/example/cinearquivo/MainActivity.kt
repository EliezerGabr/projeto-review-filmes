package com.example.cinearquivo

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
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
        findViewById<MaterialButton>(R.id.favoritesButton).setOnClickListener {
            startActivity(Intent(this, FavoriteMoviesActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.hatedButton).setOnClickListener {
            startActivity(Intent(this, HatedMoviesActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadMovies()
    }

    private fun loadMovies() {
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

            movieList.setOnItemClickListener { _, _, position, _ ->
                val selectedMovie = movies[position]
                showMovieOptionsDialog(selectedMovie)
            }
        }
    }

    private fun showMovieOptionsDialog(movie: Movie) {
        val options = mutableListOf("Editar comentário")
        if (movie.note.isNotBlank()) {
            options.add("Excluir comentário")
        }
        options.add("Excluir filme do diário")

        MaterialAlertDialogBuilder(this)
            .setTitle(movie.title)
            .setItems(options.toTypedArray()) { _, which ->
                when (options[which]) {
                    "Editar comentário" -> showEditCommentDialog(movie)
                    "Excluir comentário" -> showDeleteCommentDialog(movie)
                    "Excluir filme do diário" -> showDeleteMovieDialog(movie)
                }
            }
            .show()
    }

    private fun showEditCommentDialog(movie: Movie) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_comment, null)
        val titleView = dialogView.findViewById<TextView>(R.id.dialogMovieTitle)
        val infoView = dialogView.findViewById<TextView>(R.id.dialogMovieInfo)
        val commentInput = dialogView.findViewById<TextInputEditText>(R.id.dialogCommentInput)

        titleView.text = movie.title
        infoView.text = buildString {
            append("★ ${movie.rating}/10  ·  ${movie.watchedOn}")
            if (movie.platform.isNotBlank()) append("  ·  ${movie.platform}")
        }
        commentInput.setText(movie.note)

        MaterialAlertDialogBuilder(this)
            .setTitle("Editar comentário")
            .setView(dialogView)
            .setPositiveButton("Salvar") { _, _ ->
                val newComment = commentInput.text?.toString()?.trim().orEmpty()
                lifecycleScope.launch {
                    val updatedMovie = movie.copy(note = newComment)
                    AppDatabase.get(applicationContext).movieDao().update(updatedMovie)
                    Toast.makeText(this@MainActivity, "Comentário salvo!", Toast.LENGTH_SHORT).show()
                    loadMovies()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showDeleteCommentDialog(movie: Movie) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Excluir comentário")
            .setMessage("Deseja mesmo excluir o comentário do filme \"${movie.title}\"?")
            .setPositiveButton("Excluir") { _, _ ->
                lifecycleScope.launch {
                    AppDatabase.get(applicationContext).movieDao().excluirComentario(movie.id)
                    Toast.makeText(this@MainActivity, "Comentário excluído!", Toast.LENGTH_SHORT).show()
                    loadMovies()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showDeleteMovieDialog(movie: Movie) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Excluir filme")
            .setMessage("Deseja remover \"${movie.title}\" do seu diário?")
            .setPositiveButton("Excluir") { _, _ ->
                lifecycleScope.launch {
                    AppDatabase.get(applicationContext).movieDao().delete(movie)
                    Toast.makeText(this@MainActivity, "Filme removido!", Toast.LENGTH_SHORT).show()
                    loadMovies()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
