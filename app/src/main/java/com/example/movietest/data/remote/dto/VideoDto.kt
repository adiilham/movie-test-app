package com.example.movietest.data.remote.dto

import com.example.movietest.domain.model.Video
import com.google.gson.annotations.SerializedName

data class VideoResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("results") val results: List<VideoDto>
)

data class VideoDto(
    @SerializedName("id") val id: String,
    @SerializedName("key") val key: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("site") val site: String?,
    @SerializedName("type") val type: String?
) {
    fun toDomain(): Video = Video(
        id = id,
        key = key ?: "",
        name = name ?: "",
        site = site ?: "",
        type = type ?: ""
    )
}
