package com.example

import com.example.data.model.NewsCategory
import com.example.data.remote.RssFeedParser
import com.example.util.TimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RssFeedParserTest {

    private val parser = RssFeedParser()

    @Test
    fun `parses Google News RSS item and extracts source and title cleanly`() {
        val sampleRss = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0">
              <channel>
                <title>Lubuklinggau - Google Berita</title>
                <item>
                  <title>Bukit Sulap Lubuklinggau Ramai Dikunjungi Wisatawan Akhir Pekan - Tribun Sumsel</title>
                  <link>https://sumsel.tribunnews.com/2026/12/18/bukit-sulap</link>
                  <pubDate>Fri, 18 Dec 2026 08:30:00 GMT</pubDate>
                  <description>&lt;a href="https://example.com"&gt;Bukit Sulap Lubuklinggau&lt;/a&gt; dipadati pengunjung pagi ini.</description>
                  <source url="https://sumsel.tribunnews.com">Tribun Sumsel</source>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val result = parser.parse(sampleRss, NewsCategory.WISATA.id)
        assertEquals(1, result.size)
        val article = result.first()
        assertEquals("Bukit Sulap Lubuklinggau Ramai Dikunjungi Wisatawan Akhir Pekan", article.title)
        assertEquals("Tribun Sumsel", article.sourceName)
        assertEquals(NewsCategory.WISATA.id, article.categoryId)
        assertTrue(article.summary.contains("dipadati pengunjung"))
    }

    @Test
    fun `formats Indonesian relative time correctly`() {
        val now = 1_700_000_000_000L
        assertEquals("Baru saja", TimeFormatter.formatRelativeTime(now - 30_000L, now))
        assertEquals("15 menit lalu", TimeFormatter.formatRelativeTime(now - 15 * 60_000L, now))
        assertEquals("3 jam lalu", TimeFormatter.formatRelativeTime(now - 3 * 3_600_000L, now))
        assertEquals("Kemarin", TimeFormatter.formatRelativeTime(now - 26 * 3_600_000L, now))
    }
}
