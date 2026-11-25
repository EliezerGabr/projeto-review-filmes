package com.example.cinearquivo

import android.app.Dialog
import android.os.Bundle
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

class EditCommentDialogFragment : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val movie = requireArguments()
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_comment, null)
        dialogView.findViewById<TextView>(R.id.dialogMovieTitle).text = movie.getString(TITLE)
        dialogView.findViewById<TextView>(R.id.dialogMovieInfo).text =
            if (movie.getBoolean(WATCHED)) getString(R.string.diary_rating_value, movie.getInt(RATING) / 2f)
            else getString(R.string.diary_planned)

        val commentInput = dialogView.findViewById<TextInputEditText>(R.id.dialogCommentInput)
        commentInput.setText(savedInstanceState?.getString(DRAFT) ?: movie.getString(COMMENT))

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.diary_edit_comment)
            .setView(dialogView)
            .setPositiveButton(R.string.diary_save_changes) { _, _ ->
                val result = Bundle().apply {
                    putInt(MOVIE_ID, movie.getInt(MOVIE_ID))
                    putString(COMMENT, commentInput.text?.toString()?.trim().orEmpty())
                }
                parentFragmentManager.setFragmentResult(REQUEST_KEY, result)
            }
            .setNegativeButton(R.string.diary_cancel, null)
            .create()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val input = dialog?.findViewById<TextInputEditText>(R.id.dialogCommentInput)
        if (input != null) outState.putString(DRAFT, input.text?.toString().orEmpty())
    }

    companion object {
        const val TAG = "edit_comment"
        const val REQUEST_KEY = "edit_comment_result"
        const val MOVIE_ID = "movie_id"
        const val COMMENT = "comment"
        private const val TITLE = "movie_title"
        private const val WATCHED = "watched"
        private const val RATING = "rating"
        private const val DRAFT = "draft_comment"

        fun newInstance(movie: Movie) = EditCommentDialogFragment().apply {
            arguments = Bundle().apply {
                putInt(MOVIE_ID, movie.id)
                putString(TITLE, movie.title)
                putBoolean(WATCHED, movie.watched)
                putInt(RATING, movie.rating)
                putString(COMMENT, movie.note)
            }
        }
    }
}
