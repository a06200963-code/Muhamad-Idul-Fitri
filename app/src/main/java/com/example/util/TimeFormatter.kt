package com.example.util

import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object TimeFormatter {
    private val indonesiaLocale = Locale.forLanguageTag("id-ID")
    private val wibTimeZone = TimeZone.getTimeZone("Asia/Jakarta")

    private val inputFormats = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss zzz",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd HH:mm:ss"
    )

    fun parseRssDateToMillis(rawDate: String?): Long {
        if (rawDate.isNullOrBlank()) return System.currentTimeMillis()
        val trimmed = rawDate.trim()
        for (pattern in inputFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = true
                }
                val parsed = sdf.parse(trimmed)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // Try next format
            }
        }
        return System.currentTimeMillis()
    }

    fun formatRelativeTime(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
        val minutes = diff / 60_000L
        val hours = diff / 3_600_000L
        val days = diff / 86_400_000L

        return when {
            minutes < 2L -> "Baru saja"
            minutes < 60L -> "$minutes menit lalu"
            hours < 24L -> "$hours jam lalu"
            days == 1L -> "Kemarin"
            days < 7L -> "$days hari lalu"
            else -> {
                val sdf = SimpleDateFormat("d MMM yyyy", indonesiaLocale).apply {
                    timeZone = wibTimeZone
                }
                sdf.format(Date(timestampMillis))
            }
        }
    }

    fun formatFullDate(timestampMillis: Long): String {
        val sdf = SimpleDateFormat("EEEE, d MMM yyyy • HH:mm 'WIB'", indonesiaLocale).apply {
            timeZone = wibTimeZone
        }
        return sdf.format(Date(timestampMillis)).replaceFirstChar { it.uppercase(indonesiaLocale) }
    }

    fun formatMastheadDate(timestampMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", indonesiaLocale).apply {
            timeZone = wibTimeZone
        }
        return sdf.format(Date(timestampMillis)).replaceFirstChar { it.uppercase(indonesiaLocale) }
    }

    fun stableId(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(16).joinToString("") { "%02x".format(it) }
    }
}
