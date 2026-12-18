package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val summary: String,
    val fullContent: String,
    val url: String,
    val imageUrl: String?,
    val sourceName: String,
    val categoryId: String,
    val publishedAtMillis: Long,
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false,
    val cachedAtMillis: Long = System.currentTimeMillis()
)
