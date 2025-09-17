package com.github.abharath9.promptdeck.settings

import com.github.abharath9.promptdeck.ui.LangfuseConfigurationDialog
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.ui.Messages
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.JBUI
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JPanel

class LangfuseConfigurable : Configurable {

    private var settingsPanel: JPanel? = null
    private lateinit var statusLabel: JBLabel

    override fun getDisplayName(): String = "Langfuse Integration"

    override fun createComponent(): JComponent {
        val panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints()

        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2
        gbc.anchor = GridBagConstraints.WEST
        gbc.insets = JBUI.insets(10, 10, 15, 10)
        val titleLabel = JBLabel("<html><b>Langfuse Configuration</b></html>")
        panel.add(titleLabel, gbc)

        // Status
        gbc.gridy = 1
        gbc.insets = JBUI.insets(5, 10, 10, 10)
        statusLabel = JBLabel()
        updateStatusLabel()
        panel.add(statusLabel, gbc)

        // Configuration button
        gbc.gridy = 2
        gbc.gridwidth = 1
        gbc.fill = GridBagConstraints.NONE
        val configureButton = JButton("Configure Langfuse Connection")
        configureButton.addActionListener {
            val project = ProjectManager.getInstance().defaultProject
            val dialog = LangfuseConfigurationDialog(project)
            if (dialog.showAndGet()) {
                updateStatusLabel()
                Messages.showInfoMessage(
                    "Langfuse configuration saved successfully!",
                    "Configuration Saved"
                )
            }
        }
        panel.add(configureButton, gbc)

        // Clear configuration button
        gbc.gridx = 1
        val clearButton = JButton("Clear Configuration")
        clearButton.addActionListener {
            val result = Messages.showYesNoDialog(
                "Are you sure you want to clear the Langfuse configuration?",
                "Clear Configuration",
                Messages.getQuestionIcon()
            )
            if (result == Messages.YES) {
                LangfuseSettings.getInstance().clearConfiguration()
                updateStatusLabel()
                Messages.showInfoMessage(
                    "Langfuse configuration cleared successfully!",
                    "Configuration Cleared"
                )
            }
        }
        panel.add(clearButton, gbc)

        // Instructions
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2
        gbc.fill = GridBagConstraints.HORIZONTAL
        gbc.insets = JBUI.insets(20, 10, 10, 10)
        val instructions = JBLabel("<html><body style='width: 400px'>" +
                "<b>About Langfuse Integration:</b><br><br>" +
                "Prompt Deck integrates with Langfuse to provide observability and analytics " +
                "for your prompt compilation and API interactions. Configure your Langfuse " +
                "instance connection to enable tracking and monitoring of your prompt workflows." +
                "<br><br>" +
                "Each team can configure their own Langfuse instance URL and credentials." +
                "</body></html>")
        panel.add(instructions, gbc)

        settingsPanel = panel
        return panel
    }

    private fun updateStatusLabel() {
        val settings = LangfuseSettings.getInstance()
        if (settings.isValidConfiguration()) {
            statusLabel.text = "<html><font color='green'>✓ Configured</font> - Connected to: ${settings.langfuseUrl}</html>"
        } else {
            statusLabel.text = "<html><font color='red'>✗ Not Configured</font> - Click 'Configure' to set up your connection</html>"
        }
    }

    override fun isModified(): Boolean = false

    override fun apply() {
        // Settings are applied immediately in the dialog
    }
}
