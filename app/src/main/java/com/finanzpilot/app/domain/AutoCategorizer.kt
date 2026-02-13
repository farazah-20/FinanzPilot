package com.finanzpilot.app.domain

import com.finanzpilot.app.data.local.entity.Category
import com.finanzpilot.app.data.repository.CategoryRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Automatically categorizes transactions based on merchant name / description keywords.
 * Uses a priority-ordered keyword map. First match wins.
 * Falls back to "Sonstiges" if no match is found.
 */
@Singleton
class AutoCategorizer @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    // Keyword → Category name mapping (lowercase)
    // Ordered by specificity – most specific first
    private val keywordMap = mapOf(
        // Gehalt / Einkommen
        "gehalt" to "Gehalt",
        "lohn" to "Gehalt",
        "salary" to "Gehalt",
        "vergütung" to "Gehalt",

        // Miete / Wohnen
        "miete" to "Miete",
        "hausverwaltung" to "Miete",
        "wohnung" to "Miete",
        "nebenkosten" to "Miete",
        "stadtwerke" to "Miete",
        "strom" to "Miete",
        "gas" to "Miete",
        "wasser" to "Miete",

        // Lebensmittel
        "rewe" to "Lebensmittel",
        "edeka" to "Lebensmittel",
        "aldi" to "Lebensmittel",
        "lidl" to "Lebensmittel",
        "netto" to "Lebensmittel",
        "penny" to "Lebensmittel",
        "kaufland" to "Lebensmittel",
        "real" to "Lebensmittel",
        "norma" to "Lebensmittel",
        "rossmann" to "Lebensmittel",
        "dm drogerie" to "Lebensmittel",
        "bäckerei" to "Lebensmittel",
        "metzgerei" to "Lebensmittel",
        "supermarkt" to "Lebensmittel",

        // Transport
        "db " to "Transport",
        "deutsche bahn" to "Transport",
        "bahn" to "Transport",
        "tankstelle" to "Transport",
        "aral" to "Transport",
        "shell" to "Transport",
        "total" to "Transport",
        "jet " to "Transport",
        "uber" to "Transport",
        "bolt" to "Transport",
        "flixbus" to "Transport",
        "mvv" to "Transport",
        "bvg" to "Transport",
        "hvv" to "Transport",
        "kvb" to "Transport",
        "taxi" to "Transport",
        "tanken" to "Transport",

        // Unterhaltung
        "netflix" to "Unterhaltung",
        "spotify" to "Unterhaltung",
        "disney" to "Unterhaltung",
        "prime video" to "Unterhaltung",
        "amazon prime" to "Unterhaltung",
        "youtube" to "Unterhaltung",
        "kino" to "Unterhaltung",
        "cinestar" to "Unterhaltung",
        "theater" to "Unterhaltung",
        "konzert" to "Unterhaltung",
        "playstation" to "Unterhaltung",
        "xbox" to "Unterhaltung",
        "steam" to "Unterhaltung",
        "nintendo" to "Unterhaltung",
        "apple music" to "Unterhaltung",

        // Shopping
        "amazon" to "Shopping",
        "zalando" to "Shopping",
        "otto" to "Shopping",
        "h&m" to "Shopping",
        "zara" to "Shopping",
        "ikea" to "Shopping",
        "mediamarkt" to "Shopping",
        "saturn" to "Shopping",
        "ebay" to "Shopping",
        "about you" to "Shopping",

        // Restaurant
        "restaurant" to "Restaurant",
        "lieferando" to "Restaurant",
        "lieferheld" to "Restaurant",
        "uber eats" to "Restaurant",
        "mcdonalds" to "Restaurant",
        "mcdonald" to "Restaurant",
        "burger king" to "Restaurant",
        "starbucks" to "Restaurant",
        "cafe" to "Restaurant",
        "café" to "Restaurant",
        "pizza" to "Restaurant",
        "döner" to "Restaurant",
        "sushi" to "Restaurant",
        "imbiss" to "Restaurant",

        // Gesundheit
        "apotheke" to "Gesundheit",
        "arzt" to "Gesundheit",
        "zahnarzt" to "Gesundheit",
        "krankenhaus" to "Gesundheit",
        "fitness" to "Gesundheit",
        "fitx" to "Gesundheit",
        "mcfit" to "Gesundheit",
        "gym" to "Gesundheit",
        "sport" to "Gesundheit",

        // Versicherung
        "versicherung" to "Versicherung",
        "allianz" to "Versicherung",
        "huk" to "Versicherung",
        "ergo" to "Versicherung",
        "axa" to "Versicherung",
        "debeka" to "Versicherung",

        // Telekommunikation
        "telekom" to "Telefon",
        "vodafone" to "Telefon",
        "o2" to "Telefon",
        "1&1" to "Telefon",
        "mobilfunk" to "Telefon",
        "internet" to "Telefon",

        // Bildung
        "universität" to "Bildung",
        "uni " to "Bildung",
        "studium" to "Bildung",
        "bücher" to "Bildung",
        "kurs" to "Bildung",
        "udemy" to "Bildung",
        "coursera" to "Bildung"
    )

    // User-learned mappings (persisted in memory, could be extended to DataStore)
    private val userMappings = mutableMapOf<String, String>()

    /**
     * Automatically determine the category ID for a transaction description.
     * Returns null if no match is found.
     */
    suspend fun categorize(description: String, merchantName: String? = null): Long? {
        val searchText = "${merchantName.orEmpty()} $description".lowercase()

        // 1. Check user-learned mappings first
        for ((keyword, categoryName) in userMappings) {
            if (searchText.contains(keyword)) {
                return findCategoryByName(categoryName)
            }
        }

        // 2. Check built-in keyword map
        for ((keyword, categoryName) in keywordMap) {
            if (searchText.contains(keyword)) {
                return findCategoryByName(categoryName)
            }
        }

        return null // No match → user will select manually
    }

    /**
     * Learn a new mapping from the user's manual categorization.
     */
    fun learn(merchantName: String, categoryName: String) {
        val key = merchantName.lowercase().trim()
        if (key.length >= 3) { // Only learn meaningful keywords
            userMappings[key] = categoryName
        }
    }

    /**
     * Get the category for income transactions.
     */
    suspend fun getIncomeCategory(description: String): Long? {
        val searchText = description.lowercase()
        return when {
            searchText.contains("gehalt") || searchText.contains("lohn") ||
            searchText.contains("salary") -> findCategoryByName("Gehalt")
            else -> findCategoryByName("Sonstiges")
        }
    }

    private suspend fun findCategoryByName(name: String): Long? {
        val categories = categoryRepository.getAllCategories().first()
        return categories.find { it.name == name }?.id
    }
}
