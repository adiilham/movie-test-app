package com.example.movietest.data.remote.dto

import com.example.movietest.domain.model.Review
import com.google.gson.annotations.SerializedName

data class ReviewResponse(
    @SerializedName("page") val page: Int,
    @SerializedName("results") val results: List<ReviewDto>,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_results") val totalResults: Int
)

data class ReviewDto(
    @SerializedName("id") val id: String,
    @SerializedName("author") val author: String?,
    @SerializedName("content") val content: String?,
    @SerializedName("url") val url: String?
) {
    fun toDomain(): Review = Review(
        id = id,
        author = author ?: "",
        content = content ?: "",
        url = url ?: ""
    )
}
