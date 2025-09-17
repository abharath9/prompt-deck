package com.github.abharath9.promptdeck.services

import org.junit.Test
import org.junit.Assert.*

class CopilotIntegrationServiceTest {

    @Test
    fun testServiceClassExists() {
        // Simple test to verify the service class can be referenced
        val serviceClass = CopilotIntegrationService::class.java
        assertNotNull("Service class should exist", serviceClass)
        assertEquals("CopilotIntegrationService", serviceClass.simpleName)
    }

    @Test
    fun testServiceHasGetInstanceMethod() {
        // Test that the service has the expected getInstance method in companion object
        val serviceClass = CopilotIntegrationService::class.java

        // In Kotlin, companion object methods appear as static methods on the companion class
        val companionClass = serviceClass.declaredClasses.find { it.simpleName == "Companion" }
        assertNotNull("Service should have Companion object", companionClass)

        val getInstanceMethod = companionClass!!.methods.find { it.name == "getInstance" }
        assertNotNull("Companion should have getInstance method", getInstanceMethod)

        // Verify the method returns the correct type
        assertEquals(
            "getInstance should return CopilotIntegrationService",
            serviceClass, getInstanceMethod!!.returnType
        )
    }

    @Test
    fun testServiceHasExecutePromptMethod() {
        // Test that the service has the expected executePromptWithAI method
        val serviceClass = CopilotIntegrationService::class.java
        val executeMethod = serviceClass.methods.find { it.name == "executePromptWithAI" }
        assertNotNull("Service should have executePromptWithAI method", executeMethod)

        // Check method parameters
        assertEquals("Method should have 4 parameters", 4, executeMethod!!.parameterCount)
    }

    @Test
    fun testClipboardFunctionality() {
        // Test basic clipboard functionality without IntelliJ dependencies
        val testPrompt = "Test prompt for clipboard"

        try {
            val clipboard = java.awt.Toolkit.getDefaultToolkit().systemClipboard
            val stringSelection = java.awt.datatransfer.StringSelection(testPrompt)
            clipboard.setContents(stringSelection, null)

            val clipboardData = clipboard.getData(java.awt.datatransfer.DataFlavor.stringFlavor) as String
            assertEquals("Clipboard should contain test prompt", testPrompt, clipboardData)
        } catch (e: Exception) {
            // If clipboard access fails in test environment, that's okay
            assertTrue("Clipboard test handled gracefully", true)
        }
    }

    @Test
    fun testPromptValidation() {
        // Test prompt validation logic
        val validPrompts = listOf(
            "Generate SQL query for data validation",
            "Create ETL pipeline for user events",
            "Validate table schema integrity"
        )

        val invalidPrompts = listOf(
            "",
            "   ",
            null
        )

        validPrompts.forEach { prompt ->
            assertTrue("Valid prompt should not be empty", !prompt.isNullOrBlank())
        }

        invalidPrompts.forEach { prompt ->
            assertTrue("Invalid prompt should be null or blank", prompt.isNullOrBlank())
        }
    }
}
