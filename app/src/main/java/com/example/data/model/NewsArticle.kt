package com.example.data.model

data class NewsArticle(
    val id: String,
    val title: String,
    val summary: String,
    val fullContent: String,
    val url: String,
    val imageUrl: String?,
    val sourceName: String,
    val categoryId: String,
    val publishedAtMillis: Long,
    val publishedRelative: String,
    val publishedFormatted: String,
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false
)
