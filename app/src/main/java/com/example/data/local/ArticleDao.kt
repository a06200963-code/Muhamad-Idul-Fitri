package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Query("SELECT * FROM articles WHERE categoryId = :categoryId ORDER BY publishedAtMillis DESC")
    fun observeByCategory(categoryId: String): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE isBookmarked = 1 ORDER BY cachedAtMillis DESC, publishedAtMillis DESC")
    fun observeBookmarked(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<ArticleEntity?>

    @Query("SELECT * FROM articles WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ArticleEntity?

    @Query("SELECT id FROM articles WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Query("SELECT id FROM articles WHERE isRead = 1")
    suspend fun getReadIds(): List<String>

    @Query(
        "SELECT * FROM articles WHERE title LIKE '%' || :query || '%' OR summary LIKE '%' || :query || '%' OR sourceName LIKE '%' || :query || '%' ORDER BY publishedAtMillis DESC"
    )
    suspend fun searchLocal(query: String): List<ArticleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(articles: List<ArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(article: ArticleEntity)

    @Query("UPDATE articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("UPDATE articles SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE articles SET imageUrl = COALESCE(:imageUrl, imageUrl), fullContent = CASE WHEN length(:fullContent) > length(fullContent) THEN :fullContent ELSE fullContent END WHERE id = :id")
    suspend fun updateEnrichedDetails(id: String, imageUrl: String?, fullContent: String)

    @Query("DELETE FROM articles WHERE categoryId = :categoryId AND isBookmarked = 0 AND cachedAtMillis < :olderThanMillis")
    suspend fun pruneOldCache(categoryId: String, olderThanMillis: Long)
}
