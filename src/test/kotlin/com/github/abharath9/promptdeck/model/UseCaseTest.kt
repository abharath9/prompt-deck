package com.github.abharath9.promptdeck.model

import org.junit.Test
import org.junit.Assert.*

class UseCaseTest {

    @Test
    fun testUseCaseCreation() {
        val variables = listOf(
            PromptVariable(
                name = "table_name",
                description = "Name of the table to validate",
                type = VariableType.TABLE_NAME,
                required = true
            )
        )

        val useCase = UseCase(
            id = "data-validation-test",
            name = "Data Validation Test",
            description = "Test data validation use case",
            iconPath = "/icons/data-validation.svg",
            category = UseCaseCategory.DATA_VALIDATION,
            variables = variables
        )

        assertEquals("data-validation-test", useCase.id)
        assertEquals("Data Validation Test", useCase.name)
        assertEquals(UseCaseCategory.DATA_VALIDATION, useCase.category)
        assertEquals(1, useCase.variables.size)
        assertTrue(useCase.variables.first().required)
    }

    @Test
    fun testUseCaseCategoryEnum() {
        val categories = UseCaseCategory.values()
        assertTrue("Should have multiple categories", categories.size > 5)
        assertTrue("Should contain DATA_VALIDATION", categories.contains(UseCaseCategory.DATA_VALIDATION))
        assertTrue("Should contain ETL_IMPLEMENTATION", categories.contains(UseCaseCategory.ETL_IMPLEMENTATION))
    }

    @Test
    fun testVariableTypeEnum() {
        val types = VariableType.values()
        assertTrue("Should have multiple types", types.size > 3)
        assertTrue("Should contain TEXT", types.contains(VariableType.TEXT))
        assertTrue("Should contain TABLE_NAME", types.contains(VariableType.TABLE_NAME))
    }

    @Test
    fun testPromptVariableDefaults() {
        val variable = PromptVariable(
            name = "test_var",
            description = "Test variable",
            type = VariableType.TEXT
        )

        assertEquals("test_var", variable.name)
        assertEquals("Test variable", variable.description)
        assertEquals(VariableType.TEXT, variable.type)
        assertTrue(variable.required) // Default is true, not false
        assertNull(variable.defaultValue)
        assertNull(variable.apiParameterName)
    }
}
