package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.EditorialErrorState
import com.example.ui.components.FeedLoadingSkeleton
import com.example.ui.components.HeroHeadlineCard
import com.example.ui.components.LinggauMastheadHeader
import com.example.ui.components.NewsArticleCard
import com.example.ui.components.OfflineFallbackBanner
import com.example.ui.viewmodel.FeedUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: FeedUiState,
    isDarkTheme: Boolean,
    onSelectCategory: (NewsCategory) -> Unit,
    onRefresh: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 700.dp

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 920.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "masthead") {
                    LinggauMastheadHeader(
                        isDarkTheme = isDarkTheme,
                        isRefreshing = uiState.isRefreshing || uiState.isLoading,
                        onRefreshClick = onRefresh,
                        onToggleThemeClick = onToggleTheme
                    )
                }

                item(key = "categories") {
                    CategoryFilterRow(
                        selectedCategory = uiState.selectedCategory,
                        onSelectCategory = onSelectCategory
                    )
                }

                if (uiState.isOfflineFallback) {
                    item(key = "offline_banner") {
                        OfflineFallbackBanner()
                    }
                }

                when {
                    uiState.isLoading -> {
                        item(key = "skeleton") {
                            FeedLoadingSkeleton()
                        }
                    }

                    uiState.errorMessage != null && uiState.articles.isEmpty() -> {
                        item(key = "error") {
                            EditorialErrorState(
                                title = stringResource(R.string.error_load_title),
                                description = stringResource(R.string.error_load_desc),
                                onRetry = onRefresh
                            )
                        }
                    }

                    uiState.articles.isEmpty() -> {
                        item(key = "empty") {
                            EditorialErrorState(
                                title = stringResource(R.string.empty_results_title),
                                description = stringResource(R.string.empty_results_desc),
                                onRetry = onRefresh
                            )
                        }
                    }

                    else -> {
                        val hero = uiState.articles.first()
                        val remaining = uiState.articles.drop(1)

                        item(key = "hero_${hero.id}") {
                            HeroHeadlineCard(
                                article = hero,
                                onClick = { onOpenArticle(hero) },
                                onBookmarkClick = { onToggleBookmark(hero.id) }
                            )
                        }

                        if (remaining.isNotEmpty()) {
                            item(key = "section_header") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.section_latest_news),
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${uiState.articles.size} kabar",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }

                            if (isWide) {
                                val rows = remaining.chunked(2)
                                items(rows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        NewsArticleCard(
                                            article = pair[0],
                                            onClick = { onOpenArticle(pair[0]) },
                                            onBookmarkClick = { onToggleBookmark(pair[0].id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (pair.size > 1) {
                                            NewsArticleCard(
                                                article = pair[1],
                                                onClick = { onOpenArticle(pair[1]) },
                                                onBookmarkClick = { onToggleBookmark(pair[1].id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                items(remaining, key = { it.id }) { article ->
                                    NewsArticleCard(
                                        article = article,
                                        onClick = { onOpenArticle(article) },
                                        onBookmarkClick = { onToggleBookmark(article.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
