package com.github.abharath9.promptdeck.services

import com.github.abharath9.promptdeck.model.*
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.logger

@Service
class PromptTemplateService {

    private val logger = logger<PromptTemplateService>()
    private val useCases = mutableListOf<UseCase>()
    private val promptApiService = PromptApiService.getInstance()

    init {
        // Load dynamic prompts from Langfuse on initialization
        refreshUseCasesFromLangfuse()
    }

    fun getAllUseCases(): List<UseCase> = useCases.toList()

    /**
     * Refresh use cases dynamically from Langfuse
     */
    fun refreshUseCasesFromLangfuse() {
        logger.info("Refreshing use cases from Langfuse")

        try {
            val promptVariables = promptApiService.getAllPromptVariables()
            logger.info("Found ${promptVariables.size} prompts in Langfuse")

            useCases.clear()

            // Convert PromptVariablesDto to UseCase objects
            promptVariables.forEach { promptDto ->
                val useCase = createUseCaseFromPrompt(promptDto)
                useCases.add(useCase)
                logger.debug("Created use case for prompt: ${promptDto.name}")
            }

            logger.info("Successfully loaded ${useCases.size} dynamic use cases")
        } catch (e: Exception) {
            logger.error("Failed to refresh use cases from Langfuse: ${e.message}", e)
            // Keep existing use cases if refresh fails
        }
    }

    /**
     * Convert a PromptVariablesDto to a UseCase
     */
    private fun createUseCaseFromPrompt(promptDto: PromptVariablesDto): UseCase {
        // Create dynamic variables from the prompt placeholders
        val variables = promptDto.variables.map { varName ->
            PromptVariable(
                name = varName.lowercase().replace("_", " "),
                description = "Enter value for ${varName.replace("_", " ").lowercase()}",
                type = inferVariableType(varName),
                apiParameterName = varName,
                required = true
            )
        }

        return UseCase(
            id = promptDto.name,
            name = formatPromptName(promptDto.name),
            description = "AI ${formatPromptName(promptDto.name).lowercase()} workflow prompt",
            iconPath = selectIconForPrompt(promptDto.name),
            category = inferCategory(promptDto.name),
            apiPromptType = promptDto.name,
            isApiEnabled = true,
            variables = variables,
            tags = promptDto.tags // Include tags from Langfuse for dynamic icon assignment
        )
    }

    /**
     * Format prompt name for display (convert kebab-case to Title Case)
     */
    private fun formatPromptName(name: String): String {
        return name.split("-", "_")
            .joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
    }

    /**
     * Infer variable type based on variable name patterns
     */
    private fun inferVariableType(varName: String): VariableType {
        val lowerName = varName.lowercase()
        return when {
            lowerName.contains("schema") -> VariableType.SCHEMA_NAME
            lowerName.contains("table") -> VariableType.TABLE_NAME
            lowerName.contains("file") || lowerName.contains("path") -> VariableType.FILE_PATH
            lowerName.contains("count") || lowerName.contains("number") -> VariableType.NUMBER
            lowerName.contains("enable") || lowerName.contains("flag") -> VariableType.BOOLEAN
            else -> VariableType.TEXT
        }
    }

    /**
     * Select appropriate icon based on prompt name patterns
     */
    private fun selectIconForPrompt(promptName: String): String {
        val lowerName = promptName.lowercase()
        return when {
            lowerName.contains("migration") -> "/icons/migration.svg"
            lowerName.contains("validation") || lowerName.contains("validate") -> "/icons/data-validation.svg"
            lowerName.contains("etl") || lowerName.contains("pipeline") -> "/icons/etl.svg"
            else -> "/icons/promptdeck-logo.svg" // Default icon
        }
    }

    /**
     * Infer category based on prompt name patterns
     */
    private fun inferCategory(promptName: String): UseCaseCategory {
        val lowerName = promptName.lowercase()
        return when {
            lowerName.contains("migration") -> UseCaseCategory.MIGRATION
            lowerName.contains("validation") || lowerName.contains("validate") -> UseCaseCategory.DATA_VALIDATION
            lowerName.contains("etl") || lowerName.contains("pipeline") -> UseCaseCategory.ETL_IMPLEMENTATION
            lowerName.contains("test") -> UseCaseCategory.TESTING
            lowerName.contains("doc") || lowerName.contains("documentation") -> UseCaseCategory.DOCUMENTATION
            lowerName.contains("monitor") -> UseCaseCategory.MONITORING
            lowerName.contains("analy") -> UseCaseCategory.DATA_ANALYSIS
            else -> UseCaseCategory.DATA_ANALYSIS // Default category
        }
    }

    /**
     * Generate prompt using dynamic API call
     */
    fun generatePrompt(useCase: UseCase, variables: Map<String, String>): Result<String> {
        return if (useCase.isApiEnabled && useCase.apiPromptType != null) {
            // Convert UI variables to API parameters using the apiParameterName mapping
            val apiParameters = convertToApiParameters(useCase, variables)
            promptApiService.fetchCompiledPrompt(useCase.apiPromptType, apiParameters)
        } else {
            // This shouldn't happen with dynamic prompts, but keep as fallback
            Result.failure(Exception("Dynamic prompt ${useCase.name} is not properly configured"))
        }
    }

    /**
     * Convert UI variable values to API parameter names
     */
    private fun convertToApiParameters(useCase: UseCase, variables: Map<String, String>): Map<String, String> {
        val apiParameters = mutableMapOf<String, String>()

        useCase.variables.forEach { variable ->
            val value = variables[variable.name]
            val apiParamName = variable.apiParameterName ?: variable.name.uppercase()

            if (value != null) {
                apiParameters[apiParamName] = value
            }
        }

        return apiParameters
    }

    /**
     * Simple template substitution for fallback scenarios
     */
    fun substituteVariables(template: String, variables: Map<String, String>): String {
        var result = template
        variables.forEach { (key, value) ->
            result = result.replace("{{$key}}", value)
        }
        return result
    }

    companion object {
        fun getInstance(): PromptTemplateService =
            ApplicationManager.getApplication().getService(PromptTemplateService::class.java)
    }
}
