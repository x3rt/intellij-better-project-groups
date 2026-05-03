package com.github.x3rt.betterprojectgroups.actions

import com.intellij.ide.RecentProjectsManager
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DataKey
import com.intellij.openapi.actionSystem.PlatformDataKeys
import com.intellij.openapi.application.ApplicationManager

object ProjectActionUtil {
    private val RECENT_PROJECT_KEY = DataKey.create<Any>("RECENT_PROJECT_SELECTED_ITEM")

    /**
     * Extracts the project path from the Welcome Screen's selection.
     */
    fun getSelectedProjectPath(e: AnActionEvent): String? {
        val item = e.getData(RECENT_PROJECT_KEY) ?: e.getData(PlatformDataKeys.SELECTED_ITEM) ?: return null

        return when {
            item is String -> item
            item.javaClass.simpleName == "RecentProjectItem" -> {
                runCatching {
                    val method = item.javaClass.getMethod("getProjectPath")
                    method.invoke(item)?.toString()
                }.getOrElse {
                    runCatching {
                        val field = item.javaClass.getDeclaredField("projectPath")
                        field.isAccessible = true
                        field.get(item)?.toString()
                    }.getOrNull()
                }
            }
            else -> null
        }
    }

    /**
     * Signals the IDE that recent project data has changed, forcing a UI refresh.
     */
    fun fireProjectListUpdate() {
        ApplicationManager.getApplication().invokeLater {
            ApplicationManager.getApplication().messageBus
                .syncPublisher(RecentProjectsManager.RECENT_PROJECTS_CHANGE_TOPIC)
                .change()
        }
    }
}