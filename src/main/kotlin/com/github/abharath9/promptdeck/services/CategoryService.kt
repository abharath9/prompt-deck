package com.github.abharath9.promptdeck.services

import com.github.abharath9.promptdeck.model.*
import com.intellij.icons.AllIcons
import com.intellij.openapi.util.IconLoader
import javax.swing.Icon

/**
 * Service for managing prompt categories and their associated icons
 */
class CategoryService {

    companion object {
        @Volatile
        private var INSTANCE: CategoryService? = null

        fun getInstance(): CategoryService {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: CategoryService().also { INSTANCE = it }
            }
        }
    }

    private val categoryIconMap = mapOf(
        "data-analysis" to CategoryInfo(
            displayName = "Data Analysis",
            icon = loadIconSafely("/icons/data-validation.svg", AllIcons.Actions.Profile)
        ),
        "development" to CategoryInfo(
            displayName = "Development",
            icon = loadIconSafely("/icons/etl-implementation.svg", AllIcons.Actions.Execute)
        ),
        "migration" to CategoryInfo(
            displayName = "Migration",
            icon = loadIconSafely("/icons/migration.svg", AllIcons.Actions.MoveUp)
        ),
        "storage" to CategoryInfo(
            displayName = "Storage",
            icon = AllIcons.Nodes.DataTables
        ),
        "data-validation" to CategoryInfo(
            displayName = "Data Validation",
            icon = loadIconSafely("/icons/data-validation.svg", AllIcons.Actions.CheckOut)
        ),
        "etl" to CategoryInfo(
            displayName = "ETL",
            icon = loadIconSafely("/icons/etl-implementation.svg", AllIcons.Actions.Execute)
        ),
        "testing" to CategoryInfo(
            displayName = "Testing",
            icon = AllIcons.RunConfigurations.TestState.Run
        ),
        "documentation" to CategoryInfo(
            displayName = "Documentation",
            icon = AllIcons.FileTypes.Text
        ),
        "automation" to CategoryInfo(
            displayName = "Automation",
            icon = AllIcons.Actions.Lightning
        ),
        "configuration" to CategoryInfo(
            displayName = "Configuration",
            icon = AllIcons.General.Settings
        )
    )

    private val defaultCategory = CategoryInfo(
        displayName = "General",
        icon = AllIcons.Actions.IntentionBulb
    )

    /**
     * Get icon for a given tag/category
     */
    fun getIconForTag(tag: String?): Icon {
        if (tag.isNullOrBlank()) {
            return defaultCategory.icon
        }

        val normalizedTag = tag.lowercase().trim()
        return categoryIconMap[normalizedTag]?.icon ?: defaultCategory.icon
    }

    private fun loadIconSafely(iconPath: String, fallbackIcon: Icon): Icon {
        return try {
            IconLoader.getIcon(iconPath, javaClass)
        } catch (_: Exception) {
            fallbackIcon
        }
    }

    /**
     * Data class for category information
     */
    data class CategoryInfo(
        val displayName: String,
        val icon: Icon
    )
}
