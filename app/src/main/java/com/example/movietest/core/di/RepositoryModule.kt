package com.example.movietest.core.di

import android.content.Context
import com.example.movietest.data.local.GenreDao
import com.example.movietest.data.local.MovieDao
import com.example.movietest.data.remote.TmdbApi
import com.example.movietest.data.repository.MovieRepositoryImpl
import com.example.movietest.data.repository.SessionRepositoryImpl
import com.example.movietest.domain.repository.MovieRepository
import com.example.movietest.domain.repository.SessionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideMovieRepository(
        api: TmdbApi,
        movieDao: MovieDao,
        genreDao: GenreDao
    ): MovieRepository {
        return MovieRepositoryImpl(api, movieDao, genreDao)
    }

    @Provides
    @Singleton
    fun provideSessionRepository(
        @ApplicationContext context: Context
    ): SessionRepository {
        return SessionRepositoryImpl(context)
    }
}
