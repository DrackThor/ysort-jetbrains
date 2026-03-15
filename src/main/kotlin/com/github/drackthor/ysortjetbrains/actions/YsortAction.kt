package com.github.drackthor.ysortjetbrains.actions

import com.github.drackthor.ysortjetbrains.MyBundle
import com.github.drackthor.ysortjetbrains.settings.YsortSettings
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PathMacroManager
import com.intellij.openapi.diagnostic.Logger
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.util.EnvironmentUtil
import java.io.BufferedReader
import java.io.File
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
                var successCount = 0
                for ((index, file) in yamlFiles.withIndex()) {
                    if (indicator.isCanceled) break
                    indicator.fraction = index.toDouble() / total
                    indicator.text = MyBundle.message("action.progressFile", file.name)

                    if (runYsort(project, file)) {
                        successCount++
                    }
                }
                // Refresh files after sorting
                for (file in yamlFiles) {
                    file.refresh(false, false)
                }
                if (successCount > 0) {
                    val message = if (successCount == 1) {
                        MyBundle.message("action.success.single", yamlFiles.first().name)
                    } else {
                        MyBundle.message("action.success.multiple", successCount)
                    }
                    NotificationGroupManager.getInstance()
                        .getNotificationGroup("ysort")
                        .createNotification(message, NotificationType.INFORMATION)
                        .notify(project)
                }
            }
        })
    }

    private fun runYsort(project: Project, file: VirtualFile): Boolean {
        val settings = YsortSettings.getInstance()
        val macroManager = PathMacroManager.getInstance(project)
        val executablePath = macroManager.expandPath(settings.ysortExecutablePath)
        val configPath = macroManager.expandPath(settings.ysortConfigPath)
        val filePath = file.path

        val resolvedExecutable = resolveExecutable(executablePath)
        if (resolvedExecutable == null) {
            log.warn("ysort executable not found: $executablePath")
            ApplicationManager.getApplication().invokeLater {
                Messages.showErrorDialog(
                    project,
                    MyBundle.message("action.error.notFound", executablePath),
                    MyBundle.message("action.error.title")
                )
            }
            return false
        }

        val command = mutableListOf(resolvedExecutable, "-i")

        if (configPath.isNotBlank()) {
            command.add("-c")
            command.add(configPath)
        }

        if (isKubernetesManifest(file)) {
            command.add("-k")
        }

        command.add(filePath)

        return try {
            log.info("Running ysort: ${command.joinToString(" ")}")
            val processBuilder = ProcessBuilder(command)
            processBuilder.redirectErrorStream(true)
            val process = processBuilder.start()

            val output = BufferedReader(InputStreamReader(process.inputStream)).readText()
            val exitCode = process.waitFor()

            if (exitCode != 0) {
                log.warn("ysort exited with code $exitCode for file ${file.name}: $output")
                ApplicationManager.getApplication().invokeLater {
                    Messages.showErrorDialog(
                        project,
                        MyBundle.message("action.error.detail", file.name, output),
                        MyBundle.message("action.error.title")
                    )
                }
                false
            } else {
                true
            }
        } catch (e: Exception) {
            log.error("Failed to run ysort on ${file.name}", e)
            ApplicationManager.getApplication().invokeLater {
                Messages.showErrorDialog(
                    project,
                    MyBundle.message("action.error.execution", e.message ?: "Unknown error"),
                    MyBundle.message("action.error.title")
                )
            }
            false
        }
    }

    private fun resolveExecutable(path: String): String? {
        val file = File(path)
        // Absolute or relative path — check directly
        if (file.isAbsolute || path.contains(File.separator)) {
            return if (file.exists() && file.canExecute()) file.canonicalPath else null
        }
        // Bare name — search PATH (use EnvironmentUtil to get the user's shell PATH, not the IDE's minimal process env)
        val pathEnv = EnvironmentUtil.getEnvironmentMap()["PATH"] ?: return null
        return pathEnv.split(File.pathSeparator)
            .asSequence()
            .map { File(it, path) }
            .firstOrNull { it.exists() && it.canExecute() }
            ?.canonicalPath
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
