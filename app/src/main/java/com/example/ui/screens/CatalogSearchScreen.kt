package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CatalogBrand
import com.example.model.CatalogSection
import com.example.model.SearchMode
import com.example.ui.CatalogUiState
import com.example.ui.components.BrandCard
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.HeroHeaderBanner
import com.example.ui.components.StickySearchPanel
import com.example.ui.components.categoryIconFor

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CatalogSearchScreen(
    uiState: CatalogUiState,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onSelectMode: (SearchMode) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSearchBrand: (CatalogBrand) -> Unit,
    onOpenBrandWebsite: (CatalogBrand) -> Unit,
    onCopyBrandSearchLink: (CatalogBrand) -> Unit,
    onToggleFavorite: (CatalogBrand) -> Unit,
    onApplyRecentQuery: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }

        uiState.errorMessage != null -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Button(onClick = onRetry) {
                        Text(text = stringResource(R.string.action_search))
                    }
                }
            }
        }

        else -> {
            BoxWithConstraints(modifier = modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 840.dp -> 3
                    maxWidth >= 560.dp -> 2
                    else -> 1
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 28.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item(key = "hero_banner") {
                        HeroHeaderBanner(
                            brandCount = uiState.totalBrandCount,
                            categoryCount = uiState.sections.size,
                            favoriteCount = uiState.favoriteKeys.size,
                        )
                    }

                    stickyHeader(key = "sticky_search_panel") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(vertical = 6.dp),
                        ) {
                            StickySearchPanel(
                                query = uiState.searchQuery,
                                searchMode = uiState.searchMode,
                                onQueryChange = onQueryChange,
                                onClearQuery = onClearQuery,
                                onSelectMode = onSelectMode,
                            )
                        }
                    }

                    if (uiState.recentQueries.isNotEmpty() && uiState.searchQuery.isBlank()) {
                        item(key = "quick_recent_strip") {
                            RecentQuickChipsRow(
                                recentQueries = uiState.recentQueries.take(5),
                                onSelectQuery = onApplyRecentQuery,
                            )
                        }
                    }

                    item(key = "category_filter_row") {
                        CategoryFilterRow(
                            sections = uiState.sections,
                            selectedCategoryId = uiState.selectedCategoryId,
                            totalBrandCount = uiState.totalBrandCount,
                            onSelectCategory = onSelectCategory,
                        )
                    }

                    uiState.visibleSections.forEach { section ->
                        item(key = "section_header_${section.id}") {
                            SectionHeader(
                                section = section,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }

                        val chunkedBrands = section.brands.chunked(columns)
                        items(
                            items = chunkedBrands,
                            key = { row -> "row_${section.id}_${row.joinToString("_") { it.key }}" },
                        ) { rowBrands ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowBrands.forEach { brand ->
                                    BrandCard(
                                        brand = brand,
                                        isFavorite = uiState.favoriteKeys.contains(brand.key),
                                        onSearchClick = { onSearchBrand(brand) },
                                        onWebsiteClick = { onOpenBrandWebsite(brand) },
                                        onCopySearchLink = { onCopyBrandSearchLink(brand) },
                                        onToggleFavorite = { onToggleFavorite(brand) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(columns - rowBrands.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    section: CatalogSection,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.primary),
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = categoryIconFor(section.iconKey),
                    contentDescription = stringResource(R.string.cd_category_icon),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                )
                if (section.subtitle.isNotBlank()) {
                    Text(
                        text = section.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(999.dp),
        ) {
            Text(
                text = stringResource(R.string.brands_count_format, section.brands.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun RecentQuickChipsRow(
    recentQueries: List<String>,
    onSelectQuery: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            recentQueries.take(3).forEach { query ->
                Surface(
                    onClick = { onSelectQuery(query) },
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline,
                    ),
                ) {
                    Text(
                        text = query,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
