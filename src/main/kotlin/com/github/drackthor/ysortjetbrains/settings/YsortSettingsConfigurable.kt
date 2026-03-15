package com.github.drackthor.ysortjetbrains.settings

import com.github.drackthor.ysortjetbrains.MyBundle
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBLabel
import com.intellij.util.EnvironmentUtil
import com.intellij.util.ui.FormBuilder
import java.io.File
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener

class YsortSettingsConfigurable : Configurable {

    private var mainPanel: JPanel? = null
    private var executablePathField: TextFieldWithBrowseButton? = null
    private var configPathField: TextFieldWithBrowseButton? = null
    private var execStatusLabel: JBLabel? = null
    private var configStatusLabel: JBLabel? = null

    override fun getDisplayName(): String = MyBundle.message("settings.displayName")

    override fun createComponent(): JComponent {
        val execStatus = JBLabel()
        execStatusLabel = execStatus

        val configStatus = JBLabel()
        configStatusLabel = configStatus

        val execField = TextFieldWithBrowseButton().apply {
            addBrowseFolderListener(
                null,
                FileChooserDescriptorFactory.singleFile()
                    .withTitle(MyBundle.message("settings.executable.browseTitle"))
                    .withDescription(MyBundle.message("settings.executable.browseDescription"))
            )
            textField.document.addDocumentListener(object : DocumentListener {
                override fun insertUpdate(e: DocumentEvent) = updateExecStatus()
                override fun removeUpdate(e: DocumentEvent) = updateExecStatus()
                override fun changedUpdate(e: DocumentEvent) = updateExecStatus()
            })
        }
        executablePathField = execField

        val configField = TextFieldWithBrowseButton().apply {
            addBrowseFolderListener(
                null,
                FileChooserDescriptorFactory.singleFile()
                    .withTitle(MyBundle.message("settings.config.browseTitle"))
                    .withDescription(MyBundle.message("settings.config.browseDescription"))
            )
            textField.document.addDocumentListener(object : DocumentListener {
                override fun insertUpdate(e: DocumentEvent) = updateConfigStatus()
                override fun removeUpdate(e: DocumentEvent) = updateConfigStatus()
                override fun changedUpdate(e: DocumentEvent) = updateConfigStatus()
            })
        }
        configPathField = configField

        val execRow = JPanel(java.awt.BorderLayout(5, 0)).apply {
            add(execField, java.awt.BorderLayout.CENTER)
            add(execStatus, java.awt.BorderLayout.EAST)
        }

        val configRow = JPanel(java.awt.BorderLayout(5, 0)).apply {
            add(configField, java.awt.BorderLayout.CENTER)
            add(configStatus, java.awt.BorderLayout.EAST)
        }

        val detectButton = JButton(MyBundle.message("settings.detectButton")).apply {
            addActionListener {
                val detected = detectYsortPath()
                if (detected != null) {
                    execField.text = detected
                } else {
                    Messages.showWarningDialog(
                        MyBundle.message("settings.detectNotFound"),
                        MyBundle.message("settings.displayName")
                    )
                }
            }
        }

        val helpLabel = JBLabel(MyBundle.message("settings.placeholderHelp"))

        mainPanel = FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel(MyBundle.message("settings.executable.label")), execRow, 1, false)
            .addComponent(detectButton, 0)
            .addLabeledComponent(JBLabel(MyBundle.message("settings.config.label")), configRow, 1, false)
            .addComponent(helpLabel, 10)
            .addComponentFillVertically(JPanel(), 0)
            .panel

        return mainPanel!!
    }

    override fun isModified(): Boolean {
        val settings = YsortSettings.getInstance()
        return executablePathField?.text != settings.ysortExecutablePath ||
                configPathField?.text != settings.ysortConfigPath
    }

    override fun apply() {
        val settings = YsortSettings.getInstance()
        settings.ysortExecutablePath = executablePathField?.text ?: "ysort"
        settings.ysortConfigPath = configPathField?.text ?: ""
    }

    override fun reset() {
        val settings = YsortSettings.getInstance()
        executablePathField?.text = settings.ysortExecutablePath
        configPathField?.text = settings.ysortConfigPath
    }

    override fun disposeUIResources() {
        mainPanel = null
        executablePathField = null
        configPathField = null
        execStatusLabel = null
        configStatusLabel = null
    }

    private fun updateExecStatus() {
        val path = executablePathField?.text ?: ""
        execStatusLabel?.text = when {
            path.isBlank() -> ""
            resolveExecutable(path) != null -> "\u2705"
            else -> "\u274C"
        }
    }

    private fun updateConfigStatus() {
        val path = configPathField?.text ?: ""
        configStatusLabel?.text = when {
            path.isBlank() -> ""
            File(path).let { it.exists() && it.isFile } -> "\u2705"
            else -> "\u274C"
        }
    }

    private fun resolveExecutable(path: String): String? {
        val file = File(path)
        if (file.isAbsolute || path.contains(File.separator)) {
            return if (file.exists() && file.canExecute()) file.canonicalPath else null
        }
        val pathEnv = EnvironmentUtil.getEnvironmentMap()["PATH"] ?: return null
        return pathEnv.split(File.pathSeparator)
            .asSequence()
            .map { File(it, path) }
            .firstOrNull { it.exists() && it.canExecute() }
            ?.canonicalPath
    }

    private fun detectYsortPath(): String? {
        val pathEnv = EnvironmentUtil.getEnvironmentMap()["PATH"] ?: return null
        return pathEnv.split(File.pathSeparator)
            .asSequence()
            .map { File(it, "ysort") }
            .firstOrNull { it.exists() && it.canExecute() }
            ?.canonicalPath
    }
}
