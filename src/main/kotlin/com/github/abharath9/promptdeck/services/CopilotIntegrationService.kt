package com.github.abharath9.promptdeck.services

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.ToolWindowManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.awt.Robot
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.awt.event.KeyEvent
import javax.swing.SwingUtilities
import javax.swing.Timer
import javax.swing.text.JTextComponent

@Service
class CopilotIntegrationService {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    companion object {
        fun getInstance(): CopilotIntegrationService =
            ApplicationManager.getApplication().getService(CopilotIntegrationService::class.java)
    }

    /**
     * Execute prompt with AI assistant integration
     * Tries GitHub Copilot if available, otherwise provides fallback options
     */
    fun executePromptWithAI(project: Project, prompt: String, useNewChat: Boolean = false, callback: (Boolean) -> Unit) {
        scope.launch {
            try {
                // Always copy prompt to clipboard first
                val clipboard = Toolkit.getDefaultToolkit().systemClipboard
                clipboard.setContents(StringSelection(prompt), null)

                ApplicationManager.getApplication().invokeLater {
                    // Try GitHub Copilot integration with automatic text insertion
                    val success = if (useNewChat) {
                        tryOpenNewCopilotChatWithText(project, prompt)
                    } else {
                        tryOpenCopilotChatWithText(project, prompt)
                    }

                    if (success) {
                        callback(true)
                    } else {
                        // Fallback: Show prompt in dialog and copy to clipboard
                        showPromptFallback(project, prompt)
                        callback(false)
                    }
                }

            } catch (_: Exception) {
                ApplicationManager.getApplication().invokeLater {
                    showPromptFallback(project, prompt)
                    callback(false)
                }
            }
        }
    }

