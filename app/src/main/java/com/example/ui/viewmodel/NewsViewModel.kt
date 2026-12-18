package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ThemePreference
import com.example.data.local.UserPreferences
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.repository.NewsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedUiState(
    val selectedCategory: NewsCategory = NewsCategory.TERKINI,
    val articles: List<NewsArticle> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isOfflineFallback: Boolean = false
)

data class SearchUiState(
    val query: String = "",
    val results: List<NewsArticle> = emptyList(),
    val isSearching: Boolean = false,
    val hasSearched: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class NewsViewModel(
    private val repository: NewsRepository,
    private val preferences: UserPreferences
) : ViewModel() {

    private val selectedCategory = MutableStateFlow(NewsCategory.TERKINI)
    private val isLoading = MutableStateFlow(true)
    private val isRefreshing = MutableStateFlow(false)
    private val feedError = MutableStateFlow<String?>(null)
    private val isOfflineFallback = MutableStateFlow(false)

    private val categoryArticlesFlow = selectedCategory.flatMapLatest { category ->
        repository.observeCategory(category)
    }

    val feedUiState: StateFlow<FeedUiState> = combine(
        selectedCategory,
        categoryArticlesFlow,
        isLoading,
        isRefreshing,
        combine(feedError, isOfflineFallback) { err, offline -> err to offline }
    ) { category, articles, loading, refreshing, errorPair ->
        FeedUiState(
            selectedCategory = category,
            articles = articles,
            isLoading = loading && articles.isEmpty(),
            isRefreshing = refreshing,
            errorMessage = if (articles.isEmpty()) errorPair.first else null,
            isOfflineFallback = articles.isNotEmpty() && errorPair.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FeedUiState()
    )

    val bookmarkedArticles: StateFlow<List<NewsArticle>> = repository.observeBookmarks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _searchUiState = MutableStateFlow(SearchUiState())
    val searchUiState: StateFlow<SearchUiState> = _searchUiState

    val themePreference: StateFlow<ThemePreference> = preferences.themePreference
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ThemePreference.SYSTEM
        )

    val readerLargeText: StateFlow<Boolean> = preferences.readerLargeText
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    private val refreshedCategories = mutableSetOf<NewsCategory>()

    init {
        refreshCategory(NewsCategory.TERKINI, userInitiated = false)
    }

    fun selectCategory(category: NewsCategory) {
        if (selectedCategory.value == category) return
        selectedCategory.value = category
        feedError.value = null
        isOfflineFallback.value = false
        if (category !in refreshedCategories) {
            refreshCategory(category, userInitiated = false)
        }
    }

    fun refreshCurrentCategory(userInitiated: Boolean = true) {
        refreshCategory(selectedCategory.value, userInitiated = userInitiated)
    }

    private fun refreshCategory(category: NewsCategory, userInitiated: Boolean) {
        viewModelScope.launch {
            if (userInitiated) {
                isRefreshing.value = true
            } else {
                isLoading.value = true
            }
            feedError.value = null

            val result = repository.refreshCategory(category)
            result.onSuccess {
                refreshedCategories.add(category)
                isOfflineFallback.value = false
                feedError.value = null
            }.onFailure { err ->
                isOfflineFallback.value = true
                feedError.value = err.localizedMessage ?: "Tidak dapat terhubung ke server berita"
            }

            isLoading.value = false
            isRefreshing.value = false
        }
    }

    fun updateSearchQuery(newQuery: String) {
        _searchUiState.update { it.copy(query = newQuery) }
        if (newQuery.isBlank()) {
            _searchUiState.update {
                it.copy(results = emptyList(), hasSearched = false, errorMessage = null)
            }
        }
    }

    fun submitSearch(queryOverride: String? = null) {
        val activeQuery = (queryOverride ?: _searchUiState.value.query).trim()
        if (activeQuery.isBlank()) return

        _searchUiState.update {
            it.copy(
                query = activeQuery,
                isSearching = true,
                hasSearched = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = repository.searchNews(activeQuery)
            result.onSuccess { articles ->
                _searchUiState.update {
                    it.copy(
                        results = articles,
                        isSearching = false,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _searchUiState.update {
                    it.copy(
                        results = emptyList(),
                        isSearching = false,
                        errorMessage = err.localizedMessage ?: "Gagal mencari berita"
                    )
                }
            }
        }
    }

    fun observeArticle(articleId: String): Flow<NewsArticle?> = repository.observeArticle(articleId)

    fun onOpenArticle(articleId: String) {
        viewModelScope.launch {
            repository.markAsRead(articleId)
            repository.enrichArticle(articleId)
        }
    }

    fun toggleBookmark(articleId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(articleId)
        }
    }

    fun cycleTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            val next = if (currentlyDark) ThemePreference.LIGHT else ThemePreference.DARK
            preferences.setThemePreference(next)
        }
    }

    fun toggleReaderTextSize() {
        viewModelScope.launch {
            preferences.setReaderLargeText(!readerLargeText.value)
        }
    }

    class Factory(
        private val repository: NewsRepository,
        private val preferences: UserPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NewsViewModel(repository, preferences) as T
        }
    }
}
