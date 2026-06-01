package org.gilistudio.tamee.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import org.gilistudio.tamee.db.TameeDatabase
import org.gilistudio.tamee.getCurrentEpochMilliseconds
import org.gilistudio.tamee.model.Project
import org.gilistudio.tamee.model.Task
import org.gilistudio.tamee.model.TaskStatus

class ProjectRepository(
    driver: SqlDriver,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val database = TameeDatabase(driver)
    private val queries = database.tameeDatabaseQueries

    // Combined reactive flow of projects and tasks
    val projectsFlow: Flow<List<Project>> = combine(
        queries.selectAllProjects().asFlow().mapToList(dispatcher),
        queries.selectAllTasks().asFlow().mapToList(dispatcher)
    ) { projectsList, tasksList ->
        val tasksGroupedByProject = tasksList.groupBy { it.projectId }
        projectsList.map { projectEntity ->
            val projectTasks = tasksGroupedByProject[projectEntity.id]?.map { taskEntity ->
                Task(
                    id = taskEntity.id,
                    projectId = taskEntity.projectId,
                    title = taskEntity.title,
                    status = try {
                        TaskStatus.valueOf(taskEntity.status)
                    } catch (e: Exception) {
                        TaskStatus.TODO
                    }
                )
            } ?: emptyList()

            Project(
                id = projectEntity.id,
                title = projectEntity.title,
                description = projectEntity.description,
                dateCreated = projectEntity.dateCreated,
                lastModified = projectEntity.lastModified,
                tasks = projectTasks
            )
        }
    }

    suspend fun createProject(title: String, description: String): String = withContext(dispatcher) {
        val id = generateRandomId()
        val now = getCurrentEpochMilliseconds()
        queries.insertProject(
            id = id,
            title = title,
            description = description,
            dateCreated = now,
            lastModified = now
        )
        id
    }

    suspend fun deleteProject(projectId: String) = withContext(dispatcher) {
        queries.deleteProject(projectId)
    }

    suspend fun addTaskToProject(projectId: String, taskTitle: String) = withContext(dispatcher) {
        val taskId = generateRandomId()
        queries.transaction {
            queries.insertTask(
                id = taskId,
                projectId = projectId,
                title = taskTitle,
                status = TaskStatus.TODO.name
            )
            queries.updateProjectLastModified(
                lastModified = getCurrentEpochMilliseconds(),
                id = projectId
            )
        }
    }

    suspend fun updateTaskStatus(projectId: String, taskId: String, status: TaskStatus) = withContext(dispatcher) {
        queries.transaction {
            queries.updateTaskStatus(status.name, taskId)
            queries.updateProjectLastModified(
                lastModified = getCurrentEpochMilliseconds(),
                id = projectId
            )
        }
    }

    suspend fun deleteTask(projectId: String, taskId: String) = withContext(dispatcher) {
        queries.transaction {
            queries.deleteTask(taskId)
            queries.updateProjectLastModified(
                lastModified = getCurrentEpochMilliseconds(),
                id = projectId
            )
        }
    }

    private fun generateRandomId(): String {
        val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..16).map { chars.random() }.joinToString("")
    }
}
