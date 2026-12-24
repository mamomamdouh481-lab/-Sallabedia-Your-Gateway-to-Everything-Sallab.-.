package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bookmarks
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
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CatalogRepository
import com.example.model.AppTab
import com.example.model.CatalogBrand
import com.example.model.CatalogUrlBuilder
import com.example.ui.CatalogViewModel
import com.example.ui.CatalogViewModelFactory
import com.example.ui.screens.CatalogSearchScreen
import com.example.ui.screens.SavedHubScreen
import com.example.ui.theme.SallabCatalogTheme
import com.example.util.BrowserLauncher
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = CatalogRepository(applicationContext)
        setContent {
            SallabCatalogTheme {
                val viewModel: CatalogViewModel = viewModel(
                    factory = CatalogViewModelFactory(repository)
                )
                SallabCatalogApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SallabCatalogApp(viewModel: CatalogViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val openFailedMessage = stringResource(R.string.toast_open_failed)
    val linkCopiedMessage = stringResource(R.string.toast_link_copied)

    val handleSearchBrand: (CatalogBrand) -> Unit = { brand ->
        val url = viewModel.buildSearchUrlAndRecord(brand)
        val launched = BrowserLauncher.openUrl(context, url)
        if (!launched) {
            scope.launch { snackbarHostState.showSnackbar(openFailedMessage) }
        }
    }

    val handleOpenWebsite: (CatalogBrand) -> Unit = { brand ->
        val url = viewModel.buildWebsiteUrl(brand)
        val launched = BrowserLauncher.openUrl(context, url)
        if (!launched) {
            scope.launch { snackbarHostState.showSnackbar(openFailedMessage) }
        }
    }

    val handleCopySearchLink: (CatalogBrand) -> Unit = { brand ->
        val url = CatalogUrlBuilder.buildSearchUrl(
            brand = brand,
            rawQuery = uiState.searchQuery,
            mode = uiState.searchMode,
        )
        BrowserLauncher.copyToClipboard(context, brand.name, url)
        scope.launch { snackbarHostState.showSnackbar(linkCopiedMessage) }
    }

    BackHandler(enabled = uiState.activeTab != AppTab.CATALOG_SEARCH) {
        viewModel.onSelectTab(AppTab.CATALOG_SEARCH)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    CatalogBottomBar(
                        activeTab = uiState.activeTab,
                        favoriteCount = uiState.favoriteKeys.size,
                        onSelectTab = viewModel::onSelectTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail) {
                    CatalogNavigationRail(
                        activeTab = uiState.activeTab,
                        favoriteCount = uiState.favoriteKeys.size,
                        onSelectTab = viewModel::onSelectTab,
                        modifier = Modifier.fillMaxHeight(),
                    )
                }

                Crossfade(
                    targetState = uiState.activeTab,
                    label = "tab_transition",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) { tab ->
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = if (useNavigationRail) 1080.dp else 780.dp)

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            when (tab) {
                                AppTab.CATALOG_SEARCH -> {
                                    CatalogSearchScreen(
                                        uiState = uiState,
                                        onQueryChange = viewModel::onSearchQueryChange,
                                        onClearQuery = viewModel::onClearSearchQuery,
                                        onSelectMode = viewModel::onSelectSearchMode,
                                        onSelectCategory = viewModel::onSelectCategory,
                                        onSearchBrand = handleSearchBrand,
                                        onOpenBrandWebsite = handleOpenWebsite,
                                        onCopyBrandSearchLink = handleCopySearchLink,
                                        onToggleFavorite = { viewModel.onToggleFavorite(it.key) },
                                        onApplyRecentQuery = viewModel::onApplyRecentQuery,
                                        onRetry = viewModel::retryLoad,
                                        modifier = contentModifier,
                                    )
                                }

                                AppTab.SAVED_HUB -> {
                                    SavedHubScreen(
                                        uiState = uiState,
                                        onSearchBrand = handleSearchBrand,
                                        onOpenBrandWebsite = handleOpenWebsite,
                                        onCopyBrandSearchLink = handleCopySearchLink,
                                        onToggleFavorite = { viewModel.onToggleFavorite(it.key) },
                                        onApplyRecentQuery = viewModel::onApplyRecentQuery,
                                        onRemoveRecentQuery = viewModel::onRemoveRecentQuery,
                                        onClearRecentQueries = viewModel::onClearRecentQueries,
                                        onGoToCatalogs = { viewModel.onSelectTab(AppTab.CATALOG_SEARCH) },
                                        modifier = contentModifier,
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

@Composable
private fun CatalogBottomBar(
    activeTab: AppTab,
    favoriteCount: Int,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        windowInsets = WindowInsets.navigationBars,
    ) {
        AppTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    TabIcon(
                        tab = tab,
                        selected = selected,
                        favoriteCount = favoriteCount,
                    )
                },
                label = {
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun CatalogNavigationRail(
    activeTab: AppTab,
    favoriteCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        AppTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    TabIcon(
                        tab = tab,
                        selected = selected,
                        favoriteCount = favoriteCount,
                    )
                },
                label = {
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun TabIcon(
    tab: AppTab,
    selected: Boolean,
    favoriteCount: Int,
) {
    when (tab) {
        AppTab.CATALOG_SEARCH -> Icon(
            imageVector = if (selected) Icons.Filled.Search else Icons.Outlined.Search,
            contentDescription = stringResource(tab.labelRes),
        )

        AppTab.SAVED_HUB -> {
            BadgedBox(
                badge = {
                    if (favoriteCount > 0) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) {
                            Text(text = favoriteCount.toString())
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks,
                    contentDescription = stringResource(tab.labelRes),
                )
            }
        }
    }
}
