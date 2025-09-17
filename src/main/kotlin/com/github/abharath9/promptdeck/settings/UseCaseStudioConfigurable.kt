package com.github.abharath9.promptdeck.settings

import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.JBUI
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import javax.swing.JComponent
import javax.swing.JPanel

class UseCaseStudioConfigurable : Configurable {

    private var settingsPanel: JPanel? = null
    private lateinit var enableDebugLoggingCheckBox: JBCheckBox
    private lateinit var maxPromptLengthField: JBTextField
    private lateinit var promptCacheTtlField: JBTextField

    override fun getDisplayName(): String = "Prompt Deck General"

    override fun createComponent(): JComponent {
        val panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints()

        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2
        gbc.anchor = GridBagConstraints.WEST
        gbc.insets = JBUI.insets(10, 10, 15, 10)
        val titleLabel = JBLabel("<html><b>General Settings</b></html>")
        panel.add(titleLabel, gbc)

        // Enable debug logging
        gbc.gridy = 1; gbc.gridwidth = 2
        gbc.insets = JBUI.insets(5, 10, 5, 10)
        enableDebugLoggingCheckBox = JBCheckBox("Enable debug logging for prompt processing")
        panel.add(enableDebugLoggingCheckBox, gbc)

        // Max prompt length
        gbc.gridy = 2; gbc.gridwidth = 1
        gbc.insets = JBUI.insets(10, 10, 5, 10)
        panel.add(JBLabel("Max prompt length (characters):"), gbc)

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0
        maxPromptLengthField = JBTextField("10000")
        panel.add(maxPromptLengthField, gbc)

        // Prompt cache TTL
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0
        gbc.insets = JBUI.insets(5, 10, 5, 10)
        panel.add(JBLabel("Prompt cache TTL (minutes):"), gbc)

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0
        promptCacheTtlField = JBTextField("30")
        panel.add(promptCacheTtlField, gbc)

        // Instructions
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2
        gbc.fill = GridBagConstraints.HORIZONTAL
        gbc.insets = JBUI.insets(20, 10, 10, 10)
        val instructions = JBLabel("<html><body style='width: 400px'>" +
                "<b>About these settings:</b><br><br>" +
                "These are general configuration options for Prompt Deck. " +
                "For Langfuse-specific settings (API keys, endpoints), " +
                "please use the 'Langfuse Integration' settings page." +
                "</body></html>")
        panel.add(instructions, gbc)

        settingsPanel = panel
        return panel
    }

    override fun isModified(): Boolean {
        // Check if any settings have been modified from their saved values
        // For now, return false since we don't have persistence implemented
        return false
    }

    override fun apply() {
        // Save the general settings
        // TODO: Implement persistence for these general settings
    }

    override fun reset() {
        // Reset to saved values
        enableDebugLoggingCheckBox.isSelected = false
        maxPromptLengthField.text = "10000"
        promptCacheTtlField.text = "30"
    }
}
