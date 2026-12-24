package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogRepository
import com.example.model.CatalogBrand
import com.example.model.CatalogUrlBuilder
import com.example.model.SearchMode
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CatalogLogicTest {

    private val grohe = CatalogBrand(
        key = "mixers_grohe.com_0",
        name = "جروهي",
        enName = "Grohe",
        domain = "grohe.com",
        categoryId = "mixers",
        categoryTitle = "الخلاطات",
    )

    @Test
    fun siteMode_emptyQuery_usesCatalogFallback() {
        val url = CatalogUrlBuilder.buildSearchUrl(grohe, "   ", SearchMode.SITE)
        val decoded = URLDecoder.decode(url, StandardCharsets.UTF_8.name())
        assertEquals("https://www.google.com/search?q=site:grohe.com catalog", decoded)
    }

    @Test
    fun pdfMode_withCode_buildsFiletypePdfQuery() {
        val url = CatalogUrlBuilder.buildSearchUrl(grohe, "23456000", SearchMode.PDF)
        val decoded = URLDecoder.decode(url, StandardCharsets.UTF_8.name())
        assertEquals("https://www.google.com/search?q=site:grohe.com filetype:pdf 23456000", decoded)
    }

    @Test
    fun imagesMode_emptyQuery_usesArabicBrandName() {
        val url = CatalogUrlBuilder.buildSearchUrl(grohe, "", SearchMode.IMAGES)
        val decoded = URLDecoder.decode(url, StandardCharsets.UTF_8.name())
        assertEquals("https://www.google.com/search?tbm=isch&q=site:grohe.com جروهي", decoded)
    }

    @Test
    fun websiteUrl_usesHttpsDomain() {
        assertEquals("https://grohe.com", CatalogUrlBuilder.buildWebsiteUrl(grohe))
    }

    @Test
    fun catalogBrandsJson_containsAllFourSectionsAnd25Brands() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val rawJson = context.assets.open(CatalogRepository.CATALOG_ASSET_FILE)
            .bufferedReader()
            .use { it.readText() }
        val sections = CatalogRepository.parseCatalogJson(rawJson)
        assertEquals(4, sections.size)
        assertEquals(listOf(7, 5, 10, 3), sections.map { it.brands.size })
        assertEquals(25, sections.sumOf { it.brands.size })
    }
}
