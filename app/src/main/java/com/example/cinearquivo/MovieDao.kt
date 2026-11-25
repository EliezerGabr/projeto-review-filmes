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
    @Query("SELECT * FROM filmes WHERE userId = :userId ORDER BY id DESC")
    suspend fun getAll(userId: Int): List<Movie>

    @Query("SELECT * FROM filmes WHERE id = :movieId AND userId = :userId")
    suspend fun getById(movieId: Int, userId: Int): Movie?

    // LISTAR FAVORITOS (nota >= 8)
    @Query("SELECT * FROM filmes WHERE userId = :userId AND watched = 1 AND rating >= 8 ORDER BY rating DESC, id DESC")
    suspend fun getFavorites(userId: Int): List<Movie>

    // LISTAR ODIADOS (nota <= 4)
    @Query("SELECT * FROM filmes WHERE userId = :userId AND watched = 1 AND rating <= 4 ORDER BY rating ASC, id DESC")
    suspend fun getHated(userId: Int): List<Movie>

    @Query("UPDATE filmes SET userId = :userId WHERE userId = 0")
    suspend fun assignLegacyMovies(userId: Int)

    // EDITAR
    @Update
    suspend fun update(movie: Movie)

    @Query("UPDATE filmes SET note = :comment WHERE id = :movieId AND userId = :userId")
    suspend fun updateComment(movieId: Int, userId: Int, comment: String): Int

    // EXCLUIR SOMENTE O COMENTÁRIO
    @Query("UPDATE filmes SET note = '' WHERE id = :movieId")
    suspend fun excluirComentario(movieId: Int)

    // EXCLUIR FILME
    @Delete
    suspend fun delete(movie: Movie)
}
