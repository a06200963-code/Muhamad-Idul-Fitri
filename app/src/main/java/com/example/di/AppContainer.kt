package com.example.di

import android.content.Context
import com.example.data.local.NewsDatabase
import com.example.data.local.UserPreferences
import com.example.data.remote.ArticleContentExtractor
import com.example.data.remote.NewsRemoteDataSource
import com.example.data.remote.RssFeedParser
import com.example.data.repository.NewsRepository
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val database: NewsDatabase by lazy {
        NewsDatabase.getInstance(context)
    }

    private val rssFeedParser: RssFeedParser by lazy {
        RssFeedParser()
    }

    private val articleContentExtractor: ArticleContentExtractor by lazy {
        ArticleContentExtractor(okHttpClient)
    }

    private val remoteDataSource: NewsRemoteDataSource by lazy {
        NewsRemoteDataSource(
            client = okHttpClient,
            parser = rssFeedParser,
            contentExtractor = articleContentExtractor
        )
    }

    val newsRepository: NewsRepository by lazy {
        NewsRepository(
            dao = database.articleDao(),
            remote = remoteDataSource
        )
    }

    val userPreferences: UserPreferences by lazy {
        UserPreferences(context)
    }
}
