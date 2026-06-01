package org.gilistudio.tamee.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.gilistudio.tamee.formatEpochMilliseconds
import org.gilistudio.tamee.model.Project
import org.gilistudio.tamee.model.Task
import org.gilistudio.tamee.model.TaskStatus
import org.gilistudio.tamee.repository.ProjectRepository
import org.gilistudio.tamee.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    projectId: String,
    projectRepository: ProjectRepository,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Observe projects list reactive stream from SQLDelight
    val projects by projectRepository.projectsFlow.collectAsState(initial = emptyList())
    val project = remember(projects, projectId) {
        projects.find { it.id == projectId }
    }

    var newTaskTitle by remember { mutableStateOf("") }
    var isDeletingProject by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBgStart, DarkBgEnd)
                )
            )
            .safeDrawingPadding()
    ) {
        if (project == null) {
            // Loading or not found state
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = BrandPrimary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Loading project...", color = BrandLight)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(scrollState)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Navigation Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onBack,
                        colors = ButtonDefaults.textButtonColors(contentColor = BrandLight)
                    ) {
                        Text("← Dashboard", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (!isDeletingProject) {
                                isDeletingProject = true
                                coroutineScope.launch {
                                    projectRepository.deleteProject(projectId)
                                    onBack()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentyPink.copy(alpha = 0.15f),
                            contentColor = AccentyPink
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Delete Project", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Project Overview Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, shape = RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = project.title,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        if (project.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = project.description,
                                color = BrandLight.copy(alpha = 0.8f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(16.dp))

                        // Dates metadata
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "CREATED",
                                    color = BrandLight.copy(alpha = 0.5f),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = formatEpochMilliseconds(project.dateCreated),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "LAST MODIFIED",
                                    color = BrandLight.copy(alpha = 0.5f),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = formatEpochMilliseconds(project.lastModified),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Tasks Statistics Card
                val totalTasks = project.tasks.size
                val completedTasks = project.tasks.count { it.status == TaskStatus.COMPLETED }
                val progress = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tasks Progress",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = BrandPrimary,
                                trackColor = Color.White.copy(alpha = 0.08f)
                            )
                        }
                        Spacer(modifier = Modifier.width(24.dp))
                        Text(
                            text = "$completedTasks/$totalTasks",
                            color = AccentMint,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Tasks list header
                Text(
                    text = "Project Tasks",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Inline Add Task TextField
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardBg, shape = RoundedCornerShape(16.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        placeholder = { Text("Add a new task...", color = Color.White.copy(alpha = 0.3f), fontSize = 14.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            if (newTaskTitle.isNotBlank()) {
                                coroutineScope.launch {
                                    projectRepository.addTaskToProject(projectId, newTaskTitle.trim())
                                    newTaskTitle = ""
                                }
                            }
                        },
                        enabled = newTaskTitle.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Add", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tasks List
                if (project.tasks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tasks yet. Create one above!",
                            color = BrandLight.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 32.dp)
                    ) {
                        project.tasks.forEach { task ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardBg),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = task.title,
                                            color = if (task.status == TaskStatus.COMPLETED) Color.White.copy(alpha = 0.4f) else Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.width(12.dp))

                                        IconButton(
                                            onClick = {
                                                coroutineScope.launch {
                                                    projectRepository.deleteTask(projectId, task.id)
                                                }
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Text(
                                                text = "✕",
                                                color = AccentyPink.copy(alpha = 0.7f),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Status Toggle Badges Row
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TaskStatus.entries.forEach { status ->
                                            val isSelected = task.status == status
                                            val badgeBg = if (isSelected) {
                                                when (status) {
                                                    TaskStatus.TODO -> Color.White.copy(alpha = 0.15f)
                                                    TaskStatus.IN_PROGRESS -> BrandSecondary.copy(alpha = 0.25f)
                                                    TaskStatus.COMPLETED -> AccentMint.copy(alpha = 0.2f)
                                                }
                                            } else {
                                                Color.White.copy(alpha = 0.03f)
                                            }

                                            val borderBrush = if (isSelected) {
                                                when (status) {
                                                    TaskStatus.TODO -> SolidColor(Color.White.copy(alpha = 0.5f))
                                                    TaskStatus.IN_PROGRESS -> SolidColor(BrandSecondary)
                                                    TaskStatus.COMPLETED -> SolidColor(AccentMint)
                                                }
                                            } else {
                                                SolidColor(Color.White.copy(alpha = 0.05f))
                                            }

                                            val textColor = if (isSelected) {
                                                when (status) {
                                                    TaskStatus.TODO -> Color.White
                                                    TaskStatus.IN_PROGRESS -> BrandLight
                                                    TaskStatus.COMPLETED -> AccentMint
                                                }
                                            } else {
                                                Color.White.copy(alpha = 0.35f)
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(badgeBg)
                                                    .border(1.dp, borderBrush, RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        if (!isSelected) {
                                                            coroutineScope.launch {
                                                                projectRepository.updateTaskStatus(
                                                                    projectId = projectId,
                                                                    taskId = task.id,
                                                                    status = status
                                                                )
                                                            }
                                                        }
                                                    }
                                                    .padding(vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = status.displayName,
                                                    color = textColor,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