    /**
     * Try to open GitHub Copilot Chat and automatically insert text
     */
    private fun tryOpenCopilotChatWithText(project: Project, prompt: String): Boolean {
        return try {
            val toolWindowManager = ToolWindowManager.getInstance(project)
            val copilotWindow = toolWindowManager.getToolWindow("GitHub Copilot Chat")

            if (copilotWindow != null) {
                copilotWindow.activate {
                    // Wait a moment for the window to fully activate, then try to insert text
                    Timer(500) {
                        insertTextIntoCopilotChat(prompt)
                    }.apply {
                        isRepeats = false
                        start()
                    }
                }
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Try to open a new GitHub Copilot Chat session with automatic text insertion
     */
    private fun tryOpenNewCopilotChatWithText(project: Project, prompt: String): Boolean {
        return try {
            // Try to trigger new chat action if available
            val actionManager = ActionManager.getInstance()
            val newChatAction = actionManager.getAction("github.copilot.chat.newChat")

            if (newChatAction != null) {
                try {
                    actionManager.tryToExecute(newChatAction, null, null, null, true)

                    // Wait a bit longer for new chat to load, then insert text
                    Timer(1000) {
                        insertTextIntoCopilotChat(prompt)
                    }.apply {
                        isRepeats = false
                        start()
                    }
                    return true
                } catch (_: Exception) {
                    // Action execution failed, fall back to regular chat
                }
            }

            // Fall back to regular chat if new chat action failed or not available
            tryOpenCopilotChatWithText(project, prompt)

        } catch (_: Exception) {
            // Fall back to regular chat on any error
            tryOpenCopilotChatWithText(project, prompt)
        }
    }

    /**
     * Attempt to insert text into the active Copilot Chat input field
     * Uses multiple strategies to find and populate the input field
     */
    private fun insertTextIntoCopilotChat(prompt: String) {
        try {
            // Strategy 1: Try to find text components and insert directly
            SwingUtilities.invokeLater {
                val focusedComponent = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner

                if (focusedComponent is JTextComponent) {
                    // Direct text insertion if we have a text component focused
                    focusedComponent.text = prompt

                    // Submit the prompt by simulating Enter key press
                    Timer(300) {
                        try {
                            val robot = Robot()
                            robot.keyPress(KeyEvent.VK_ENTER)
                            robot.keyRelease(KeyEvent.VK_ENTER)
                        } catch (_: Exception) {
                            // Enter key press failed
                        }
                    }.apply {
                        isRepeats = false
                        start()
                    }
                    return@invokeLater
                }

                // Strategy 2: Use Robot to simulate paste and submit after a short delay
                Timer(200) {
                    try {
                        val robot = Robot()
                        // Focus on the input field and paste
                        robot.keyPress(KeyEvent.VK_META) // Cmd key on macOS
                        robot.keyPress(KeyEvent.VK_V)
                        robot.keyRelease(KeyEvent.VK_V)
                        robot.keyRelease(KeyEvent.VK_META)

                        // Wait a moment for paste to complete, then submit
                        Timer(300) {
                            try {
                                robot.keyPress(KeyEvent.VK_ENTER)
                                robot.keyRelease(KeyEvent.VK_ENTER)
                            } catch (_: Exception) {
                                // Enter key press failed
                            }
                        }.apply {
                            isRepeats = false
                            start()
                        }

                    } catch (_: Exception) {
                        // Robot approach failed, user will need to paste manually
                    }
                }.apply {
                    isRepeats = false
                    start()
                }
            }
        } catch (_: Exception) {
            // If all strategies fail, the prompt is still in clipboard for manual pasting
        }
    }

    /**
     * Try to open GitHub Copilot Chat (if available)
     * Returns true if successful, false if Copilot is not available
     */
    private fun tryOpenCopilotChat(project: Project, prompt: String): Boolean {
        return try {
            val toolWindowManager = ToolWindowManager.getInstance(project)
            val copilotWindow = toolWindowManager.getToolWindow("GitHub Copilot Chat")

            if (copilotWindow != null) {
                copilotWindow.activate {
                    // Just activate the window - user can paste manually with Cmd+V
                    // This avoids accessibility permissions and sounds
                }
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Try to open a new GitHub Copilot Chat session
     */
    private fun tryOpenNewCopilotChat(project: Project, prompt: String): Boolean {
        return try {
            // Try to trigger new chat action if available
            val actionManager = ActionManager.getInstance()
            val newChatAction = actionManager.getAction("github.copilot.chat.newChat")

            if (newChatAction != null) {
                // Use direct action execution to avoid deprecated constructors
                val dataContext = com.intellij.openapi.actionSystem.impl.SimpleDataContext.getProjectContext(project)

                // Execute the action directly - tryToExecute returns ActionCallback, not Boolean
                try {
                    actionManager.tryToExecute(newChatAction, null, null, null, true)
                    // If we get here without exception, the action was executed successfully
                    return true
                } catch (_: Exception) {
                    // Action execution failed, fall back to regular chat
                }
            }

            // Fall back to regular chat if new chat action failed or not available
            tryOpenCopilotChat(project, prompt)

        } catch (_: Exception) {
            // Fall back to regular chat on any error
            tryOpenCopilotChat(project, prompt)
        }
    }

    /**
     * Fallback when GitHub Copilot is not available
     * Shows the prompt in a dialog and provides instructions
     */
    private fun showPromptFallback(project: Project, prompt: String) {
        val message = """
            GitHub Copilot is not available or not installed.
            
            The generated prompt has been copied to your clipboard.
            You can paste it into any AI assistant:
            
            • GitHub Copilot Chat (if installed separately)
            • ChatGPT
            • Claude
            • Any other AI assistant
            
            Just press Cmd+V to paste the prompt.
            
            Prompt length: ${prompt.length} characters
        """.trimIndent()

        Messages.showInfoMessage(project, message, "Prompt Generated - Ready to Use")

        showNotification(
            project,
            "Prompt copied to clipboard. Paste with Cmd+V into your preferred AI assistant.",
            NotificationType.INFORMATION
        )
    }

    /**
     * Show notification to user
     */
    private fun showNotification(project: Project, message: String, type: NotificationType) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("Prompt Deck")
            .createNotification(message, type)
            .notify(project)
    }

    // Legacy method for backward compatibility
    @Deprecated("Use executePromptWithAI instead", ReplaceWith("executePromptWithAI(project, prompt, useNewChat, callback)"))
    fun executePromptWithCopilot(project: Project, prompt: String, useNewChat: Boolean = false, callback: (Boolean) -> Unit) {
        executePromptWithAI(project, prompt, useNewChat, callback)
    }

    /**
     * Check if GitHub Copilot is available in the current project
     * Used by UI components to show status
     */
    fun validateCopilotAvailability(project: Project): Boolean {
        return try {
            val toolWindowManager = ToolWindowManager.getInstance(project)
            val copilotWindow = toolWindowManager.getToolWindow("GitHub Copilot Chat")
            copilotWindow != null
        } catch (_: Exception) {
            false
        }
    }
}
