package com.github.abharath9.promptdeck.ui

import com.github.abharath9.promptdeck.model.*
import com.github.abharath9.promptdeck.services.PromptTemplateService
import com.github.abharath9.promptdeck.services.CopilotIntegrationService
import com.github.abharath9.promptdeck.services.CategoryService
import com.github.abharath9.promptdeck.ui.LangfuseConfigurationDialog
import com.intellij.icons.AllIcons
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBLabel
import com.intellij.ui.JBColor
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import com.intellij.util.ui.AsyncProcessIcon
import com.intellij.openapi.util.IconLoader
import kotlinx.coroutines.*
import java.awt.*
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.*

class UseCaseStudioPanel(private val project: Project) : JPanel(BorderLayout()) {

    private val promptTemplateService = PromptTemplateService.getInstance()
    private val copilotService = CopilotIntegrationService.getInstance()
    private val categoryService = CategoryService.getInstance()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    init {
        setupUI()
    }

    private fun setupUI() {
        background = UIUtil.getListBackground()

        // Modern header with gradient-like effect
        val headerPanel = createHeaderPanel()
        add(headerPanel, BorderLayout.NORTH)

        // Main content with improved layout
        val mainPanel = createMainContentPanel()
        val scrollPane = JBScrollPane(mainPanel).apply {
            border = JBUI.Borders.empty()
            verticalScrollBar.unitIncrement = 16
        }
        add(scrollPane, BorderLayout.CENTER)

        // Enhanced status bar
        val statusPanel = createStatusPanel()
        add(statusPanel, BorderLayout.SOUTH)
    }

    private fun createHeaderPanel(): JPanel {
        val headerPanel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            background = UIUtil.getPanelBackground()
            border = JBUI.Borders.compound(
                JBUI.Borders.customLine(JBColor.border(), 0, 0, 1, 0),
                JBUI.Borders.empty(16, 20)
            )
            minimumSize = Dimension(200, 80) // Adjusted for vertical layout
        }

