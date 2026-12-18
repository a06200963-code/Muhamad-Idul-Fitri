package com.example.data.model

enum class NewsCategory(
    val id: String,
    val label: String,
    val rssQuery: String,
    val badgeColorKey: Int
) {
    TERKINI(
        id = "terkini",
        label = "Terkini",
        rssQuery = "Lubuklinggau",
        badgeColorKey = 0
    ),
    PEMERINTAHAN(
        id = "pemerintahan",
        label = "Pemerintahan",
        rssQuery = "Lubuklinggau pemerintah OR walikota OR DPRD OR pemkot",
        badgeColorKey = 1
    ),
    EKONOMI(
        id = "ekonomi",
        label = "Ekonomi",
        rssQuery = "Lubuklinggau ekonomi OR UMKM OR pasar OR harga",
        badgeColorKey = 2
    ),
    PERISTIWA(
        id = "peristiwa",
        label = "Peristiwa",
        rssQuery = "Lubuklinggau peristiwa OR polisi OR jalan OR warga",
        badgeColorKey = 3
    ),
    WISATA(
        id = "wisata",
        label = "Wisata & Kuliner",
        rssQuery = "Lubuklinggau wisata OR \"Bukit Sulap\" OR kuliner OR \"Air Terjun Temam\"",
        badgeColorKey = 4
    ),
    MLM_RAYA(
        id = "mlm_raya",
        label = "MLM Raya",
        rssQuery = "\"Musi Rawas\" OR Muratara OR \"Silampari\" Lubuklinggau",
        badgeColorKey = 5
    );

    companion object {
        fun fromId(id: String): NewsCategory =
            entries.firstOrNull { it.id == id } ?: TERKINI
    }
}
