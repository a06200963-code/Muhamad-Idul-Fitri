package com.example.data.repository

import com.example.data.local.ArticleDao
import com.example.data.local.ArticleEntity
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.remote.NewsRemoteDataSource
import com.example.util.TimeFormatter
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NewsRepository(
    private val dao: ArticleDao,
    private val remote: NewsRemoteDataSource
) {
    fun observeCategory(category: NewsCategory): Flow<List<NewsArticle>> =
        dao.observeByCategory(category.id).map { list -> list.map { it.toDomain() } }

    fun observeBookmarks(): Flow<List<NewsArticle>> =
        dao.observeBookmarked().map { list -> list.map { it.toDomain() } }

    fun observeArticle(id: String): Flow<NewsArticle?> =
        dao.observeById(id).map { it?.toDomain() }

    suspend fun refreshCategory(category: NewsCategory): Result<Unit> = runCatching {
        val fetched = remote.fetchCategoryNews(category)
        val bookmarkedIds = dao.getBookmarkedIds().toHashSet()
        val readIds = dao.getReadIds().toHashSet()

        val merged = fetched.map { entity ->
            val existing = dao.getById(entity.id)
            entity.copy(
                imageUrl = entity.imageUrl ?: existing?.imageUrl,
                fullContent = if ((existing?.fullContent?.length ?: 0) > entity.fullContent.length) {
                    existing!!.fullContent
                } else {
                    entity.fullContent
                },
                isBookmarked = entity.id in bookmarkedIds,
                isRead = entity.id in readIds,
                cachedAtMillis = System.currentTimeMillis()
            )
        }

        if (merged.isNotEmpty()) {
            dao.upsertAll(merged)
            val weekAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
            dao.pruneOldCache(category.id, weekAgo)

            // Enrich top 6 stories without images in parallel so Hero & top feed have rich visuals
            enrichMissingThumbnails(merged.filter { it.imageUrl == null }.take(6))
        }
    }

    private suspend fun enrichMissingThumbnails(articles: List<ArticleEntity>) {
        if (articles.isEmpty()) return
        coroutineScope {
            articles.map { article ->
                async {
                    val details = remote.contentExtractor.extract(article.url)
                    if (details.imageUrl != null || !details.bodyText.isNullOrBlank()) {
                        dao.updateEnrichedDetails(
                            id = article.id,
                            imageUrl = details.imageUrl,
                            fullContent = details.bodyText ?: article.fullContent
                        )
                    }
                }
            }.awaitAll()
        }
    }

    suspend fun enrichArticle(articleId: String) {
        val article = dao.getById(articleId) ?: return
        val details = remote.contentExtractor.extract(article.url)
        if (details.imageUrl != null || !details.bodyText.isNullOrBlank()) {
            dao.updateEnrichedDetails(
                id = article.id,
                imageUrl = details.imageUrl,
                fullContent = details.bodyText ?: article.fullContent
            )
        }
    }

    suspend fun searchNews(query: String): Result<List<NewsArticle>> = runCatching {
        val remoteResults = remote.searchNews(query)
        val bookmarkedIds = dao.getBookmarkedIds().toHashSet()
        val readIds = dao.getReadIds().toHashSet()

        val merged = remoteResults.map { entity ->
            val existing = dao.getById(entity.id)
            entity.copy(
                imageUrl = entity.imageUrl ?: existing?.imageUrl,
                fullContent = if ((existing?.fullContent?.length ?: 0) > entity.fullContent.length) {
                    existing!!.fullContent
                } else {
                    entity.fullContent
                },
                isBookmarked = entity.id in bookmarkedIds,
                isRead = entity.id in readIds
            )
        }
        if (merged.isNotEmpty()) {
            dao.upsertAll(merged)
        }
        merged.map { it.toDomain() }
    }.recoverCatching { throwable ->
        val local = dao.searchLocal(query)
        if (local.isNotEmpty()) {
            local.map { it.toDomain() }
        } else {
            throw throwable
        }
    }

    suspend fun toggleBookmark(articleId: String) {
        val current = dao.getById(articleId) ?: return
        dao.setBookmarked(articleId, !current.isBookmarked)
    }

    suspend fun markAsRead(articleId: String) {
        dao.markRead(articleId)
    }

    private fun ArticleEntity.toDomain(): NewsArticle = NewsArticle(
        id = id,
        title = title,
        summary = summary,
        fullContent = fullContent,
        url = url,
        imageUrl = imageUrl,
        sourceName = sourceName,
        categoryId = categoryId,
        publishedAtMillis = publishedAtMillis,
        publishedRelative = TimeFormatter.formatRelativeTime(publishedAtMillis),
        publishedFormatted = TimeFormatter.formatFullDate(publishedAtMillis),
        isBookmarked = isBookmarked,
        isRead = isRead
    )
}
