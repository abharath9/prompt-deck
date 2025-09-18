package com.github.abharath9.promptdeck.ui

import com.github.abharath9.promptdeck.model.UseCase
import com.github.abharath9.promptdeck.services.PromptTemplateService
import com.github.abharath9.promptdeck.services.CopilotIntegrationService
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.openapi.ui.Messages
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.JBColor
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import kotlinx.coroutines.runBlocking
import java.awt.*
import java.awt.event.ActionEvent
import javax.swing.*

class UseCaseVariableDialog private constructor(
    private val project: Project,
    private val useCase: UseCase
) : DialogWrapper(project) {

    private val promptTemplateService = PromptTemplateService.getInstance()
    private val copilotService = CopilotIntegrationService.getInstance()
    private val objectMapper: ObjectMapper = jacksonObjectMapper()

    // UI Components
    private val variableFields = mutableMapOf<String, JBTextField>()
    private val jsonTextArea = JBTextArea()
    private val modeToggle = JToggleButton("JSON Mode")
    private val individualModePanel = JPanel()
    private val jsonModePanel = JPanel()
    private val cardLayout = CardLayout()
    private val inputPanel = JPanel(cardLayout)
    private val validationLabel = JBLabel()

    private var currentMode = "individual"

    init {
        init()
        title = "Configure Variables - ${useCase.name}"
        setSize(700, 600) // Increased size to ensure toggle is visible
        setResizable(true)
    }

    override fun createCenterPanel(): JComponent {
        val mainPanel = JPanel(BorderLayout()).apply {
            border = JBUI.Borders.empty(16)
        }

        // Header with mode toggle
        val headerPanel = createHeaderPanel()
        mainPanel.add(headerPanel, BorderLayout.NORTH)

        // Input panel with card layout
        createInputPanels()
        mainPanel.add(inputPanel, BorderLayout.CENTER)

        // Validation panel
        val validationPanel = createValidationPanel()
        mainPanel.add(validationPanel, BorderLayout.SOUTH)

        return mainPanel
    }

    private fun createHeaderPanel(): JPanel {
        val headerPanel = JPanel(BorderLayout()).apply {
            border = JBUI.Borders.emptyBottom(16)
        }

        // Title and description
        val titlePanel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            alignmentX = Component.LEFT_ALIGNMENT
        }

        val titleLabel = JBLabel("Configure Variables").apply {
            font = font.deriveFont(Font.BOLD, 16f)
            alignmentX = Component.LEFT_ALIGNMENT
        }

        val descLabel = JBLabel("Enter values for the following variables:").apply {
            font = font.deriveFont(Font.PLAIN, 12f)
            foreground = UIUtil.getInactiveTextColor()
            alignmentX = Component.LEFT_ALIGNMENT
        }

        titlePanel.add(titleLabel)
        titlePanel.add(Box.createVerticalStrut(4))
        titlePanel.add(descLabel)

        // Mode toggle
        val togglePanel = JPanel(FlowLayout(FlowLayout.RIGHT, 8, 0)).apply {
            border = JBUI.Borders.empty(4)
        }

        modeToggle.apply {
            font = font.deriveFont(Font.BOLD, 13f)
            addActionListener { toggleMode() }
            toolTipText = "Switch between individual fields and JSON input"
            preferredSize = Dimension(120, 32)
            background = UIUtil.getButtonSelectColor()
            isOpaque = true
        }

        togglePanel.add(modeToggle)

        headerPanel.add(titlePanel, BorderLayout.WEST)
        headerPanel.add(togglePanel, BorderLayout.EAST)

        return headerPanel
    }

    private fun createInputPanels() {
        // Individual fields mode
        individualModePanel.apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            border = JBUI.Borders.empty(8)
        }

        useCase.variables.forEach { variable ->
            val fieldPanel = createVariableField(variable.name)
            individualModePanel.add(fieldPanel)
            individualModePanel.add(Box.createVerticalStrut(12))
        }

        // JSON mode
        jsonModePanel.apply {
            layout = BorderLayout()
            border = JBUI.Borders.empty(8)
        }

        val jsonLabel = JBLabel("JSON Input:").apply {
            font = font.deriveFont(Font.BOLD, 12f)
        }

        jsonTextArea.apply {
            font = Font(Font.MONOSPACED, Font.PLAIN, 12)
            lineWrap = true
            wrapStyleWord = true
            text = generateSampleJson()
            toolTipText = "Enter variable values in JSON format"
        }

        val jsonScrollPane = JBScrollPane(jsonTextArea).apply {
            preferredSize = Dimension(500, 300)
        }

        val jsonButtonPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        val parseButton = JButton("Parse JSON").apply {
            addActionListener { parseJsonToFields() }
            toolTipText = "Parse JSON and populate individual fields"
        }
        val sampleButton = JButton("Generate Sample").apply {
            addActionListener { jsonTextArea.text = generateSampleJson() }
            toolTipText = "Generate sample JSON structure"
        }

        jsonButtonPanel.add(parseButton)
        jsonButtonPanel.add(sampleButton)

        val jsonTopPanel = JPanel(BorderLayout())
        jsonTopPanel.add(jsonLabel, BorderLayout.WEST)
        jsonTopPanel.add(jsonButtonPanel, BorderLayout.EAST)

        jsonModePanel.add(jsonTopPanel, BorderLayout.NORTH)
        jsonModePanel.add(jsonScrollPane, BorderLayout.CENTER)

        // Add panels to card layout
        inputPanel.add(individualModePanel, "individual")
        inputPanel.add(jsonModePanel, "json")
    }

    private fun createVariableField(variable: String): JPanel {
        val fieldPanel = JPanel(BorderLayout()).apply {
            border = JBUI.Borders.empty(4)
        }

        val label = JBLabel("$variable:").apply {
            font = font.deriveFont(Font.BOLD, 12f)
            // Calculate minimum width needed for the text to prevent truncation
            val metrics = getFontMetrics(font)
            val textWidth = metrics.stringWidth("$variable:")
            preferredSize = Dimension(maxOf(textWidth + 10, 120), -1) // Add 10px padding, minimum 120px
        }

        val textField = JBTextField().apply {
            toolTipText = "Enter value for $variable"
            columns = 30
        }

        variableFields[variable] = textField

        fieldPanel.add(label, BorderLayout.WEST)
        fieldPanel.add(textField, BorderLayout.CENTER)

        return fieldPanel
    }

    private fun createValidationPanel(): JPanel {
        val validationPanel = JPanel(BorderLayout()).apply {
            border = JBUI.Borders.emptyTop(16)
        }

        validationLabel.apply {
            font = font.deriveFont(Font.ITALIC, 11f)
            foreground = UIUtil.getInactiveTextColor()
            text = "Ready to proceed"
        }

        validationPanel.add(validationLabel, BorderLayout.WEST)

        return validationPanel
    }

    private fun toggleMode() {
        if (currentMode == "individual") {
            // Switch to JSON mode
            fieldsToJson()
            currentMode = "json"
            modeToggle.text = "Field Mode"
            modeToggle.isSelected = true
            cardLayout.show(inputPanel, "json")
        } else {
            // Switch to individual mode
            parseJsonToFields()
            currentMode = "individual"
            modeToggle.text = "JSON Mode"
            modeToggle.isSelected = false
            cardLayout.show(inputPanel, "individual")
        }
    }

    private fun fieldsToJson() {
        val values = mutableMapOf<String, String>()
        variableFields.forEach { (key, field) ->
            val value = field.text.trim()
            if (value.isNotEmpty()) {
                values[key] = value
            }
        }

        try {
            val jsonString = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(values)
            jsonTextArea.text = jsonString
            setValidationMessage("JSON updated from fields", false)
        } catch (e: Exception) {
            setValidationMessage("Error converting fields to JSON: ${e.message}", true)
        }
    }

    private fun parseJsonToFields() {
        val jsonText = jsonTextArea.text.trim()
        if (jsonText.isEmpty()) {
            setValidationMessage("JSON is empty", true)
            return
        }

        try {
            val values: Map<String, Any> = objectMapper.readValue(jsonText)

            // Clear all fields first
            variableFields.values.forEach { it.text = "" }

            // Populate fields with JSON values
            values.forEach { (key, value) ->
                variableFields[key]?.text = value.toString()
            }

            setValidationMessage("Fields updated from JSON", false)
        } catch (e: Exception) {
            setValidationMessage("Invalid JSON: ${e.message}", true)
        }
    }

    private fun generateSampleJson(): String {
        val sampleValues = mutableMapOf<String, String>()
        useCase.variables.forEach { variable ->
            sampleValues[variable.name] = "your_${variable.name}_value"
        }

        return try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(sampleValues)
        } catch (e: Exception) {
            "{}"
        }
    }

    private fun setValidationMessage(message: String, isError: Boolean) {
        validationLabel.text = message
        validationLabel.foreground = if (isError) {
            JBColor.RED
        } else {
            UIUtil.getInactiveTextColor()
        }
    }

    private fun validateInput(): Boolean {
        // If in JSON mode, try to parse JSON first
        if (currentMode == "json") {
            try {
                parseJsonToFields()
            } catch (e: Exception) {
                setValidationMessage("Please fix JSON errors before proceeding", true)
                return false
            }
        }

        // Check if all required variables have values
        val emptyFields = mutableListOf<String>()
        variableFields.forEach { (key, field) ->
            if (field.text.trim().isEmpty()) {
                emptyFields.add(key)
            }
        }

        if (emptyFields.isNotEmpty()) {
            setValidationMessage("Please fill in all variables: ${emptyFields.joinToString(", ")}", true)
            return false
        }

        setValidationMessage("All variables are valid", false)
        return true
    }

    fun getVariableValues(): Map<String, String> {
        // If in JSON mode, make sure fields are updated from JSON
        if (currentMode == "json") {
            parseJsonToFields()
        }

        return variableFields.mapValues { it.value.text.trim() }
    }

    override fun createActions(): Array<Action> {
        return arrayOf(cancelAction, CopyAction(), SendToAgentAction())
    }

    private inner class CopyAction : AbstractAction("Copy Compiled Prompt") {
        override fun actionPerformed(e: ActionEvent?) {
            if (validateInput()) {
                val variables = getVariableValues()

                // Run the coroutine in a background thread
                Thread {
                    try {
                        val promptResult = runBlocking {
                            promptTemplateService.generatePrompt(useCase, variables)
                        }

                        SwingUtilities.invokeLater {
                            if (promptResult.isSuccess) {
                                val compiledPrompt = promptResult.getOrThrow()

                                // Copy to clipboard
                                val clipboard = Toolkit.getDefaultToolkit().systemClipboard
                                val stringSelection = java.awt.datatransfer.StringSelection(compiledPrompt)
                                clipboard.setContents(stringSelection, null)

                                Messages.showInfoMessage(
                                    project,
                                    "Compiled prompt has been copied to clipboard!",
                                    "Copy Successful"
                                )
                            } else {
                                val error = promptResult.exceptionOrNull()
                                Messages.showErrorDialog(
                                    project,
                                    "Failed to compile prompt: ${error?.message}",
                                    "Compilation Error"
                                )
                            }
                        }
                    } catch (e: Exception) {
                        SwingUtilities.invokeLater {
                            Messages.showErrorDialog(
                                project,
                                "Error compiling prompt: ${e.message}",
                                "Error"
                            )
                        }
                    }
                }.start()
            }
        }
    }

    private inner class SendToAgentAction : AbstractAction("Send to Agent") {
        override fun actionPerformed(e: ActionEvent?) {
            if (validateInput()) {
                close(OK_EXIT_CODE)
            }
        }
    }

    override fun doValidate(): ValidationInfo? {
        return if (validateInput()) null else ValidationInfo("Please fix the validation errors", inputPanel)
    }

    companion object {
        fun showWithWarning(project: Project, useCase: UseCase): UseCaseVariableDialog? {
            // Show important notice dialog first
            val result = Messages.showDialog(
                project,
                "Start new Agent chat before sending to Copilot.",
                "Important Notice",
                arrayOf("Cancel", "Continue"),
                1, // Default button index (Continue)
                Messages.getInformationIcon()
            )

            // If user clicked Continue (index 1), show the variable dialog
            return if (result == 1) {
                UseCaseVariableDialog(project, useCase)
            } else {
                null // User cancelled
            }
        }
    }
}
