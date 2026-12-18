package com.example.data.remote

import com.example.data.local.ArticleEntity
import com.example.data.model.NewsCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

class NewsRemoteDataSource(
    private val client: OkHttpClient,
    private val parser: RssFeedParser,
    val contentExtractor: ArticleContentExtractor
) {
    suspend fun fetchCategoryNews(category: NewsCategory): List<ArticleEntity> = withContext(Dispatchers.IO) {
        val articles = mutableListOf<ArticleEntity>()

        val googleNewsUrl = buildGoogleNewsRssUrl(category.rssQuery)
        val googleItems = fetchRss(googleNewsUrl, category.id)
        articles.addAll(googleItems)

        if (category == NewsCategory.TERKINI) {
            val antaraItems = runCatching {
                fetchRss("https://sumsel.antaranews.com/rss/terkini.xml", category.id)
                    .filter { entity ->
                        val text = "${entity.title} ${entity.summary}".lowercase()
                        text.contains("linggau") ||
                            text.contains("musi rawas") ||
                            text.contains("muratara") ||
                            text.contains("silampari")
                    }
            }.getOrDefault(emptyList())
            articles.addAll(antaraItems)
        }

        articles
            .distinctBy { it.id }
            .sortedByDescending { it.publishedAtMillis }
    }

    suspend fun searchNews(query: String): List<ArticleEntity> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext emptyList()
        val fullQuery = if (trimmed.contains("linggau", ignoreCase = true)) {
            trimmed
        } else {
            "$trimmed Lubuklinggau"
        }
        val url = buildGoogleNewsRssUrl(fullQuery)
        fetchRss(url, NewsCategory.TERKINI.id)
            .distinctBy { it.id }
            .sortedByDescending { it.publishedAtMillis }
    }

    private fun buildGoogleNewsRssUrl(query: String): String {
        val encoded = URLEncoder.encode(query, "UTF-8")
        return "https://news.google.com/rss/search?q=$encoded&hl=id&gl=ID&ceid=ID:id"
    }

    private fun fetchRss(url: String, categoryId: String): List<ArticleEntity> {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "KabarLinggau/1.0 (Android)")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            val body = response.body?.string()
                ?: throw IllegalStateException("Empty RSS body")
            return parser.parse(body, categoryId)
        }
    }
}
