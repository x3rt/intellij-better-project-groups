package com.x3rt.betterprojectgroups

import com.intellij.ide.ProjectGroup
import com.intellij.ide.RecentProjectManagerState
import com.intellij.ide.RecentProjectsManagerBase
import com.intellij.openapi.actionSystem.ActionWrapperUtil
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.PlatformDataKeys
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.testFramework.ApplicationRule
import com.intellij.testFramework.TestActionEvent
import com.x3rt.betterprojectgroups.actions.AddToGroupActionGroup
import com.x3rt.betterprojectgroups.actions.RemoveFromGroupActionGroup
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class BetterProjectGroupsTest {

    @JvmField
    @Rule
    val applicationRule = ApplicationRule()

    private val selectedProjectPath = "/x3rt/kurva"

    @Before
    fun setUp() {
        resetRecentProjects()
    }

    @After
    fun tearDown() {
        resetRecentProjects()
    }

    @Test
    fun testAddToGroupOffersOnlyGroupsThatDoNotContainSelectedProject() {
        val existingGroup = projectGroup("Client Work", selectedProjectPath)
        val targetGroup = projectGroup("Open Source")
        val manager = recentProjectsManager()
        manager.addGroup(existingGroup)
        manager.addGroup(targetGroup)

        val children = AddToGroupActionGroup().getChildren(selectedProjectEvent())

        assertEquals(listOf("Open Source"), children.map { it.templateText })
    }

    @Test
    fun testAddToGroupActionAddsSelectedProjectToChosenGroup() {
        val targetGroup = projectGroup("Open Source")
        recentProjectsManager().addGroup(targetGroup)

        val action = AddToGroupActionGroup().singleChildForSelectedProject("Open Source")
        ActionWrapperUtil.actionPerformed(TestActionEvent.createTestEvent(), action, action)

        assertEquals(listOf(selectedProjectPath), targetGroup.projects)
    }

    @Test
    fun testRemoveFromGroupOffersOnlyGroupsThatContainSelectedProject() {
        val currentGroup = projectGroup("Client Work", selectedProjectPath)
        val unrelatedGroup = projectGroup("Open Source", "/x3rt/labapi")
        val manager = recentProjectsManager()
        manager.addGroup(currentGroup)
        manager.addGroup(unrelatedGroup)

        val children = RemoveFromGroupActionGroup().getChildren(selectedProjectEvent())

        assertEquals(listOf("Client Work"), children.map { it.templateText })
    }

    @Test
    fun testRemoveFromGroupActionRemovesSelectedProjectFromChosenGroup() {
        val currentGroup = projectGroup("Client Work", selectedProjectPath, "/x3rt/labapi")
        recentProjectsManager().addGroup(currentGroup)

        val action = RemoveFromGroupActionGroup().singleChildForSelectedProject("Client Work")
        ActionWrapperUtil.actionPerformed(TestActionEvent.createTestEvent(), action, action)
        assertEquals(listOf("/x3rt/labapi"), currentGroup.projects)
    }

    @Test
    fun testActionGroupsAreHiddenWhenNoProjectIsSelected() {
        val addEvent = TestActionEvent.createTestEvent()
        val removeEvent = TestActionEvent.createTestEvent()

        AddToGroupActionGroup().update(addEvent)
        RemoveFromGroupActionGroup().update(removeEvent)

        assertFalse(addEvent.presentation.isEnabledAndVisible)
        assertFalse(removeEvent.presentation.isEnabledAndVisible)
    }

    private fun AnAction.singleChildForSelectedProject(expectedText: String): AnAction {
        val child = when (this) {
            is AddToGroupActionGroup -> getChildren(selectedProjectEvent()).single()
            is RemoveFromGroupActionGroup -> getChildren(selectedProjectEvent()).single()
            else -> error("Unexpected action type: ${this::class.qualifiedName}")
        }

        assertEquals(expectedText, child.templateText)
        return child
    }

    private fun selectedProjectEvent(): AnActionEvent {
        val dataContext = SimpleDataContext.getSimpleContext(
            PlatformDataKeys.SELECTED_ITEM,
            selectedProjectPath,
        )
        return TestActionEvent.createTestEvent(dataContext)
    }

    private fun projectGroup(name: String, vararg projectPaths: String): ProjectGroup =
        ProjectGroup(name).also { group ->
            projectPaths.forEach(group::addProject)
        }

    private fun recentProjectsManager(): RecentProjectsManagerBase =
        RecentProjectsManagerBase.getInstanceEx()

    private fun resetRecentProjects() {
        recentProjectsManager().loadState(RecentProjectManagerState())
    }

}
