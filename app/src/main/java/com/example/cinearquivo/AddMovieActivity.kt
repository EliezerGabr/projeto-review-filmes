package com.example.cinearquivo

import android.app.DatePickerDialog
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.RadioGroup
import android.widget.RatingBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddMovieActivity : AppCompatActivity() {
    private lateinit var titleInput: TextInputEditText
    private lateinit var genreInput: MaterialAutoCompleteTextView
    private lateinit var dateInput: TextInputEditText
    private lateinit var platformInput: TextInputEditText
    private lateinit var reviewInput: TextInputEditText
    private lateinit var ratingInput: RatingBar
    private lateinit var statusGroup: RadioGroup
    private lateinit var saveButton: MaterialButton
    private var editingMovie: Movie? = null
    private var userId: Int = 0
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_CineArquivo_Diary)
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_add_movie)
        userId = AuthSession(this).requireUser(this)
        if (userId == 0) return

        val form = findViewById<ScrollView>(R.id.movieForm)
        ViewCompat.setOnApplyWindowInsetsListener(form) { view, insets ->
            val space = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            view.setPadding(space.left, space.top, space.right, space.bottom)
            insets
        }
        titleInput = findViewById(R.id.titleInput)
        genreInput = findViewById(R.id.genreInput)
        dateInput = findViewById(R.id.dateInput)
        dateInput.keyListener = null
        platformInput = findViewById(R.id.platformInput)
        reviewInput = findViewById(R.id.reviewInput)
        ratingInput = findViewById(R.id.ratingInput)
        statusGroup = findViewById(R.id.statusGroup)
        saveButton = findViewById(R.id.saveMovieButton)
        ViewCompat.setAccessibilityHeading(findViewById(R.id.formTitle), true)
        titleInput.doAfterTextChanged {
            if (!it.isNullOrBlank()) findViewById<TextInputLayout>(R.id.titleLayout).error = null
        }

        genreInput.setAdapter(ArrayAdapter(
            this, android.R.layout.simple_dropdown_item_1line, resources.getStringArray(R.array.diary_genres)
        ))
        genreInput.setOnItemClickListener { _, _, _, _ ->
            findViewById<TextInputLayout>(R.id.genreLayout).error = null
        }
        if (savedInstanceState == null) dateInput.setText(dateFormat.format(Calendar.getInstance().time))
        dateInput.setOnClickListener { showDatePicker() }
        statusGroup.setOnCheckedChangeListener { _, _ -> updateWatchedFields() }
        ratingInput.setOnRatingBarChangeListener { _, rating, _ ->
            findViewById<TextView>(R.id.ratingValue).text =
                if (rating > 0) getString(R.string.diary_rating_value, rating)
                else getString(R.string.diary_rating_hint)
            if (rating > 0) findViewById<View>(R.id.ratingError).isVisible = false
        }
        updateWatchedFields()
        findViewById<View>(R.id.backButton).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.cancelButton).setOnClickListener { finish() }
        saveButton.setOnClickListener { saveMovie() }

        val movieId = intent.getIntExtra(EXTRA_MOVIE_ID, 0)
        if (movieId != 0) loadMovie(movieId, savedInstanceState == null)
    }

    private fun updateWatchedFields() {
        val watched = statusGroup.checkedRadioButtonId == R.id.watchedStatus
        findViewById<View>(R.id.watchedFields).isVisible = watched
        if (!watched) findViewById<View>(R.id.ratingError).isVisible = false
    }

    private fun showDatePicker() {
        val selectedDate = Calendar.getInstance()
        val savedDate = dateInput.text?.toString().orEmpty()
        if (savedDate.isNotBlank()) selectedDate.time = dateFormat.parse(savedDate) ?: selectedDate.time
        DatePickerDialog(this, { _, year, month, day ->
            selectedDate.set(year, month, day)
            dateInput.setText(dateFormat.format(selectedDate.time))
        }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH), selectedDate.get(Calendar.DAY_OF_MONTH))
            .apply { datePicker.maxDate = System.currentTimeMillis() }
            .show()
    }

    private fun loadMovie(movieId: Int, fillFields: Boolean) {
        findViewById<TextView>(R.id.formTitle).setText(R.string.diary_edit_title)
        findViewById<TextView>(R.id.formSubtitle).setText(R.string.diary_edit_subtitle)
        saveButton.setText(R.string.diary_save_changes)
        saveButton.isEnabled = false
        lifecycleScope.launch {
            try {
                val movie = AppDatabase.get(applicationContext).movieDao().getById(movieId, userId)
                if (movie == null) {
                    Toast.makeText(this@AddMovieActivity, R.string.diary_movie_not_found, Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }
                editingMovie = movie
                if (fillFields) {
                    titleInput.setText(movie.title)
                    genreInput.setText(movie.genre, false)
                    dateInput.setText(movie.watchedOn.ifBlank { dateFormat.format(Calendar.getInstance().time) })
                    platformInput.setText(movie.platform)
                    reviewInput.setText(movie.note)
                    ratingInput.rating = movie.rating / 2f
                    statusGroup.check(if (movie.watched) R.id.watchedStatus else R.id.plannedStatus)
                }
                saveButton.isEnabled = true
            } catch (_: SQLiteException) {
                Toast.makeText(this@AddMovieActivity, R.string.diary_load_error, Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    private fun saveMovie() {
        val title = titleInput.text?.toString()?.trim().orEmpty()
        val genre = genreInput.text?.toString()?.trim().orEmpty()
        val watched = statusGroup.checkedRadioButtonId == R.id.watchedStatus
        findViewById<TextInputLayout>(R.id.titleLayout).error =
            if (title.isBlank()) getString(R.string.diary_title_required) else null
        findViewById<TextInputLayout>(R.id.genreLayout).error =
            if (genre.isBlank()) getString(R.string.diary_genre_required) else null
        findViewById<View>(R.id.ratingError).isVisible = watched && ratingInput.rating == 0f

        when {
            title.isBlank() -> { titleInput.requestFocus(); return }
            genre.isBlank() -> { genreInput.requestFocus(); return }
            watched && ratingInput.rating == 0f -> {
                findViewById<ScrollView>(R.id.movieForm).smoothScrollTo(0, findViewById<View>(R.id.watchedFields).top)
                return
            }
            watched && dateInput.text.isNullOrBlank() -> {
                dateInput.error = getString(R.string.diary_date_required)
                return
            }
        }
        val movie = Movie(
            id = editingMovie?.id ?: 0,
            userId = userId,
            title = title,
            genre = genre,
            watched = watched,
            watchedOn = if (watched) dateInput.text.toString() else "",
            platform = if (watched) platformInput.text?.toString()?.trim().orEmpty() else "",
            rating = if (watched) (ratingInput.rating * 2).toInt() else 0,
            note = reviewInput.text?.toString()?.trim().orEmpty()
        )
        saveButton.isEnabled = false
        lifecycleScope.launch {
            try {
                val dao = AppDatabase.get(applicationContext).movieDao()
                if (editingMovie == null) dao.insert(movie) else dao.update(movie)
                val message = if (editingMovie == null) R.string.diary_saved else R.string.diary_updated
                Toast.makeText(this@AddMovieActivity, message, Toast.LENGTH_SHORT).show()
                finish()
            } catch (_: SQLiteException) {
                saveButton.isEnabled = true
                Toast.makeText(this@AddMovieActivity, R.string.diary_save_error, Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        const val EXTRA_MOVIE_ID = "movie_id"
    }
}
