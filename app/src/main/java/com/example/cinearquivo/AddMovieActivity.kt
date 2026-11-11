package com.example.cinearquivo

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddMovieActivity : AppCompatActivity() {
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_movie)

        val titleInput = findViewById<TextInputEditText>(R.id.titleInput)
        val dateInput = findViewById<TextInputEditText>(R.id.dateInput)
        val platformInput = findViewById<TextInputEditText>(R.id.platformInput)
        val reviewInput = findViewById<TextInputEditText>(R.id.reviewInput)
        val ratingInput = findViewById<RatingBar>(R.id.ratingInput)

        dateInput.setText(dateFormat.format(Calendar.getInstance().time))
        dateInput.setOnClickListener {
            val today = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                dateInput.setText(String.format(Locale("pt", "BR"), "%02d/%02d/%04d", day, month + 1, year))
            }, today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH)).show()
        }

        findViewById<MaterialButton>(R.id.cancelButton).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.saveMovieButton).setOnClickListener {
            val title = titleInput.text?.toString()?.trim().orEmpty()
            if (title.isBlank()) {
                titleInput.error = "O título é obrigatório"
                return@setOnClickListener
            }
            if (dateInput.text.isNullOrBlank()) {
                dateInput.error = "Escolha a data em que assistiu"
                return@setOnClickListener
            }

            val movie = Movie(
                title = title,
                watchedOn = dateInput.text.toString(),
                platform = platformInput.text?.toString()?.trim().orEmpty(),
                rating = (ratingInput.rating * 2).toInt().coerceIn(0, 10),
                note = reviewInput.text?.toString()?.trim().orEmpty()
            )
            lifecycleScope.launch {
                AppDatabase.get(applicationContext).movieDao().insert(movie)
                Toast.makeText(this@AddMovieActivity, "Filme adicionado ao diário", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
