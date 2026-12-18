package com.example.data.remote

import androidx.core.text.HtmlCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

data class ExtractedArticleDetails(
    val imageUrl: String?,
    val bodyText: String?
)

class ArticleContentExtractor(
    private val client: OkHttpClient
) {
    suspend fun extract(url: String): ExtractedArticleDetails = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .header("Accept", "text/html,application/xhtml+xml")
                .header("Accept-Language", "id-ID,id;q=0.9,en-US;q=0.8")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext ExtractedArticleDetails(null, null)
                }
                val html = response.body?.string()?.take(250_000) ?: return@withContext ExtractedArticleDetails(null, null)

                val ogImage = extractMetaContent(html, "og:image")
                    ?: extractMetaContent(html, "twitter:image")
                    ?: extractMetaContent(html, "twitter:image:src")

                val validImage = ogImage?.takeIf {
                    it.startsWith("http") &&
                        !it.contains("news.google.com") &&
                        !it.contains("lh3.googleusercontent.com/J6_coFbogxhRI9iM864NL_liGXvsQp2AupsKei7z0cNNfDvGUmWUy20nuUhkREQyrpY4bEeIBuc")
                }

                val paragraphs = extractParagraphs(html)
                val ogDesc = extractMetaContent(html, "og:description")
                    ?: extractMetaContent(html, "description")

                val bodyText = when {
                    paragraphs.isNotEmpty() -> paragraphs.joinToString("\n\n")
                    !ogDesc.isNullOrBlank() -> cleanText(ogDesc)
                    else -> null
                }

                ExtractedArticleDetails(
                    imageUrl = validImage,
                    bodyText = bodyText
                )
            }
        } catch (_: Exception) {
            ExtractedArticleDetails(null, null)
        }
    }

    private fun extractMetaContent(html: String, propertyOrName: String): String? {
        val escaped = Regex.escape(propertyOrName)
        val pattern1 = Regex(
            """<meta[^>]+(?:property|name)=["']$escaped["'][^>]+content=["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        val pattern2 = Regex(
            """<meta[^>]+content=["']([^"']+)["'][^>]+(?:property|name)=["']$escaped["']""",
            RegexOption.IGNORE_CASE
        )
        return (pattern1.find(html) ?: pattern2.find(html))?.groupValues?.getOrNull(1)?.trim()
    }

    private fun extractParagraphs(html: String): List<String> {
        val blockedPhrases = listOf(
            "cookie", "privacy policy", "kebijakan privasi", "copyright", "hak cipta",
            "baca juga", "artikel lainnya", "iklan", "advertisement", "subscribe", "berlangganan",
            "ikuti kami", "follow us", "google news"
        )
        val matches = Regex("""<p[^>]*>(.*?)</p>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .findAll(html)

        val cleaned = mutableListOf<String>()
        for (match in matches) {
            val raw = match.groupValues.getOrNull(1) ?: continue
            val text = cleanText(raw)
            if (text.length < 60) continue
            val lower = text.lowercase()
            if (blockedPhrases.any { lower.contains(it) }) continue
            cleaned.add(text)
            if (cleaned.size >= 10) break
        }
        return cleaned
    }

    private fun cleanText(html: String): String {
        return HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY)
            .toString()
            .replace('\u00A0', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
