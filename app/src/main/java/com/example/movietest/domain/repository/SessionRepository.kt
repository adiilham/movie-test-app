package com.example.movietest.domain.repository

interface SessionRepository {
    suspend fun getGuestSessionToken(): String?
    suspend fun saveGuestSessionToken(token: String)
}