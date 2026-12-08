package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TaskCategory
import com.example.data.model.TaskItem
import com.example.data.model.TaskPriority
import com.example.ui.theme.PawFocusTheme

@Composable
fun TasksScreen(
    tasks: List<TaskItem>,
    selectedTaskId: Long,
    onAddTask: (String, String, TaskPriority, TaskCategory, Int) -> Unit,
    onUpdateTask: (TaskItem, String, String, TaskPriority, TaskCategory, Int) -> Unit,
    onToggleCompleted: (TaskItem) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onFocusTask: (TaskItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = PawFocusTheme.colors
    var showCompletedTab by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val pending = tasks.filter { !it.completed }
    val completed = tasks.filter { it.completed }
    val displayed = if (showCompletedTab) completed else pending

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(extended.canvasTop, extended.canvasBottom)
                )
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Study Journal",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${pending.size} to study · ${completed.size} finished",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    color = extended.butterYellowSoft,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.6.dp, extended.outline),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = "Study Journal",
                            tint = extended.outline,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pending / Completed Pastel Notebook Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = if (!showCompletedTab) extended.dustyPinkSoft else extended.cardIvory,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(if (!showCompletedTab) 2.dp else 1.4.dp, extended.outline),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable { showCompletedTab = false }
                        .testTag("tasks_pending_tab"),
                ) {
                    Text(
                        text = "To Study (${pending.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
                    )
                }
                Surface(
                    color = if (showCompletedTab) extended.sageMintSoft else extended.cardIvory,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(if (showCompletedTab) 2.dp else 1.4.dp, extended.outline),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable { showCompletedTab = true }
                        .testTag("tasks_completed_tab"),
                ) {
                    Text(
                        text = "Done (${completed.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (displayed.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        color = extended.cardIvory,
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.8.dp, extended.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                color = extended.dustyPinkSoft,
                                shape = CircleShape,
                                border = BorderStroke(1.8.dp, extended.outline),
                                modifier = Modifier.size(64.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Pets,
                                        contentDescription = null,
                                        tint = extended.outline,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                            }
                            Text(
                                text = if (showCompletedTab) "No finished tasks yet" else stringResource(R.string.tasks_empty_title),
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = if (showCompletedTab) "Check off a study task to collect stars in your journal!" else stringResource(R.string.tasks_empty_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 90.dp),
                ) {
                    items(displayed, key = { it.id }) { task ->
                        TaskJournalCard(
                            task = task,
                            isFocused = task.id == selectedTaskId,
                            onToggleCompleted = { onToggleCompleted(task) },
                            onEdit = { editingTask = task },
                            onDelete = { onDeleteTask(task.id) },
                            onFocus = { onFocusTask(task) },
                        )
                    }
                }
            }
        }

        Surface(
            color = extended.dustyPink,
            shape = CircleShape,
            border = BorderStroke(2.dp, extended.outline),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        ) {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = extended.dustyPink,
                contentColor = MaterialTheme.colorScheme.onSurface,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp),
                shape = CircleShape,
                modifier = Modifier.testTag("add_task_fab"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add study task",
                )
            }
        }
    }

    if (showCreateDialog) {
        TaskEditorDialog(
            existing = null,
            onDismiss = { showCreateDialog = false },
            onSave = { title, notes, priority, category, estimate ->
                onAddTask(title, notes, priority, category, estimate)
                showCreateDialog = false
            },
        )
    }

    val currentEdit = editingTask
    if (currentEdit != null) {
        TaskEditorDialog(
            existing = currentEdit,
            onDismiss = { editingTask = null },
            onSave = { title, notes, priority, category, estimate ->
                onUpdateTask(currentEdit, title, notes, priority, category, estimate)
                editingTask = null
            },
        )
    }
}

@Composable
private fun TaskJournalCard(
    task: TaskItem,
    isFocused: Boolean,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onFocus: () -> Unit,
) {
    val extended = PawFocusTheme.colors
    val priorityBg = when (task.priority) {
        TaskPriority.HIGH -> extended.dustyPinkSoft
        TaskPriority.MEDIUM -> extended.butterYellowSoft
        TaskPriority.LOW -> extended.sageMintSoft
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isFocused && !task.completed) extended.peachSoft else extended.cardIvory,
        border = BorderStroke(if (isFocused && !task.completed) 2.2.dp else 1.6.dp, extended.outline),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (task.completed) 0.78f else 1f)
            .testTag("task_card_${task.id}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onToggleCompleted,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("task_toggle_${task.id}"),
                ) {
                    Icon(
                        imageVector = if (task.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (task.completed) "Mark incomplete" else "Mark complete",
                        tint = if (task.completed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    AnimatedVisibility(visible = task.notes.isNotBlank()) {
                        Text(
                            text = task.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            color = priorityBg,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, extended.outline),
                        ) {
                            Text(
                                text = task.priority.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            color = extended.lavenderSoft,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, extended.outline),
                        ) {
                            Text(
                                text = task.category.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Text(
                            text = "${task.completedPomodoros}/${task.estimatedPomodoros} poms",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!task.completed) {
                    OutlinedButton(
                        onClick = onFocus,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.4.dp, extended.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isFocused) extended.dustyPink else extended.butterYellowSoft,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("task_focus_${task.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isFocused) "Paired" else "Pair",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("task_edit_${task.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit task",
                        tint = extended.outline,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("task_delete_${task.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete task",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskEditorDialog(
    existing: TaskItem?,
    onDismiss: () -> Unit,
    onSave: (String, String, TaskPriority, TaskCategory, Int) -> Unit,
) {
    val extended = PawFocusTheme.colors
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var priority by remember { mutableStateOf(existing?.priority ?: TaskPriority.MEDIUM) }
    var category by remember { mutableStateOf(existing?.category ?: TaskCategory.STUDY) }
    var estimated by remember { mutableIntStateOf(existing?.estimatedPomodoros ?: 2) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extended.cardIvory,
        title = {
            Text(
                text = if (existing == null) "New Study Note" else "Edit Study Note",
                style = MaterialTheme.typography.headlineMedium,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("Task title") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input"),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 400) notes = it },
                    label = { Text("Notes (optional)") },
                    maxLines = 3,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Priority", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TaskPriority.entries.forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = extended.dustyPinkSoft,
                                ),
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TaskCategory.entries) { c ->
                            FilterChip(
                                selected = category == c,
                                onClick = { category = c },
                                label = { Text(c.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = extended.peachSoft,
                                ),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Estimated Poms", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (estimated > 1) estimated-- },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease pomodoros")
                        }
                        Text(
                            text = "$estimated",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        IconButton(
                            onClick = { if (estimated < 20) estimated++ },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase pomodoros")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, notes, priority, category, estimated) },
                enabled = title.trim().isNotEmpty(),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.6.dp, extended.outline),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extended.dustyPink,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier.testTag("save_task_button"),
            ) {
                Text(if (existing == null) "Add Task" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