        // Title section
        val titlePanel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            background = UIUtil.getPanelBackground()
            alignmentX = LEFT_ALIGNMENT
        }

        val titleLabel = JBLabel("Prompt Deck studio").apply {
            font = font.deriveFont(Font.BOLD, 18f) // Slightly smaller to save space
            foreground = UIUtil.getLabelForeground()
            alignmentX = LEFT_ALIGNMENT
        }

        val subtitleLabel = JBLabel("AI development workflow prompts").apply {
            font = font.deriveFont(Font.PLAIN, 11f) // Smaller subtitle
            foreground = UIUtil.getInactiveTextColor()
            alignmentX = LEFT_ALIGNMENT
        }

        titlePanel.add(titleLabel)
        titlePanel.add(Box.createVerticalStrut(2))
        titlePanel.add(subtitleLabel)

        // Action buttons section - now horizontal and always visible
        val actionsPanel = JPanel(FlowLayout(FlowLayout.LEFT, 0, 0)).apply {
            background = UIUtil.getPanelBackground()
            alignmentX = LEFT_ALIGNMENT
        }

        // Create more prominent action buttons
        val configureLangfuseButton = createActionButton("Config", "Configure Langfuse server settings") {
            configureLangfuse()
        }

        val refreshButton = createActionButton("Refresh", "Refresh use cases from server") {
            refreshUseCases()
        }

        // Add buttons with spacing - config first, then refresh
        actionsPanel.add(configureLangfuseButton)
        actionsPanel.add(Box.createHorizontalStrut(8))
        actionsPanel.add(refreshButton)

        // Add sections to header with proper spacing
        headerPanel.add(titlePanel)
        headerPanel.add(Box.createVerticalStrut(12))
        headerPanel.add(actionsPanel)

        return headerPanel
    }

    private fun createActionButton(text: String, tooltip: String, action: () -> Unit): JButton {
        return JButton(text).apply {
            font = font.deriveFont(Font.PLAIN, 12f)
            foreground = JBColor.BLUE
            background = UIUtil.getPanelBackground()
            isBorderPainted = true
            border = JBUI.Borders.compound(
                JBUI.Borders.customLine(JBColor.BLUE, 1),
                JBUI.Borders.empty(4, 12)
            )
            cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            toolTipText = tooltip
            isContentAreaFilled = false
            isFocusPainted = false
            preferredSize = Dimension(80, 28) // Fixed size for consistent appearance

            addMouseListener(object : MouseAdapter() {
                override fun mouseEntered(e: MouseEvent?) {
                    foreground = JBColor.WHITE
                    background = JBColor.BLUE
                    isContentAreaFilled = true
                    repaint()
                }

                override fun mouseExited(e: MouseEvent?) {
                    foreground = JBColor.BLUE
                    background = UIUtil.getPanelBackground()
                    isContentAreaFilled = false
                    repaint()
                }

                override fun mouseClicked(e: MouseEvent?) {
                    action()
                }
            })
        }
    }

    private fun createMainContentPanel(): JPanel {
        val mainPanel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            background = UIUtil.getListBackground()
            border = JBUI.Borders.empty(20)
        }

        // Get use cases in the order they were defined (which now respects our reordering)
        val allUseCases = promptTemplateService.getAllUseCases()

        if (allUseCases.isEmpty()) {
            mainPanel.add(createEmptyState())
            return mainPanel
        }

        // Create a modern grid layout
        val gridPanel = createUseCaseGrid(allUseCases)
        mainPanel.add(gridPanel)

        return mainPanel
    }

    private fun createUseCaseGrid(useCases: List<UseCase>): JPanel {
        val gridPanel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            background = UIUtil.getListBackground()
        }

        useCases.forEach { useCase ->
            val card = createSimpleUseCaseCard(useCase)
            gridPanel.add(card)
            gridPanel.add(Box.createVerticalStrut(6)) // Tight spacing between cards
        }

        return gridPanel
    }

    private fun createSimpleUseCaseCard(useCase: UseCase): JPanel {
        val card = JPanel(BorderLayout()).apply {
            background = UIUtil.getPanelBackground()
            preferredSize = Dimension(-1, 40) // Ultra-compact height like your examples
            maximumSize = Dimension(Int.MAX_VALUE, 40)
            cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        }

        // Minimal border - clean and simple
        card.border = JBUI.Borders.compound(
            JBUI.Borders.customLine(JBColor.border(), 1),
            JBUI.Borders.empty(6, 16) // Generous horizontal padding, minimal vertical
        )

        // Left side: Icon and title in horizontal layout
        val leftPanel = JPanel(FlowLayout(FlowLayout.LEFT, 0, 0)).apply {
            background = UIUtil.getPanelBackground()
        }

        val iconLabel = JBLabel(getModernIconForUseCase(useCase)).apply {
            preferredSize = Dimension(32, 32) // Larger, more visible icon
            horizontalAlignment = SwingConstants.CENTER
        }

        val titleLabel = JBLabel(useCase.name).apply {
            font = font.deriveFont(Font.PLAIN, 14f) // Clean, readable font
            foreground = UIUtil.getLabelForeground()
            border = JBUI.Borders.emptyLeft(12) // Good spacing between icon and title
        }

        leftPanel.add(iconLabel)
        leftPanel.add(titleLabel)

        // Right side: Subtle status indicator (only if needed)
        val rightPanel = JPanel(FlowLayout(FlowLayout.RIGHT, 0, 0)).apply {
            background = UIUtil.getPanelBackground()
        }

        // Only show parameter count if there are parameters
        if (useCase.variables.isNotEmpty()) {
            val statusLabel = JBLabel("${useCase.variables.size} param${if (useCase.variables.size > 1) "s" else ""}").apply {
                font = font.deriveFont(Font.PLAIN, 11f)
                foreground = UIUtil.getInactiveTextColor()
            }
            rightPanel.add(statusLabel)
        }

        card.add(leftPanel, BorderLayout.WEST)
        card.add(rightPanel, BorderLayout.EAST)

        // Clean hover effects and click handling
        setupSimpleCardInteractions(card, useCase)

        return card
    }

    private fun setupSimpleCardInteractions(card: JPanel, useCase: UseCase) {
        var isLoading = false

        card.addMouseListener(object : MouseAdapter() {
            override fun mouseEntered(e: MouseEvent?) {
                if (!isLoading) {
                    card.background = UIUtil.getListSelectionBackground(false)
                    card.border = JBUI.Borders.compound(
                        JBUI.Borders.customLine(JBColor.BLUE, 2),
                        JBUI.Borders.empty(5, 15) // Adjust padding to compensate for thicker border
                    )
                    card.repaint()
                }
            }

            override fun mouseExited(e: MouseEvent?) {
                if (!isLoading) {
                    card.background = UIUtil.getPanelBackground()
                    card.border = JBUI.Borders.compound(
                        JBUI.Borders.customLine(JBColor.border(), 1),
                        JBUI.Borders.empty(6, 16) // Back to normal padding
                    )
                    card.repaint()
                }
            }

            override fun mouseClicked(e: MouseEvent?) {
                if (!isLoading) {
                    isLoading = true
                    executeUseCaseWithSimpleLoading(card, useCase) {
                        isLoading = false
                    }
                }
            }
        })

        // Simple, informative tooltip
        card.toolTipText = "${useCase.name} - ${useCase.description}"
    }

    private fun executeUseCaseWithSimpleLoading(card: JPanel, useCase: UseCase, onComplete: () -> Unit) {
        // Show minimal loading state
        showSimpleCardLoading(card, true, useCase)

        scope.launch {
            try {
                executeUseCase(useCase)
            } finally {
                SwingUtilities.invokeLater {
                    showSimpleCardLoading(card, false, useCase)
                    onComplete()
                }
            }
        }
    }

    private fun showSimpleCardLoading(card: JPanel, isLoading: Boolean, useCase: UseCase? = null) {
        if (isLoading && useCase != null) {
            card.cursor = Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
            card.background = UIUtil.getListSelectionBackground(true)

            // Minimal loading indicator
            card.removeAll()

            val loadingPanel = JPanel(BorderLayout()).apply {
                background = UIUtil.getListSelectionBackground(true)
                border = JBUI.Borders.empty(6, 16)
            }

            val leftPanel = JPanel(FlowLayout(FlowLayout.LEFT, 0, 0)).apply {
                background = UIUtil.getListSelectionBackground(true)
            }

            val loadingIcon = AsyncProcessIcon("Loading").apply {
                preferredSize = Dimension(16, 16)
            }

            val loadingLabel = JBLabel("Executing ${useCase.name}...").apply {
                font = font.deriveFont(Font.ITALIC, 13f)
                foreground = UIUtil.getInactiveTextColor()
                border = JBUI.Borders.emptyLeft(8)
            }

            leftPanel.add(loadingIcon)
            leftPanel.add(loadingLabel)

            loadingPanel.add(leftPanel, BorderLayout.WEST)
            card.add(loadingPanel, BorderLayout.CENTER)

        } else {
            card.cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            // Restore original simple card content
            if (!isLoading && useCase != null) {
                card.removeAll()

                // Recreate simple card layout
                val leftPanel = JPanel(FlowLayout(FlowLayout.LEFT, 0, 0)).apply {
                    background = UIUtil.getPanelBackground()
                }

                val iconLabel = JBLabel(getModernIconForUseCase(useCase)).apply {
                    preferredSize = Dimension(32, 32)
                    horizontalAlignment = SwingConstants.CENTER
                }

                val titleLabel = JBLabel(useCase.name).apply {
                    font = font.deriveFont(Font.PLAIN, 14f)
                    foreground = UIUtil.getLabelForeground()
                    border = JBUI.Borders.emptyLeft(12)
                }

                leftPanel.add(iconLabel)
                leftPanel.add(titleLabel)

                val rightPanel = JPanel(FlowLayout(FlowLayout.RIGHT, 0, 0)).apply {
                    background = UIUtil.getPanelBackground()
                }

                if (useCase.variables.isNotEmpty()) {
                    val statusLabel = JBLabel("${useCase.variables.size} param${if (useCase.variables.size > 1) "s" else ""}").apply {
                        font = font.deriveFont(Font.PLAIN, 11f)
                        foreground = UIUtil.getInactiveTextColor()
                    }
                    rightPanel.add(statusLabel)
                }

                card.add(leftPanel, BorderLayout.WEST)
                card.add(rightPanel, BorderLayout.EAST)

                // Reset background and border
                card.background = UIUtil.getPanelBackground()
                card.border = JBUI.Borders.compound(
                    JBUI.Borders.customLine(JBColor.border(), 1),
                    JBUI.Borders.empty(6, 16)
                )
            }
        }
        card.revalidate()
        card.repaint()
    }

    private fun createEmptyState(): JPanel {
        val emptyPanel = JPanel(BorderLayout()).apply {
            background = UIUtil.getListBackground()
            preferredSize = Dimension(400, 200)
        }

        val messagePanel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            background = UIUtil.getListBackground()
        }

        val iconLabel = JBLabel("🚀").apply {
            font = font.deriveFont(48f)
            horizontalAlignment = SwingConstants.CENTER
            alignmentX = CENTER_ALIGNMENT
        }

        val titleLabel = JBLabel("No use cases available").apply {
            font = font.deriveFont(Font.BOLD, 16f)
            horizontalAlignment = SwingConstants.CENTER
            alignmentX = CENTER_ALIGNMENT
            foreground = UIUtil.getLabelForeground()
        }

        val descLabel = JBLabel("Check your configuration or try refreshing").apply {
            font = font.deriveFont(Font.PLAIN, 12f)
            horizontalAlignment = SwingConstants.CENTER
            alignmentX = CENTER_ALIGNMENT
            foreground = UIUtil.getInactiveTextColor()
        }

        messagePanel.add(iconLabel)
        messagePanel.add(Box.createVerticalStrut(16))
        messagePanel.add(titleLabel)
        messagePanel.add(Box.createVerticalStrut(8))
        messagePanel.add(descLabel)

        emptyPanel.add(messagePanel, BorderLayout.CENTER)
        return emptyPanel
    }

    private fun createStatusPanel(): JPanel {
        val statusPanel = JPanel(BorderLayout()).apply {
            background = UIUtil.getPanelBackground()
            border = JBUI.Borders.compound(
                JBUI.Borders.customLine(JBColor.border(), 1, 0, 0, 0),
                JBUI.Borders.empty(8, 16)
            )
        }

        val leftPanel = JPanel(FlowLayout(FlowLayout.LEFT, 0, 0))
        leftPanel.background = UIUtil.getPanelBackground()

        val copilotStatus = if (copilotService.validateCopilotAvailability(project)) {
            JBLabel("● GitHub Copilot ready", AllIcons.General.InspectionsOK, SwingConstants.LEFT).apply {
                foreground = JBColor(Color(0, 128, 0), Color(0, 200, 0))
                font = font.deriveFont(Font.BOLD, 12f)
            }
        } else {
            JBLabel("● GitHub Copilot unavailable", AllIcons.General.Warning, SwingConstants.LEFT).apply {
                foreground = JBColor(Color(255, 140, 0), Color(255, 180, 0))
                font = font.deriveFont(Font.BOLD, 12f)
            }
        }

        leftPanel.add(copilotStatus)

        val rightPanel = JPanel(FlowLayout(FlowLayout.RIGHT, 0, 0))
        rightPanel.background = UIUtil.getPanelBackground()

        val useCaseCount = promptTemplateService.getAllUseCases().size
        val countLabel = JBLabel("$useCaseCount use cases loaded").apply {
            font = font.deriveFont(Font.PLAIN, 11f)
            foreground = UIUtil.getInactiveTextColor()
        }

        rightPanel.add(countLabel)

        statusPanel.add(leftPanel, BorderLayout.WEST)
        statusPanel.add(rightPanel, BorderLayout.EAST)

        return statusPanel
    }

    private fun refreshUseCases() {
        scope.launch {
            try {
                // Show loading state (removed notification here to avoid duplicates)
                // SwingUtilities.invokeLater {
                //     showNotification("Refresh", "Refreshing prompts from Langfuse...")
                // }

                // Refresh prompts from Langfuse in background thread
                promptTemplateService.refreshUseCasesFromLangfuse()

                // Update UI on EDT
                SwingUtilities.invokeLater {
                    removeAll()
                    setupUI()
                    revalidate()
                    repaint()
                    showNotification("Refresh", "Prompts refreshed successfully from Langfuse!")
                }
            } catch (e: Exception) {
                SwingUtilities.invokeLater {
                    showNotification("Refresh Error", "Failed to refresh prompts: ${e.message}")
                }
            }
        }
    }

    private fun configureLangfuse() {
        val dialog = LangfuseConfigurationDialog(project)
        if (dialog.showAndGet()) {
            // Configuration was saved successfully
            showNotification("Langfuse Configuration", "Langfuse has been successfully configured!")
        }
    }

    private fun executeUseCase(useCase: UseCase) {
        if (useCase.variables.isEmpty()) {
            // No variables needed, execute directly
            scope.launch {
                try {
                    val promptResult = promptTemplateService.generatePrompt(useCase, emptyMap())

                    SwingUtilities.invokeLater {
                        if (promptResult.isSuccess) {
                            val finalPrompt = promptResult.getOrThrow()
                            executeFinalPrompt(finalPrompt, useCase.name)
                        } else {
                            val error = promptResult.exceptionOrNull()
                            showNotification("API Error", "Failed to fetch prompt from API: ${error?.message}")

                            // Fallback to template if API fails and template exists
                            if (!useCase.promptTemplate.isNullOrBlank()) {
                                showNotification("Fallback", "Using template fallback for '${useCase.name}'")
                                val fallbackPrompt = promptTemplateService.substituteVariables(useCase.promptTemplate, emptyMap())
                                executeFinalPrompt(fallbackPrompt, useCase.name)
                            }
                        }
                    }
                } catch (e: Exception) {
                    SwingUtilities.invokeLater {
                        showNotification("Error", "Unexpected error: ${e.message}")
                    }
                }
            }
            return
        }

        // Show variable input dialog with warning
        val dialog = UseCaseVariableDialog.showWithWarning(project, useCase)
        if (dialog?.showAndGet() == true) {
            val variables = dialog.getVariableValues()

            Thread {
                try {
                    runBlocking {
                        val promptResult = promptTemplateService.generatePrompt(useCase, variables)

                        SwingUtilities.invokeLater {
                            if (promptResult.isSuccess) {
                                val finalPrompt = promptResult.getOrThrow()
                                executeFinalPrompt(finalPrompt, useCase.name)
                            } else {
                                val error = promptResult.exceptionOrNull()
                                showNotification("API Error", "Failed to fetch prompt from API: ${error?.message}")

                                // Fallback to template if API fails and template exists
                                if (!useCase.promptTemplate.isNullOrBlank()) {
                                    showNotification("Fallback", "Using template fallback for '${useCase.name}'")
                                    val fallbackPrompt = promptTemplateService.substituteVariables(useCase.promptTemplate, variables)
                                    executeFinalPrompt(fallbackPrompt, useCase.name)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    SwingUtilities.invokeLater {
                        showNotification("Error", "Unexpected error: ${e.message}")
                    }
                }
            }.start()
        }
    }

    private fun executeFinalPrompt(prompt: String, useCaseName: String) {
        copilotService.executePromptWithAI(project, prompt, useNewChat = true) { success ->
            SwingUtilities.invokeLater {
                if (success) {
                    // Removed redundant success notification - GitHub Copilot already shows its own notification
                    // showNotification("Success", "Prompt for '$useCaseName' sent to new Copilot chat session")
                } else {
                    showNotification("Error", "Failed to execute '$useCaseName'. Please check if GitHub Copilot is available.")
                }
            }
        }
    }

    private fun showNotification(title: String, message: String) {
        val notification = com.intellij.notification.Notification(
            "Prompt Deck",
            title,
            message,
            com.intellij.notification.NotificationType.INFORMATION
        )
        com.intellij.notification.Notifications.Bus.notify(notification, project)
    }

    private fun getModernIconForUseCase(useCase: UseCase): Icon {
        // Use CategoryService to get icon based on tags from Langfuse
        // If no tags are available, fall back to the primary tag from the first tag or use category
        val primaryTag = useCase.tags.firstOrNull() ?: when (useCase.category) {
            UseCaseCategory.DATA_VALIDATION -> "data-validation"
            UseCaseCategory.ETL_IMPLEMENTATION -> "development"
            UseCaseCategory.DATA_ANALYSIS -> "data-analysis"
            UseCaseCategory.MIGRATION -> "migration"
            UseCaseCategory.DOCUMENTATION -> "documentation"
            UseCaseCategory.TESTING -> "testing"
            UseCaseCategory.MONITORING -> "storage"
            else -> null
        }

        return categoryService.getIconForTag(primaryTag)
    }
}
