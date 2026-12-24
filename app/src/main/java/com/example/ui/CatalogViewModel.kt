package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogRepository
import com.example.model.AppTab
import com.example.model.CatalogBrand
import com.example.model.CatalogSection
import com.example.model.CatalogUrlBuilder
import com.example.model.SearchMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val sections: List<CatalogSection> = emptyList(),
    val searchQuery: String = "",
    val searchMode: SearchMode = SearchMode.SITE,
    val selectedCategoryId: String? = null,
    val favoriteKeys: Set<String> = emptySet(),
    val recentQueries: List<String> = emptyList(),
    val activeTab: AppTab = AppTab.CATALOG_SEARCH,
) {
    val visibleSections: List<CatalogSection>
        get() = if (selectedCategoryId == null) {
            sections
        } else {
            sections.filter { it.id == selectedCategoryId }
        }

    val totalBrandCount: Int
        get() = sections.sumOf { it.brands.size }

    val favoriteBrands: List<CatalogBrand>
        get() = sections
            .flatMap { it.brands }
            .filter { favoriteKeys.contains(it.key) }
}

class CatalogViewModel(
    private val repository: CatalogRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    init {
        loadCatalogData()
        observePreferences()
    }

    private fun loadCatalogData() {
        viewModelScope.launch {
            runCatching { repository.loadSections() }
                .onSuccess { loaded ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            sections = loaded,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "تعذر تحميل قاعدة بيانات الشركات",
                        )
                    }
                }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            combine(
                repository.favoriteBrandKeys,
                repository.recentQueries,
                repository.preferredSearchMode,
            ) { favorites, recent, mode ->
                Triple(favorites, recent, mode)
            }.collect { (favorites, recent, mode) ->
                _uiState.update {
                    it.copy(
                        favoriteKeys = favorites,
                        recentQueries = recent,
                        searchMode = mode,
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun onClearSearchQuery() {
        _uiState.update { it.copy(searchQuery = "") }
    }

    fun onSelectSearchMode(mode: SearchMode) {
        _uiState.update { it.copy(searchMode = mode) }
        viewModelScope.launch { repository.setSearchMode(mode) }
    }

    fun onSelectCategory(categoryId: String?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun onSelectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun onApplyRecentQuery(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                activeTab = AppTab.CATALOG_SEARCH,
            )
        }
    }

    fun onToggleFavorite(brandKey: String) {
        viewModelScope.launch { repository.toggleFavorite(brandKey) }
    }

    fun onRemoveRecentQuery(query: String) {
        viewModelScope.launch { repository.removeRecentQuery(query) }
    }

    fun onClearRecentQueries() {
        viewModelScope.launch { repository.clearRecentQueries() }
    }

    fun buildSearchUrlAndRecord(brand: CatalogBrand): String {
        val current = _uiState.value
        if (current.searchQuery.isNotBlank()) {
            viewModelScope.launch {
                repository.recordSearchQuery(current.searchQuery)
            }
        }
        return CatalogUrlBuilder.buildSearchUrl(
            brand = brand,
            rawQuery = current.searchQuery,
            mode = current.searchMode,
        )
    }

    fun buildWebsiteUrl(brand: CatalogBrand): String =
        CatalogUrlBuilder.buildWebsiteUrl(brand)

    fun retryLoad() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        loadCatalogData()
    }
}

class CatalogViewModelFactory(
    private val repository: CatalogRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CatalogViewModel::class.java)) {
            return CatalogViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
