package com.github.abharath9.promptdeck.model

data class UseCase(
    val id: String,
    val name: String,
    val description: String,
    val iconPath: String,
    val category: UseCaseCategory,
    val promptTemplate: String? = null, // Keep for backward compatibility
    val apiPromptType: String? = null, // New: API endpoint identifier
    val variables: List<PromptVariable> = emptyList(),
    val isApiEnabled: Boolean = false, // New: Flag to indicate API-based prompt
    val tags: List<String> = emptyList() // New: Tags from Langfuse for dynamic categorization
)

data class PromptVariable(
    val name: String,
    val description: String,
    val type: VariableType,
    val defaultValue: String? = null,
    val required: Boolean = true,
    val options: List<String>? = null,
    val apiParameterName: String? = null // New: Maps UI field to API parameter
)

enum class VariableType {
    TEXT, NUMBER, BOOLEAN, SELECT, FILE_PATH, TABLE_NAME, SCHEMA_NAME
}

enum class UseCaseCategory {
    DATA_VALIDATION,
    ETL_IMPLEMENTATION,
    DATA_ANALYSIS,
    DOCUMENTATION,
    TESTING,
    MONITORING,
    MIGRATION
}
