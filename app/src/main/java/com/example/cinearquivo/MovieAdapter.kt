package com.example.cinearquivo

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.RatingBar
import android.widget.TextView
import androidx.core.view.isVisible

class MovieAdapter(context: Context) : ArrayAdapter<Movie>(context, 0) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_movie, parent, false)
        val movie = getItem(position) ?: return view

        view.findViewById<TextView>(R.id.movieTitle).text = movie.title
        view.findViewById<TextView>(R.id.movieGenre).text =
            movie.genre.ifBlank { context.getString(R.string.diary_no_genre) }
        view.findViewById<TextView>(R.id.movieStatus).setText(
            if (movie.watched) R.string.diary_watched else R.string.diary_planned
        )
        view.findViewById<View>(R.id.movieRatingRow).isVisible = movie.watched
        // A nota continua de 0 a 10 no banco; na tela ela vira 5 estrelas.
        view.findViewById<RatingBar>(R.id.movieRating).rating = movie.rating / 2f
        view.findViewById<TextView>(R.id.movieRatingText).text =
            context.getString(R.string.diary_rating_value, movie.rating / 2f)

        val details = listOf(movie.watchedOn, movie.platform).filter { it.isNotBlank() }.joinToString(" · ")
        view.findViewById<TextView>(R.id.movieDetails).apply {
            text = details
            isVisible = movie.watched && details.isNotBlank()
        }
        view.findViewById<TextView>(R.id.movieReview).apply {
            text = movie.note
            isVisible = movie.note.isNotBlank()
        }
        return view
    }
}
