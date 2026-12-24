package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CatalogBrand
import com.example.model.CatalogSection
import com.example.model.SearchMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray

private val Context.catalogDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sallab_catalog_preferences"
)

class CatalogRepository(private val context: Context) {

    private object Keys {
        val FAVORITE_BRAND_KEYS = stringSetPreferencesKey("favorite_brand_keys")
        val RECENT_QUERIES_JSON = stringPreferencesKey("recent_queries_json")
        val SEARCH_MODE = stringPreferencesKey("search_mode")
    }

    val favoriteBrandKeys: Flow<Set<String>> = context.catalogDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_BRAND_KEYS] ?: emptySet()
    }

    val recentQueries: Flow<List<String>> = context.catalogDataStore.data.map { prefs ->
        decodeStringList(prefs[Keys.RECENT_QUERIES_JSON])
    }

    val preferredSearchMode: Flow<SearchMode> = context.catalogDataStore.data.map { prefs ->
        SearchMode.fromId(prefs[Keys.SEARCH_MODE])
    }

    suspend fun loadSections(): List<CatalogSection> = withContext(Dispatchers.IO) {
        val rawJson = context.assets.open(CATALOG_ASSET_FILE).bufferedReader().use { it.readText() }
        parseCatalogJson(rawJson)
    }

    suspend fun toggleFavorite(brandKey: String) {
        context.catalogDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITE_BRAND_KEYS] ?: emptySet()).toMutableSet()
            if (!current.add(brandKey)) {
                current.remove(brandKey)
            }
            prefs[Keys.FAVORITE_BRAND_KEYS] = current
        }
    }

    suspend fun setSearchMode(mode: SearchMode) {
        context.catalogDataStore.edit { prefs ->
            prefs[Keys.SEARCH_MODE] = mode.id
        }
    }

    suspend fun recordSearchQuery(rawQuery: String) {
        val clean = rawQuery.trim()
        if (clean.isEmpty()) return
        context.catalogDataStore.edit { prefs ->
            val existing = decodeStringList(prefs[Keys.RECENT_QUERIES_JSON])
                .filterNot { it.equals(clean, ignoreCase = true) }
            val updated = (listOf(clean) + existing).take(MAX_RECENT_QUERIES)
            prefs[Keys.RECENT_QUERIES_JSON] = encodeStringList(updated)
        }
    }

    suspend fun removeRecentQuery(query: String) {
        context.catalogDataStore.edit { prefs ->
            val updated = decodeStringList(prefs[Keys.RECENT_QUERIES_JSON])
                .filterNot { it == query }
            prefs[Keys.RECENT_QUERIES_JSON] = encodeStringList(updated)
        }
    }

    suspend fun clearRecentQueries() {
        context.catalogDataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_QUERIES_JSON)
        }
    }

    private fun encodeStringList(items: List<String>): String {
        val array = JSONArray()
        items.forEach { array.put(it) }
        return array.toString()
    }

    private fun decodeStringList(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            List(array.length()) { index -> array.optString(index) }
                .filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    companion object {
        const val CATALOG_ASSET_FILE = "catalog_brands.json"
        const val MAX_RECENT_QUERIES = 10

        fun parseCatalogJson(rawJson: String): List<CatalogSection> {
            val sectionsArray = JSONArray(rawJson)
            return List(sectionsArray.length()) { secIndex ->
                val secObj = sectionsArray.getJSONObject(secIndex)
                val sectionId = secObj.getString("id")
                val sectionTitle = secObj.getString("title")
                val sectionSubtitle = secObj.optString("subtitle", "")
                val iconKey = secObj.optString("icon", "grid")
                val brandsArray = secObj.getJSONArray("brands")
                val brands = List(brandsArray.length()) { brandIndex ->
                    val bObj = brandsArray.getJSONObject(brandIndex)
                    val name = bObj.getString("name")
                    val enName = bObj.optString("en", "")
                    val domain = bObj.getString("domain")
                    CatalogBrand(
                        key = "${sectionId}_${domain}_${brandIndex}",
                        name = name,
                        enName = enName,
                        domain = domain,
                        categoryId = sectionId,
                        categoryTitle = sectionTitle,
                    )
                }
                CatalogSection(
                    id = sectionId,
                    title = sectionTitle,
                    subtitle = sectionSubtitle,
                    iconKey = iconKey,
                    brands = brands,
                )
            }
        }
    }
}
