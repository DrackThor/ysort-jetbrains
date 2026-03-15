package com.github.drackthor.ysortjetbrains.actions

import com.github.drackthor.ysortjetbrains.MyBundle
import com.github.drackthor.ysortjetbrains.settings.YsortSettings
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import java.io.BufferedReader
import java.io.InputStreamReader

class YsortAction : AnAction() {

    private val log = Logger.getInstance(YsortAction::class.java)

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val files = e.getData(CommonDataKeys.VIRTUAL_FILE_ARRAY)
        val hasYamlFiles = files?.any { isYamlFile(it) } == true
        e.presentation.isEnabledAndVisible = hasYamlFiles
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val files = e.getData(CommonDataKeys.VIRTUAL_FILE_ARRAY) ?: return
        val yamlFiles = files.filter { isYamlFile(it) }
        if (yamlFiles.isEmpty()) return

        ProgressManager.getInstance().run(object : Task.Backgroundable(
            project,
            MyBundle.message("action.progress"),
            true
        ) {
            override fun run(indicator: ProgressIndicator) {
                val total = yamlFiles.size
                for ((index, file) in yamlFiles.withIndex()) {
                    if (indicator.isCanceled) break
                    indicator.fraction = index.toDouble() / total
                    indicator.text = MyBundle.message("action.progressFile", file.name)

                    runYsort(project, file)
                }
                // Refresh files after sorting
                for (file in yamlFiles) {
                    file.refresh(false, false)
                }
            }
        })
    }

    private fun runYsort(project: Project, file: VirtualFile) {
        val settings = YsortSettings.getInstance()
        val executablePath = resolvePlaceholders(settings.ysortExecutablePath, project)
        val configPath = resolvePlaceholders(settings.ysortConfigPath, project)
        val filePath = file.path

        val command = mutableListOf(executablePath, "-i")

        if (configPath.isNotBlank()) {
            command.add("-c")
            command.add(configPath)
        }

        if (isKubernetesManifest(file)) {
            command.add("-k")
        }

        command.add(filePath)

        try {
            log.info("Running ysort: ${command.joinToString(" ")}")
            val processBuilder = ProcessBuilder(command)
            processBuilder.redirectErrorStream(true)
            val process = processBuilder.start()

            val output = BufferedReader(InputStreamReader(process.inputStream)).readText()
            val exitCode = process.waitFor()

            if (exitCode != 0) {
                log.warn("ysort exited with code $exitCode for file ${file.name}: $output")
                com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
                    com.intellij.openapi.ui.Messages.showErrorDialog(
                        project,
                        MyBundle.message("action.error.detail", file.name, output),
                        MyBundle.message("action.error.title")
                    )
                }
            }
        } catch (e: Exception) {
            log.error("Failed to run ysort on ${file.name}", e)
            com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
                com.intellij.openapi.ui.Messages.showErrorDialog(
                    project,
                    MyBundle.message("action.error.execution", e.message ?: "Unknown error"),
                    MyBundle.message("action.error.title")
                )
            }
        }
    }

    private fun resolvePlaceholders(path: String, project: Project): String {
        var resolved = path
        resolved = resolved.replace("\$USER_HOME\$", System.getProperty("user.home"))
        val projectBasePath = project.basePath
        if (projectBasePath != null) {
            resolved = resolved.replace("\$PROJECT_DIR\$", projectBasePath)
        }
        return resolved
    }

    private fun isYamlFile(file: VirtualFile): Boolean {
        if (file.isDirectory) return false
        val ext = file.extension?.lowercase() ?: return false
        return ext == "yml" || ext == "yaml"
    }

    private fun isKubernetesManifest(file: VirtualFile): Boolean {
        return try {
            val content = String(file.contentsToByteArray(), Charsets.UTF_8)
            val hasApiVersion = content.contains(Regex("^apiVersion:", RegexOption.MULTILINE))
            val hasKind = content.contains(Regex("^kind:", RegexOption.MULTILINE))
            hasApiVersion && hasKind
        } catch (_: Exception) {
            false
        }
    }
}
