package com.github.x3rt.betterprojectgroups.actions

import com.github.x3rt.betterprojectgroups.helper.ProjectActionUtil
import com.intellij.ide.RecentProjectsManagerBase
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DefaultActionGroup

class RemoveFromGroupActionGroup : DefaultActionGroup() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val path = ProjectActionUtil.getSelectedProjectPath(e)
        val manager = RecentProjectsManagerBase.getInstanceEx()
        val isInAnyGroup = path != null && manager.groups.any { it.projects.contains(path) }

        e.presentation.isEnabledAndVisible = isInAnyGroup
    }

    override fun getChildren(e: AnActionEvent?): Array<AnAction> {
        val event = e ?: return EMPTY_ARRAY
        val projectPath = ProjectActionUtil.getSelectedProjectPath(event) ?: return EMPTY_ARRAY
        val manager = RecentProjectsManagerBase.getInstanceEx()

        val currentGroups = manager.groups.filter { it.projects.contains(projectPath) }
        if (currentGroups.isEmpty()) return EMPTY_ARRAY

        return currentGroups.map { group ->
            object : AnAction(group.name) {
                override fun actionPerformed(event: AnActionEvent) {
                    group.projects.remove(projectPath)
                    ProjectActionUtil.fireProjectListUpdate()
                }
            }
        }.toTypedArray()
    }
}
