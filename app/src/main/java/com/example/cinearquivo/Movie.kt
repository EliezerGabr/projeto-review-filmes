package com.example.cinearquivo

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "filmes")
data class Movie(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val watchedOn: String,
    val platform: String,
    val rating: Int,
    val note: String,
    @ColumnInfo(defaultValue = "''") val genre: String = "",
    @ColumnInfo(defaultValue = "1") val watched: Boolean = true,
    @ColumnInfo(defaultValue = "0") val userId: Int = 0
)
