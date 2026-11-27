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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusmate.app.CampusMateViewModel
import com.campusmate.app.data.AttendanceEntity
import com.campusmate.app.ui.components.AddEditAttendanceDialog
import com.campusmate.app.ui.components.DeleteConfirmationDialog
import com.campusmate.app.ui.theme.CampusError
import com.campusmate.app.ui.theme.CampusSuccess
import java.util.Locale
import kotlin.math.ceil

/**
 * MODULE 5: ATTENDANCE TRACKER
 * Features:
 * - Add/Edit/Delete subject attendance records
 * - Automatically calculates percentage = (Attended / Total) * 100
 * - Color indicator: Green if >= 75%, Red if < 75%
 * - Calculates consecutive classes needed to recover to 75%
 * - Safe margin calculation (how many classes can be missed safely)
 * - Quick one-tap "+ Present" and "+ Absent" buttons
 * - Robust division by zero & input validation handling
 */
@Composable
fun AttendanceScreen(viewModel: CampusMateViewModel) {
    val attendanceList by viewModel.attendanceList.collectAsState()

    var showAddEditDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<AttendanceEntity?>(null) }
    var itemToDelete by remember { mutableStateOf<AttendanceEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    itemToEdit = null
                    showAddEditDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Subject")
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
                    text = "Attendance Tracker",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Maintain your 75% college attendance criteria",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Attendance Subjects List
            if (attendanceList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.HowToReg,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No subjects tracked yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap the + button to add a subject",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(attendanceList, key = { it.id }) { item ->
                        AttendanceItemCard(
                            item = item,
                            onPresent = { viewModel.markPresent(item) },
                            onAbsent = { viewModel.markAbsent(item) },
                            onEdit = {
                                itemToEdit = item
                                showAddEditDialog = true
                            },
                            onDelete = {
                                itemToDelete = item
                            }
                        )
                    }
                }
            }
        }
    }

    // Add or Edit Dialog
    if (showAddEditDialog) {
        AddEditAttendanceDialog(
            initialAttendance = itemToEdit,
            onDismiss = {
                showAddEditDialog = false
                itemToEdit = null
            },
            onSave = { subject, total, attended ->
                if (itemToEdit == null) {
                    viewModel.addAttendance(subject, total, attended)
                } else {
                    viewModel.updateAttendance(
                        itemToEdit!!.copy(
                            subjectName = subject,
                            totalClasses = total,
                            attendedClasses = attended
                        )
                    )
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (itemToDelete != null) {
        DeleteConfirmationDialog(
            itemName = itemToDelete!!.subjectName,
            onDismiss = { itemToDelete = null },
            onConfirm = {
                viewModel.deleteAttendance(itemToDelete!!)
            }
        )
    }
}

@Composable
fun AttendanceItemCard(
    item: AttendanceEntity,
    onPresent: () -> Unit,
    onAbsent: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    // 1. Calculate percentage safely (handles division by zero)
    val percentage = if (item.totalClasses > 0) {
        (item.attendedClasses.toDouble() / item.totalClasses.toDouble()) * 100.0
    } else {
        0.0
    }

    val isSufficient = percentage >= 75.0
    val statusColor = if (item.totalClasses == 0) MaterialTheme.colorScheme.secondary else if (isSufficient) CampusSuccess else CampusError

    // 2. Advice calculations:
    // If below 75%: How many consecutive classes needed?
    // Formula: (attended + x) / (total + x) >= 0.75  =>  x >= 3*total - 4*attended
    val neededConsecutiveClasses = if (item.totalClasses > 0 && !isSufficient) {
        val needed = 3 * item.totalClasses - 4 * item.attendedClasses
        if (needed > 0) needed else 1
    } else {
        0
    }

    // If 75% or above: How many classes can be missed safely?
    // Formula: attended / (total + y) >= 0.75  =>  y <= (4*attended - 3*total) / 3
    val canMissClasses = if (item.totalClasses > 0 && isSufficient) {
        val margin = (4 * item.attendedClasses - 3 * item.totalClasses) / 3
        if (margin > 0) margin else 0
    } else {
        0
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Subject name & Edit / Delete actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.subjectName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Subject",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Subject",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Percentage Badge & Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large circular percentage indicator
                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = String.format(Locale.getDefault(), "%.0f%%", percentage),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = statusColor
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Numbers: Attended / Total
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.attendedClasses} / ${item.totalClasses} Classes",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (item.totalClasses == 0) "No classes conducted yet"
                        else if (isSufficient) "Attendance on track (>= 75%)"
                        else "Attendance low (< 75%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Advice / Recovery banner
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSufficient) CampusSuccess.copy(alpha = 0.08f) else CampusError.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (item.totalClasses == 0) {
                        "Record your classes as they take place."
                    } else if (!isSufficient) {
                        "⚠️ Must attend next $neededConsecutiveClasses consecutive class(es) to reach 75%."
                    } else if (canMissClasses > 0) {
                        "✅ Safe to miss next $canMissClasses class(es) and remain above 75%."
                    } else {
                        "✅ On track at 75%. Don't miss the next class!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Action Buttons (+ Present, + Absent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPresent,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CampusSuccess),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Present (+1)")
                }

                OutlinedButton(
                    onClick = onAbsent,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CampusError),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Absent (+1)")
                }
            }
        }
    }
}
