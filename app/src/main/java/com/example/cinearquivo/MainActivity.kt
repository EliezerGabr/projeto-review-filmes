package com.example.cinearquivo

import android.content.Intent
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var movieAdapter: MovieAdapter
    private lateinit var filterGroup: ChipGroup
    private lateinit var emptyView: View
    private lateinit var emptyTitle: TextView
    private lateinit var emptyText: TextView
    private lateinit var countText: TextView
    private var movies = emptyList<Movie>()

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_CineArquivo_Diary)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (!setupMovieNavigation(this, R.id.navigationDiary)) return

        supportFragmentManager.setFragmentResultListener(EditCommentDialogFragment.REQUEST_KEY, this) { _, result ->
            saveComment(
                result.getInt(EditCommentDialogFragment.MOVIE_ID),
                result.getString(EditCommentDialogFragment.COMMENT).orEmpty()
            )
        }

        val movieList = findViewById<ListView>(R.id.movieList)

        // O cabeçalho rola junto com a lista, inclusive em telas pequenas.
        val header = layoutInflater.inflate(R.layout.view_main_header, movieList, false)
        movieList.addHeaderView(header, null, false)
        movieAdapter = MovieAdapter(this)
        movieList.adapter = movieAdapter
        filterGroup = header.findViewById(R.id.filterGroup)
        emptyView = header.findViewById(R.id.emptyView)
        emptyTitle = header.findViewById(R.id.emptyTitle)
        emptyText = header.findViewById(R.id.emptyText)
        countText = header.findViewById(R.id.countText)
        ViewCompat.setAccessibilityHeading(header.findViewById(R.id.diaryHeading), true)
        ViewCompat.setAccessibilityHeading(header.findViewById(R.id.listHeading), true)

        val name = AuthSession(this).name.substringBefore(' ')
        if (name.isNotBlank()) {
            header.findViewById<TextView>(R.id.greetingText).apply {
                text = getString(R.string.diary_greeting, name)
                isVisible = true
            }
        }
        header.findViewById<MaterialButton>(R.id.addMovieButton).setOnClickListener {
            startActivity(Intent(this, AddMovieActivity::class.java))
        }
        header.findViewById<MaterialButton>(R.id.logoutButton).setOnClickListener {
            AuthSession(this).signOut(this)
        }
        filterGroup.check(savedInstanceState?.getInt("selected_filter") ?: R.id.filterAll)
        filterGroup.setOnCheckedStateChangeListener { _, _ -> showMovies() }
        movieList.setOnItemClickListener { _, _, position, _ ->
            val movie = movieAdapter.getItem(position - movieList.headerViewsCount)
            if (movie != null) showMovieOptionsDialog(movie)
        }
    }

    override fun onResume() {
        super.onResume()
        loadMovies()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::filterGroup.isInitialized) outState.putInt("selected_filter", filterGroup.checkedChipId)
        super.onSaveInstanceState(outState)
    }

    private fun loadMovies() {
        val userId = AuthSession(this).userId
        if (userId == 0) return
        lifecycleScope.launch {
            try {
                movies = AppDatabase.get(applicationContext).movieDao().getAll(userId)
                showMovies()
            } catch (_: SQLiteException) {
                Toast.makeText(this@MainActivity, R.string.diary_load_error, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showMovies() {
        val filteredMovies = when (filterGroup.checkedChipId) {
            R.id.filterWatched -> movies.filter { it.watched }
            R.id.filterPlanned -> movies.filter { !it.watched }
            else -> movies
        }
        movieAdapter.setNotifyOnChange(false)
        movieAdapter.clear()
        movieAdapter.addAll(filteredMovies)
        movieAdapter.notifyDataSetChanged()
        countText.text = resources.getQuantityString(
            R.plurals.diary_movie_count, filteredMovies.size, filteredMovies.size
        )
        emptyView.isVisible = filteredMovies.isEmpty()
        when (filterGroup.checkedChipId) {
            R.id.filterWatched -> {
                emptyTitle.setText(R.string.diary_empty_watched_title)
                emptyText.setText(R.string.diary_empty_watched_message)
            }
            R.id.filterPlanned -> {
                emptyTitle.setText(R.string.diary_empty_planned_title)
                emptyText.setText(R.string.diary_empty_planned_message)
            }
            else -> {
                emptyTitle.setText(R.string.diary_empty_title)
                emptyText.setText(R.string.diary_empty_message)
            }
        }
    }

    private fun showMovieOptionsDialog(movie: Movie) {
        val options = mutableListOf(R.string.diary_edit_title, R.string.diary_edit_comment)
        if (movie.note.isNotBlank()) options.add(R.string.diary_delete_comment)
        options.add(R.string.diary_delete)
        MaterialAlertDialogBuilder(this)
            .setTitle(movie.title)
            .setItems(options.map { getString(it) }.toTypedArray()) { _, which ->
                when (options[which]) {
                    R.string.diary_edit_title -> startActivity(
                        Intent(this, AddMovieActivity::class.java)
                            .putExtra(AddMovieActivity.EXTRA_MOVIE_ID, movie.id)
                    )
                    R.string.diary_edit_comment -> showEditCommentDialog(movie)
                    R.string.diary_delete_comment -> showDeleteCommentDialog(movie)
                    R.string.diary_delete -> showDeleteMovieDialog(movie)
                }
            }
            .show()
    }

    private fun showEditCommentDialog(movie: Movie) {
        EditCommentDialogFragment.newInstance(movie)
            .show(supportFragmentManager, EditCommentDialogFragment.TAG)
    }

    private fun saveComment(movieId: Int, comment: String) {
        val userId = AuthSession(this).userId
        if (userId == 0) return
        lifecycleScope.launch {
            try {
                val updated = AppDatabase.get(applicationContext).movieDao()
                    .updateComment(movieId, userId, comment)
                val message = if (updated > 0) R.string.diary_comment_saved else R.string.diary_movie_not_found
                Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
                loadMovies()
            } catch (_: SQLiteException) {
                Toast.makeText(this@MainActivity, R.string.diary_action_error, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showDeleteCommentDialog(movie: Movie) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.diary_delete_comment)
            .setMessage(getString(R.string.diary_delete_comment_message, movie.title))
            .setPositiveButton(R.string.diary_delete_comment) { _, _ ->
                changeMovie(R.string.diary_comment_deleted) { it.excluirComentario(movie.id) }
            }
            .setNegativeButton(R.string.diary_cancel, null)
            .show()
    }

    private fun showDeleteMovieDialog(movie: Movie) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.diary_delete)
            .setMessage(getString(R.string.diary_delete_message, movie.title))
            .setPositiveButton(R.string.diary_delete) { _, _ ->
                changeMovie(R.string.diary_deleted) { it.delete(movie) }
            }
            .setNegativeButton(R.string.diary_cancel, null)
            .show()
    }

    private fun changeMovie(message: Int, operation: suspend (MovieDao) -> Unit) {
        lifecycleScope.launch {
            try {
                operation(AppDatabase.get(applicationContext).movieDao())
                Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
                loadMovies()
            } catch (_: SQLiteException) {
                Toast.makeText(this@MainActivity, R.string.diary_action_error, Toast.LENGTH_LONG).show()
            }
        }
    }
}
