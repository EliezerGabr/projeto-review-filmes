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

    // LISTAR TODOS
    @Query("SELECT * FROM filmes ORDER BY id DESC")
    suspend fun getAll(): List<Movie>

    @Query("SELECT * FROM filmes WHERE id = :movieId")
    suspend fun getById(movieId: Int): Movie?

    // LISTAR FAVORITOS (nota >= 8)
    @Query("SELECT * FROM filmes WHERE watched = 1 AND rating >= 8 ORDER BY rating DESC, id DESC")
    suspend fun getFavorites(): List<Movie>

    // LISTAR ODIADOS (nota <= 4)
    @Query("SELECT * FROM filmes WHERE watched = 1 AND rating <= 4 ORDER BY rating ASC, id DESC")
    suspend fun getHated(): List<Movie>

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
