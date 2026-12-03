package com.example.movietest.core.di

import android.content.Context
import androidx.room.Room
import com.example.movietest.data.local.GenreDao
import com.example.movietest.data.local.MovieDao
import com.example.movietest.data.local.MovieDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideMovieDatabase(@ApplicationContext context: Context): MovieDatabase {
        return Room.databaseBuilder(
            context,
            MovieDatabase::class.java,
            "movie_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideMovieDao(database: MovieDatabase): MovieDao {
        return database.movieDao
    }

    @Provides
    @Singleton
    fun provideGenreDao(database: MovieDatabase): GenreDao {
        return database.genreDao
    }
}
