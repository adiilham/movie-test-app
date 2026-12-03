package com.example.movietest.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.movietest.domain.model.Genre

@Entity(tableName = "genres")
data class GenreEntity(
    @PrimaryKey val id: Int,
    val name: String
) {
    fun toDomain(): Genre = Genre(id = id, name = name)
}

fun Genre.toEntity(): GenreEntity = GenreEntity(id = id, name = name)
