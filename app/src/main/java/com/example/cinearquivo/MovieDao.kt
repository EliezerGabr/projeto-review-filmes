package com.example.cinearquivo

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface MovieDao {

    // SALVAR
    @Insert
    suspend fun insert(movie: Movie)

    // LISTAR
    @Query("SELECT * FROM filmes ORDER BY id DESC")
    suspend fun getAll(): List<Movie>

    @Query("SELECT * FROM filmes WHERE id = :movieId")
    suspend fun getById(movieId: Int): Movie?

    // EDITAR
    @Update
    suspend fun update(movie: Movie)

    // EXCLUIR SOMENTE O COMENTÁRIO
    @Query("UPDATE filmes SET note = '' WHERE id = :movieId")
    suspend fun excluirComentario(movieId: Int)

    // EXCLUIR FILME
    @Delete
    suspend fun delete(movie: Movie)
}
