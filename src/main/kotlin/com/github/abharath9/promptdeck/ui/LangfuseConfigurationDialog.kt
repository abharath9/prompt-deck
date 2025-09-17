package com.github.abharath9.promptdeck.ui

import com.github.abharath9.promptdeck.config.LangfuseClientConfig
import com.github.abharath9.promptdeck.settings.LangfuseSettings
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.Messages
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPasswordField
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.JBUI
import java.awt.Dimension
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import javax.swing.JComponent
import javax.swing.JPanel

class LangfuseConfigurationDialog(private val project: Project?) : DialogWrapper(project) {

    private lateinit var urlField: JBTextField
    private lateinit var publicKeyField: JBTextField
    private lateinit var secretKeyField: JBPasswordField

    init {
        title = "Configure Langfuse Connection"
        init()
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints()

        // Load existing settings if available
        val settings = LangfuseSettings.getInstance()

        // URL Field
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST
        gbc.insets = JBUI.insets(10, 10, 5, 10)
        panel.add(JBLabel("Langfuse URL:"), gbc)

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0
        urlField = JBTextField(settings.langfuseUrl.ifEmpty { "https://your-langfuse-instance.com" })
        urlField.preferredSize = Dimension(300, urlField.preferredSize.height)
        panel.add(urlField, gbc)

        // Public Key Field
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0
        gbc.insets = JBUI.insets(5, 10, 5, 10)
        panel.add(JBLabel("Public Key:"), gbc)

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0
        publicKeyField = JBTextField(settings.publicKey)
        panel.add(publicKeyField, gbc)

        // Secret Key Field
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0
        panel.add(JBLabel("Secret Key:"), gbc)

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0
        secretKeyField = JBPasswordField()
        secretKeyField.text = settings.secretKey
        panel.add(secretKeyField, gbc)

        // Instructions
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2
        gbc.insets = JBUI.insets(15, 10, 10, 10)
        val instructions = JBLabel("<html><body style='width: 280px'>" +
                "<b>Instructions:</b><br>" +
                "1. Enter your Langfuse instance URL<br>" +
                "2. Provide your public and secret keys<br>" +
                "3. Click 'Test Connection' to verify<br>" +
                "4. Click 'OK' to save the configuration" +
                "</body></html>")
        panel.add(instructions, gbc)

        return panel
    }

    override fun createActions() = arrayOf(testConnectionAction, okAction, cancelAction)

    private val testConnectionAction = object : DialogWrapperAction("Test Connection") {
        override fun doAction(e: java.awt.event.ActionEvent?) {
            val url = urlField.text.trim()
            val publicKey = publicKeyField.text.trim()
            val secretKey = String(secretKeyField.password)

            if (url.isEmpty() || publicKey.isEmpty() || secretKey.isEmpty()) {
                Messages.showErrorDialog(
                    "Please fill in all fields before testing the connection.",
                    "Missing Configuration"
                )
                return
            }

            // Test the connection in background
            ApplicationManager.getApplication().executeOnPooledThread {
                try {
                    val testConfig = LangfuseClientConfig()
                    val client = testConfig.createLangfuseClientWithCredentials(url, publicKey, secretKey)

                    // Try a simple API call to test the connection
                    // Just check if we can access the prompts endpoint
                    client.prompts()

                    ApplicationManager.getApplication().invokeLater {
                        Messages.showInfoMessage(
                            "Connection successful! Your Langfuse configuration is working correctly.",
                            "Connection Test Successful"
                        )
                    }
                } catch (e: Exception) {
                    ApplicationManager.getApplication().invokeLater {
                        Messages.showErrorDialog(
                            "Failed to connect to Langfuse: ${e.message}\n\nPlease check your URL and credentials.",
                            "Connection Test Failed"
                        )
                    }
                }
            }
        }
    }

    override fun doOKAction() {
        val url = urlField.text.trim()
        val publicKey = publicKeyField.text.trim()
        val secretKey = String(secretKeyField.password)

        if (url.isEmpty() || publicKey.isEmpty() || secretKey.isEmpty()) {
            Messages.showErrorDialog(
                "Please fill in all required fields.",
                "Invalid Configuration"
            )
            return
        }

        // Save the settings
        val settings = LangfuseSettings.getInstance()
        settings.langfuseUrl = url
        settings.publicKey = publicKey
        settings.secretKey = secretKey
        settings.isConfigured = true

        super.doOKAction()
    }
}
