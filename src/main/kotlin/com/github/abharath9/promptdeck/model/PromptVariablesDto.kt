package com.github.abharath9.promptdeck.model

/**
 * Data transfer object for prompt information fetched dynamically from Langfuse
 */
data class PromptVariablesDto(
    val name: String,
    val variables: Set<String>,
    val tags: List<String> = emptyList()
)
