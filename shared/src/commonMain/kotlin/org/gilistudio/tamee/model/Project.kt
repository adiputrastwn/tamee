package org.gilistudio.tamee.model

import kotlinx.serialization.Serializable

@Serializable
enum class TaskStatus(val displayName: String) {
    TODO("Todo"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed")
}

@Serializable
data class Task(
    val id: String,
    val projectId: String,
    val title: String,
    val status: TaskStatus = TaskStatus.TODO
)

@Serializable
data class Project(
    val id: String,
    val title: String,
    val description: String,
    val dateCreated: Long,
    val lastModified: Long,
    val tasks: List<Task> = emptyList()
)
