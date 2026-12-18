package com.example.data.remote

import android.util.Xml
import androidx.core.text.HtmlCompat
import com.example.data.local.ArticleEntity
import com.example.util.TimeFormatter
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader

class RssFeedParser {

    fun parse(xmlString: String, categoryId: String): List<ArticleEntity> {
        val items = mutableListOf<ArticleEntity>()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xmlString))

        var insideItem = false
        var rawTitle = ""
        var link = ""
        var rawDescription = ""
        var pubDate = ""
        var source = ""
        var imageUrl: String? = null

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tagName = parser.name.lowercase()
                    when {
                        tagName == "item" || tagName == "entry" -> {
                            insideItem = true
                            rawTitle = ""
                            link = ""
                            rawDescription = ""
                            pubDate = ""
                            source = ""
                            imageUrl = null
                        }
                        insideItem && tagName == "title" -> {
                            rawTitle = readText(parser)
                        }
                        insideItem && tagName == "link" -> {
                            val href = parser.getAttributeValue(null, "href")
                            val text = readText(parser)
                            link = if (href.isNullOrBlank()) text else href
                        }
                        insideItem && (tagName == "description" || tagName == "summary" || tagName == "content:encoded") -> {
                            val descText = readText(parser)
                            if (descText.length > rawDescription.length) {
                                rawDescription = descText
                            }
                        }
                        insideItem && (tagName == "pubdate" || tagName == "published" || tagName == "updated") -> {
                            pubDate = readText(parser)
                        }
                        insideItem && tagName == "source" -> {
                            source = readText(parser)
                        }
                        insideItem && (tagName == "enclosure" || tagName == "media:content" || tagName == "media:thumbnail") -> {
                            val urlAttr = parser.getAttributeValue(null, "url")
                            val typeAttr = parser.getAttributeValue(null, "type")
                            if (!urlAttr.isNullOrBlank() && (typeAttr == null || typeAttr.startsWith("image"))) {
                                if (imageUrl == null) imageUrl = urlAttr
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tagName = parser.name.lowercase()
                    if (insideItem && (tagName == "item" || tagName == "entry")) {
                        insideItem = false
                        val entity = buildEntity(
                            rawTitle = rawTitle,
                            link = link.trim(),
                            rawDescription = rawDescription,
                            pubDate = pubDate,
                            sourceTag = source,
                            explicitImage = imageUrl,
                            categoryId = categoryId
                        )
                        if (entity != null) {
                            items.add(entity)
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return items
    }

    private fun readText(parser: XmlPullParser): String {
        var result = ""
        if (parser.next() == XmlPullParser.TEXT) {
            result = parser.text ?: ""
            parser.nextTag()
        }
        return result
    }

    private fun buildEntity(
        rawTitle: String,
        link: String,
        rawDescription: String,
        pubDate: String,
        sourceTag: String,
        explicitImage: String?,
        categoryId: String
    ): ArticleEntity? {
        if (rawTitle.isBlank() || link.isBlank()) return null

        val cleanRawTitle = stripHtml(rawTitle).trim()
        val (cleanTitle, extractedSource) = splitTitleAndSource(cleanRawTitle, sourceTag)

        val imgFromDesc = extractImageFromHtml(rawDescription)
        val finalImage = explicitImage ?: imgFromDesc

        val cleanSummary = stripHtml(rawDescription)
            .replace(cleanTitle, "")
            .replace(extractedSource, "")
            .trim()
            .trimStart('-', '–', '•', ':', ' ')
            .ifBlank {
                "Berita terkini dari $extractedSource mengenai perkembangan terbaru di Lubuklinggau dan sekitarnya."
            }

        val timestamp = TimeFormatter.parseRssDateToMillis(pubDate)
        val stableId = TimeFormatter.stableId(link)

        return ArticleEntity(
            id = stableId,
            title = cleanTitle,
            summary = cleanSummary,
            fullContent = cleanSummary,
            url = link,
            imageUrl = finalImage,
            sourceName = extractedSource,
            categoryId = categoryId,
            publishedAtMillis = timestamp
        )
    }

    private fun splitTitleAndSource(title: String, sourceTag: String): Pair<String, String> {
        val cleanSourceTag = stripHtml(sourceTag).trim()
        val dashIdx = title.lastIndexOf(" - ")
        if (dashIdx > 12 && dashIdx < title.length - 3) {
            val candidateTitle = title.substring(0, dashIdx).trim()
            val candidateSource = title.substring(dashIdx + 3).trim()
            val resolvedSource = cleanSourceTag.ifBlank { candidateSource }
            return candidateTitle to resolvedSource
        }
        return title to cleanSourceTag.ifBlank { "Kabar Linggau" }
    }

    private fun stripHtml(html: String): String {
        if (html.isBlank()) return ""
        val decoded = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
        return decoded
            .replace('\u00A0', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun extractImageFromHtml(html: String): String? {
        if (html.isBlank()) return null
        val match = Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(html)
        val url = match?.groupValues?.getOrNull(1)
        return url?.takeIf { it.startsWith("http") && !it.contains("googleusercontent.com/s2/favicons") }
    }
}
