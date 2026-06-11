package com.example.toutiaoandriod.model

import com.google.gson.annotations.SerializedName

data class Article(
    val id: Int,
    val title: String,
    val source: String,
    @SerializedName("view_count")
    val viewCount: Int,
    @SerializedName("published_at")
    val publishedAt: String,
    @SerializedName("cover_image")
    val coverImage: String?
) {
    val images: List<String>
        get() = if (coverImage.isNullOrBlank()) {
            emptyList()
        } else {
            coverImage.split(",").map { it.trim() }.filter { it.isNotBlank() }
        }

    val imageCount: Int get() = images.size
}

data class NewsApiResponse(
    val data: List<Article>
)
