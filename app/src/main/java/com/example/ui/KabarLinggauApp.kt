package com.example.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.R
import com.example.data.local.ThemePreference
import com.example.ui.navigation.RouteBeranda
import com.example.ui.navigation.RouteDetail
import com.example.ui.navigation.RouteJelajah
import com.example.ui.navigation.RouteTersimpan
import com.example.ui.navigation.RouteWebReader
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.WebReaderScreen
import com.example.ui.theme.KabarLinggauTheme
import com.example.ui.viewmodel.NewsViewModel

private data class TopLevelTab(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelTabs = listOf(
    TopLevelTab(
        route = RouteBeranda,
        labelRes = R.string.nav_beranda,
        selectedIcon = Icons.Filled.Newspaper,
        unselectedIcon = Icons.Outlined.Newspaper,
        testTag = "nav_tab_beranda"
    ),
    TopLevelTab(
        route = RouteJelajah,
        labelRes = R.string.nav_jelajah,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_tab_jelajah"
    ),
    TopLevelTab(
        route = RouteTersimpan,
        labelRes = R.string.nav_tersimpan,
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_tab_tersimpan"
    )
)

@Composable
fun KabarLinggauApp(
    viewModel: NewsViewModel,
    modifier: Modifier = Modifier
) {
    val themePreference by viewModel.themePreference.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> systemDark
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    KabarLinggauTheme(darkTheme = isDarkTheme) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = backStackEntry?.destination

        val feedUiState by viewModel.feedUiState.collectAsStateWithLifecycle()
        val searchUiState by viewModel.searchUiState.collectAsStateWithLifecycle()
        val bookmarks by viewModel.bookmarkedArticles.collectAsStateWithLifecycle()
        val readerLargeText by viewModel.readerLargeText.collectAsStateWithLifecycle()

        val isTopLevel = currentDestination?.let { dest ->
            dest.hasRoute<RouteBeranda>() ||
                dest.hasRoute<RouteJelajah>() ||
                dest.hasRoute<RouteTersimpan>()
        } ?: true

        val navigateToTab: (Any) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (isTopLevel && !useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 2.dp
                        ) {
                            TopLevelTabs.forEach { tab ->
                                val selected = when (tab.route) {
                                    is RouteBeranda -> currentDestination?.hasRoute<RouteBeranda>() == true
                                    is RouteJelajah -> currentDestination?.hasRoute<RouteJelajah>() == true
                                    is RouteTersimpan -> currentDestination?.hasRoute<RouteTersimpan>() == true
                                    else -> false
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        val iconVector = if (selected) tab.selectedIcon else tab.unselectedIcon
                                        if (tab.route is RouteTersimpan && bookmarks.isNotEmpty()) {
                                            BadgedBox(
                                                badge = {
                                                    Badge {
                                                        Text(bookmarks.size.toString())
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = iconVector,
                                                    contentDescription = stringResource(tab.labelRes)
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = iconVector,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isTopLevel && useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
                            )
                        ) {
                            TopLevelTabs.forEach { tab ->
                                val selected = when (tab.route) {
                                    is RouteBeranda -> currentDestination?.hasRoute<RouteBeranda>() == true
                                    is RouteJelajah -> currentDestination?.hasRoute<RouteJelajah>() == true
                                    is RouteTersimpan -> currentDestination?.hasRoute<RouteTersimpan>() == true
                                    else -> false
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(text = stringResource(tab.labelRes))
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = RouteBeranda,
                            enterTransition = { fadeIn(tween(200)) },
                            exitTransition = { fadeOut(tween(150)) },
                            popEnterTransition = { EnterTransition.None },
                            popExitTransition = { ExitTransition.None }
                        ) {
                            composable<RouteBeranda> {
                                HomeScreen(
                                    uiState = feedUiState,
                                    isDarkTheme = isDarkTheme,
                                    onSelectCategory = viewModel::selectCategory,
                                    onRefresh = { viewModel.refreshCurrentCategory(userInitiated = true) },
                                    onToggleTheme = { viewModel.cycleTheme(isDarkTheme) },
                                    onOpenArticle = { article ->
                                        viewModel.onOpenArticle(article.id)
                                        navController.navigate(RouteDetail(article.id))
                                    },
                                    onToggleBookmark = viewModel::toggleBookmark
                                )
                            }

                            composable<RouteJelajah> {
                                ExploreScreen(
                                    uiState = searchUiState,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onSearchSubmit = viewModel::submitSearch,
                                    onOpenArticle = { article ->
                                        viewModel.onOpenArticle(article.id)
                                        navController.navigate(RouteDetail(article.id))
                                    },
                                    onToggleBookmark = viewModel::toggleBookmark
                                )
                            }

                            composable<RouteTersimpan> {
                                BookmarksScreen(
                                    bookmarks = bookmarks,
                                    onOpenArticle = { article ->
                                        viewModel.onOpenArticle(article.id)
                                        navController.navigate(RouteDetail(article.id))
                                    },
                                    onToggleBookmark = viewModel::toggleBookmark
                                )
                            }

                            composable<RouteDetail> { entry ->
                                val route = entry.toRoute<RouteDetail>()
                                val article by viewModel.observeArticle(route.articleId)
                                    .collectAsStateWithLifecycle(initialValue = null)

                                ArticleDetailScreen(
                                    article = article,
                                    largeText = readerLargeText,
                                    onBack = { navController.popBackStack() },
                                    onToggleBookmark = { viewModel.toggleBookmark(route.articleId) },
                                    onToggleTextSize = viewModel::toggleReaderTextSize,
                                    onOpenInAppWeb = { url, sourceTitle ->
                                        navController.navigate(RouteWebReader(url = url, sourceTitle = sourceTitle))
                                    }
                                )
                            }

                            composable<RouteWebReader> { entry ->
                                val route = entry.toRoute<RouteWebReader>()
                                WebReaderScreen(
                                    url = route.url,
                                    sourceTitle = route.sourceTitle,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
