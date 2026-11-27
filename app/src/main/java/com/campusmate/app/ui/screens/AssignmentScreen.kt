package com.campusmate.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.campusmate.app.CampusMateViewModel
import com.campusmate.app.data.AssignmentEntity
import com.campusmate.app.ui.components.AddEditAssignmentDialog
import com.campusmate.app.ui.components.DeleteConfirmationDialog
import com.campusmate.app.ui.theme.CampusSuccess
import com.campusmate.app.ui.theme.CampusWarning

/**
 * MODULE 3: ASSIGNMENT MANAGER
 * Features:
 * - Add/Edit/Delete assignment records
 * - Separate tabs for Pending and Completed assignments
 * - Quick check button to toggle completed status
 * - Clear visual indicators (Orange badge for pending deadline, Green check for completed)
 */
@Composable
fun AssignmentScreen(viewModel: CampusMateViewModel) {
    val allAssignments by viewModel.assignmentList.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0 = Pending, 1 = Completed
    var showAddEditDialog by remember { mutableStateOf(false) }
    var assignmentToEdit by remember { mutableStateOf<AssignmentEntity?>(null) }
    var assignmentToDelete by remember { mutableStateOf<AssignmentEntity?>(null) }

    val pendingList = allAssignments.filter { !it.isCompleted }
    val completedList = allAssignments.filter { it.isCompleted }
    val currentDisplayList = if (selectedTabIndex == 0) pendingList else completedList

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    assignmentToEdit = null
                    showAddEditDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Assignment")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen Header
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
                Text(
                    text = "Assignment Manager",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Track your homework and project deadlines",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Tab Row: Pending vs Completed
            TabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = {
                        Text(
                            text = "Pending (${pendingList.size})",
                            fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Text(
                            text = "Completed (${completedList.size})",
                            fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }

            // Assignments List
            if (currentDisplayList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (selectedTabIndex == 0) Icons.Default.Assignment else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (selectedTabIndex == 0) "No pending assignments!" else "No completed assignments yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (selectedTabIndex == 0) {
                            Text(
                                text = "Tap the + button to add an assignment",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(currentDisplayList, key = { it.id }) { assignment ->
                        AssignmentItemCard(
                            assignment = assignment,
                            onToggleStatus = { viewModel.toggleAssignmentStatus(assignment) },
                            onEdit = {
                                assignmentToEdit = assignment
                                showAddEditDialog = true
                            },
                            onDelete = {
                                assignmentToDelete = assignment
                            }
                        )
                    }
                }
            }
        }
    }

    // Add or Edit Dialog
    if (showAddEditDialog) {
        AddEditAssignmentDialog(
            initialAssignment = assignmentToEdit,
            onDismiss = {
                showAddEditDialog = false
                assignmentToEdit = null
            },
            onSave = { title, subject, desc, deadline ->
                if (assignmentToEdit == null) {
                    viewModel.addAssignment(title, subject, desc, deadline)
                } else {
                    viewModel.updateAssignment(
                        assignmentToEdit!!.copy(
                            title = title,
                            subjectName = subject,
                            description = desc,
                            deadline = deadline
                        )
                    )
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (assignmentToDelete != null) {
        DeleteConfirmationDialog(
            itemName = assignmentToDelete!!.title,
            onDismiss = { assignmentToDelete = null },
            onConfirm = {
                viewModel.deleteAssignment(assignmentToDelete!!)
            }
        )
    }
}

@Composable
fun AssignmentItemCard(
    assignment: AssignmentEntity,
    onToggleStatus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (assignment.isCompleted) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Completion Checkbox
            Checkbox(
                checked = assignment.isCompleted,
                onCheckedChange = { onToggleStatus() },
                colors = CheckboxDefaults.colors(
                    checkedColor = CampusSuccess,
                    uncheckedColor = CampusWarning
                ),
                modifier = Modifier.padding(end = 8.dp)
            )

            // Assignment Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = assignment.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (assignment.isCompleted) TextDecoration.LineThrough else null,
                    color = if (assignment.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )

                if (assignment.subjectName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = assignment.subjectName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (assignment.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = assignment.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Deadline Badge
                if (assignment.deadline.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (assignment.isCompleted) CampusSuccess.copy(alpha = 0.12f) else CampusWarning.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (assignment.isCompleted) Icons.Default.Check else Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = if (assignment.isCompleted) CampusSuccess else CampusWarning,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (assignment.isCompleted) "Completed" else "Due: ${assignment.deadline}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (assignment.isCompleted) CampusSuccess else CampusWarning
                            )
                        }
                    }
                }
            }

            // Edit Button
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Assignment",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Delete Button
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Assignment",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
