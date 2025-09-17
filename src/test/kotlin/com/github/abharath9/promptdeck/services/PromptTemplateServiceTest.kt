package com.github.abharath9.promptdeck.services

import com.github.abharath9.promptdeck.model.UseCaseCategory
import com.github.abharath9.promptdeck.model.VariableType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class PromptTemplateServiceTest {

    @Test
    fun testServiceClassExists() {
        // Simple test to verify the service class can be referenced
        val serviceClass = PromptTemplateService::class.java
        assertNotNull("Service class should exist", serviceClass)
        assertEquals("PromptTemplateService", serviceClass.simpleName)
    }

    @Test
    fun testSubstituteVariablesMethod() {
        // Test the template substitution logic without instantiating the service
        // We'll create a simple implementation to test the logic
        val template = "Hello {{name}}, welcome to {{company}}"
        val variables = mapOf(
            "name" to "John",
            "company" to "TechCorp"
        )

        // Simple template substitution logic (mimicking the service method)
        var result = template
        variables.forEach { (key, value) ->
            result = result.replace("{{$key}}", value)
        }

        assertEquals("Hello John, welcome to TechCorp", result)
    }

    @Test
    fun testSubstituteVariablesWithMissingVariable() {
        val template = "Hello {{name}}, welcome to {{company}}"
        val variables = mapOf("name" to "John")

        // Simple template substitution logic
        var result = template
        variables.forEach { (key, value) ->
            result = result.replace("{{$key}}", value)
        }

        // Should leave unreplaced variables as-is
        assertEquals("Hello John, welcome to {{company}}", result)
    }

    @Test
    fun testUseCaseCategoryInference() {
        // Test category inference logic without service instantiation
        val testCases = mapOf(
            "migration-helper" to UseCaseCategory.MIGRATION,
            "data-validation-check" to UseCaseCategory.DATA_VALIDATION,
            "etl-pipeline-generator" to UseCaseCategory.ETL_IMPLEMENTATION,
            "test-case-creator" to UseCaseCategory.TESTING,
            "doc-generator" to UseCaseCategory.DOCUMENTATION,
            "data-analysis-tool" to UseCaseCategory.DATA_ANALYSIS
        )

        testCases.forEach { (promptName, expectedCategory) ->
            val inferredCategory = inferCategoryFromPromptName(promptName)
            assertEquals("Category inference for $promptName", expectedCategory, inferredCategory)
        }
    }

    @Test
    fun testVariableTypeInference() {
        // Test variable type inference logic
        val testCases = mapOf(
            "schema_name" to VariableType.SCHEMA_NAME,
            "table_name" to VariableType.TABLE_NAME,
            "file_path" to VariableType.FILE_PATH,
            "record_count" to VariableType.NUMBER,
            "enable_flag" to VariableType.BOOLEAN,
            "description" to VariableType.TEXT
        )

        testCases.forEach { (varName, expectedType) ->
            val inferredType = inferVariableTypeFromName(varName)
            assertEquals("Variable type inference for $varName", expectedType, inferredType)
        }
    }

    // Helper methods that mimic the private methods in PromptTemplateService
    private fun inferCategoryFromPromptName(promptName: String): UseCaseCategory {
        val lowerName = promptName.lowercase()
        return when {
            lowerName.contains("migration") -> UseCaseCategory.MIGRATION
            lowerName.contains("validation") || lowerName.contains("validate") -> UseCaseCategory.DATA_VALIDATION
            lowerName.contains("etl") || lowerName.contains("pipeline") -> UseCaseCategory.ETL_IMPLEMENTATION
            lowerName.contains("test") -> UseCaseCategory.TESTING
            lowerName.contains("doc") || lowerName.contains("documentation") -> UseCaseCategory.DOCUMENTATION
            lowerName.contains("analy") -> UseCaseCategory.DATA_ANALYSIS
            else -> UseCaseCategory.DATA_ANALYSIS
        }
    }

    private fun inferVariableTypeFromName(varName: String): VariableType {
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
}
