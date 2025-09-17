package com.github.abharath9.promptdeck.services

import com.github.abharath9.promptdeck.model.PromptVariablesDto
import com.github.abharath9.promptdeck.config.LangfuseClientConfig
import com.github.abharath9.promptdeck.settings.LangfuseSettings
import com.github.abharath9.promptdeck.ui.LangfuseConfigurationDialog
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.ui.Messages
import com.langfuse.client.LangfuseClient
import org.apache.commons.text.StringSubstitutor

@Service
class PromptApiService {

    private val logger = logger<PromptApiService>()
    private val langfuseConfig = ApplicationManager.getApplication().getService(LangfuseClientConfig::class.java)

    companion object {
        fun getInstance(): PromptApiService =
            ApplicationManager.getApplication().getService(PromptApiService::class.java)

        // Regex to find placeholders in prompt templates
        private val PLACEHOLDER_REGEX = Regex("\\{\\{([^}]+)}}")
    }

    /**
     * Get or create Langfuse client, prompting for configuration if needed
     */
    private fun getLangfuseClient(): LangfuseClient? {
        val settings = LangfuseSettings.getInstance()

        if (!settings.isValidConfiguration()) {
            // Show configuration dialog on EDT
            var client: LangfuseClient? = null
            ApplicationManager.getApplication().invokeAndWait {
                val result = Messages.showYesNoDialog(
                    "Langfuse is not configured. Would you like to configure it now to enable prompt compilation and tracking?",
                    "Langfuse Configuration Required",
                    "Configure Now",
                    "Skip",
                    Messages.getQuestionIcon()
                )

                if (result == Messages.YES) {
                    val project = ProjectManager.getInstance().defaultProject
                    val dialog = LangfuseConfigurationDialog(project)
                    if (dialog.showAndGet()) {
                        // Configuration was saved, try to create client
                        client = langfuseConfig.createLangfuseClient()
                    }
                }
            }
            return client
        }

        return langfuseConfig.createLangfuseClient()
    }

    /**
     * Fetch a compiled prompt from the API with simplified Langfuse integration
     */
    fun fetchCompiledPrompt(
        promptType: String,
        parameters: Map<String, String>
    ): Result<String> {
        return try {
            val langfuseClient = getLangfuseClient()

            if (langfuseClient == null) {
                logger.warn("Langfuse not configured, skipping prompt compilation")
                return Result.failure(Exception("Langfuse not configured. Please configure Langfuse to enable prompt compilation."))
            }

            try {
                // Simplified approach - just get the prompt without complex tracing for now
                val prompt = langfuseClient.prompts().get(promptType).text.orElse(null)?.prompt
                logger.info("Retrieved prompt template: $prompt")

                if (prompt == null) {
                    logger.error("Prompt template '$promptType' not found in Langfuse")
                    return Result.failure(Exception("Prompt template '$promptType' not found"))
                }

                val sub = StringSubstitutor(parameters, "{{", "}}")
                val compiledPrompt = sub.replace(prompt)
                logger.info("Compiled prompt: $compiledPrompt")

                Result.success(compiledPrompt)
            } catch (e: Exception) {
                logger.error("Failed to compile prompt: ${e.message}", e)
                throw e
            }
        } catch (e: Exception) {
            logger.error("Failed to fetch prompt from API", e)
            Result.failure(e)
        }
    }

    /**
     * Get all prompts with their variables and tags dynamically from Langfuse
     */
    fun getAllPromptVariables(): List<PromptVariablesDto> {
        logger.info("Collecting all prompts with their variables and tags")

        val langfuseClient = getLangfuseClient()
        if (langfuseClient == null) {
            logger.warn("Langfuse not configured, returning empty prompt list")
            return emptyList()
        }

        val metaList = try {
            langfuseClient.prompts().list()?.data ?: emptyList()
        } catch (e: Exception) {
            logger.error("Failed to list prompts: ${e.message}", e)
            return emptyList()
        }

        return metaList.mapNotNull { meta ->
            val name = meta.name ?: return@mapNotNull null
            val prompt = try {
                langfuseClient.prompts().get(name)
            } catch (e: Exception) {
                logger.warn("Failed to fetch prompt '$name': ${e.message}")
                null
            } ?: return@mapNotNull null

            val text = prompt.text.orElse(null)?.prompt ?: return@mapNotNull null
            val vars = PLACEHOLDER_REGEX.findAll(text).map { it.groupValues[1] }.toSet()

            // Extract tags from prompt name using intelligent pattern matching
            val tags = extractTagsFromPromptName(name)

            PromptVariablesDto(name = name, variables = vars, tags = tags)
        }
    }

    /**
     * Extract appropriate tags from prompt name for categorization
     */
    private fun extractTagsFromPromptName(promptName: String): List<String> {
        val lowerName = promptName.lowercase()
        val tags = mutableListOf<String>()

        // Pattern matching for different categories
        when {
            lowerName.contains("migration") || lowerName.contains("multipass") || lowerName.contains("rcp") -> {
                tags.add("migration")
            }
            lowerName.contains("validation") || lowerName.contains("validate") || lowerName.contains("data-validation") -> {
                tags.add("data-validation")
            }
            lowerName.contains("etl") || lowerName.contains("pipeline") || lowerName.contains("implementation") -> {
                tags.add("development")
            }
            lowerName.contains("analysis") || lowerName.contains("analyze") -> {
                tags.add("data-analysis")
            }
            lowerName.contains("test") || lowerName.contains("testing") -> {
                tags.add("testing")
            }
            lowerName.contains("doc") || lowerName.contains("documentation") -> {
                tags.add("documentation")
            }
            lowerName.contains("storage") || lowerName.contains("database") || lowerName.contains("warehouse") -> {
                tags.add("storage")
            }
            lowerName.contains("config") || lowerName.contains("configuration") || lowerName.contains("setup") -> {
                tags.add("configuration")
            }
            lowerName.contains("automat") -> {
                tags.add("automation")
            }
            else -> {
                // Default to data-analysis for general prompts
                tags.add("data-analysis")
            }
        }

        return tags
    }
}
