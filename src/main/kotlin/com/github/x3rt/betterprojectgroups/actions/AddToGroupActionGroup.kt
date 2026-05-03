package com.github.x3rt.betterprojectgroups.actions

import com.github.x3rt.betterprojectgroups.helper.ProjectActionUtil
import com.intellij.ide.RecentProjectsManagerBase
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DefaultActionGroup

class AddToGroupActionGroup : DefaultActionGroup() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val path = ProjectActionUtil.getSelectedProjectPath(e)
        e.presentation.isEnabledAndVisible = path != null
    }

    override fun getChildren(e: AnActionEvent?): Array<AnAction> {
        val event = e ?: return EMPTY_ARRAY
        val projectPath = ProjectActionUtil.getSelectedProjectPath(event) ?: return EMPTY_ARRAY
        val manager = RecentProjectsManagerBase.getInstanceEx()

        val availableGroups = manager.groups.filter { !it.projects.contains(projectPath) }
        if (availableGroups.isEmpty()) return EMPTY_ARRAY

        return availableGroups.map { group ->
            object : AnAction(group.name) {
                override fun actionPerformed(event: AnActionEvent) {
                    group.projects.add(projectPath)
                    ProjectActionUtil.fireProjectListUpdate()
                }
            }
        }.toTypedArray()
    }
}