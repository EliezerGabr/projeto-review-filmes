package com.example.cinearquivo

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MovieDao {
    @Insert
    suspend fun insert(movie: Movie)

    @Query("SELECT * FROM filmes ORDER BY id DESC")
    suspend fun getAll(): List<Movie>
}
