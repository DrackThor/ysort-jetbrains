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

class YsortSettingsConfigurable : Configurable {

    private var mainPanel: JPanel? = null
    private var executablePathField: TextFieldWithBrowseButton? = null
    private var configPathField: TextFieldWithBrowseButton? = null

    override fun getDisplayName(): String = MyBundle.message("settings.displayName")

    override fun createComponent(): JComponent {
        val execField = TextFieldWithBrowseButton().apply {
            addBrowseFolderListener(
                null,
                FileChooserDescriptorFactory.singleFile()
                    .withTitle(MyBundle.message("settings.executable.browseTitle"))
                    .withDescription(MyBundle.message("settings.executable.browseDescription"))
            )
        }
        executablePathField = execField

        val configField = TextFieldWithBrowseButton().apply {
            addBrowseFolderListener(
                null,
                FileChooserDescriptorFactory.singleFile()
                    .withTitle(MyBundle.message("settings.config.browseTitle"))
                    .withDescription(MyBundle.message("settings.config.browseDescription"))
            )
        }
        configPathField = configField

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
            .addLabeledComponent(JBLabel(MyBundle.message("settings.executable.label")), execField, 1, false)
            .addComponent(detectButton, 0)
            .addLabeledComponent(JBLabel(MyBundle.message("settings.config.label")), configField, 1, false)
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
