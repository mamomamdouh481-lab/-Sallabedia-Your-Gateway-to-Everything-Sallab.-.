package com.example.model

import androidx.annotation.StringRes
import com.example.R
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

enum class SearchMode(
    val id: String,
    @param:StringRes val labelRes: Int,
    @param:StringRes val hintRes: Int,
) {
    SITE(
        id = "site",
        labelRes = R.string.search_mode_site,
        hintRes = R.string.search_mode_hint_site,
    ),
    PDF(
        id = "pdf",
        labelRes = R.string.search_mode_pdf,
        hintRes = R.string.search_mode_hint_pdf,
    ),
    IMAGES(
        id = "img",
        labelRes = R.string.search_mode_images,
        hintRes = R.string.search_mode_hint_images,
    );

    companion object {
        fun fromId(id: String?): SearchMode =
            entries.firstOrNull { it.id == id } ?: SITE
    }
}

enum class AppTab(@param:StringRes val labelRes: Int) {
    CATALOG_SEARCH(R.string.nav_catalog_search),
    SAVED_HUB(R.string.nav_saved_hub),
}

data class CatalogBrand(
    val key: String,
    val name: String,
    val enName: String,
    val domain: String,
    val categoryId: String,
    val categoryTitle: String,
)

data class CatalogSection(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconKey: String,
    val brands: List<CatalogBrand>,
)

object CatalogUrlBuilder {
    fun buildQueryExpression(
        brand: CatalogBrand,
        rawQuery: String,
        mode: SearchMode,
    ): String {
        val cleanQuery = rawQuery.trim()
        return when (mode) {
            SearchMode.SITE -> "site:${brand.domain} ${cleanQuery.ifEmpty { "catalog" }}"
            SearchMode.PDF -> "site:${brand.domain} filetype:pdf ${cleanQuery.ifEmpty { "catalog" }}"
            SearchMode.IMAGES -> "site:${brand.domain} ${cleanQuery.ifEmpty { brand.name }}"
        }
    }

    fun buildSearchUrl(
        brand: CatalogBrand,
        rawQuery: String,
        mode: SearchMode,
    ): String {
        val expression = buildQueryExpression(brand, rawQuery, mode)
        val encoded = URLEncoder.encode(expression, StandardCharsets.UTF_8.name())
        return when (mode) {
            SearchMode.IMAGES -> "https://www.google.com/search?tbm=isch&q=$encoded"
            SearchMode.SITE, SearchMode.PDF -> "https://www.google.com/search?q=$encoded"
        }
    }

    fun buildWebsiteUrl(brand: CatalogBrand): String {
        val normalized = brand.domain
            .trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .trimEnd('/')
        return "https://$normalized"
    }
}
