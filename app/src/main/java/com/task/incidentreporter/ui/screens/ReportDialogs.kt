package com.task.incidentreporter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.task.incidentreporter.data.model.Report

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportDialog(onDismiss: () -> Unit, onConfirm: (Pair<String, String>) -> Unit, isLoading: Boolean) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("New Report") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title:") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it },label = { Text("Description:") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(title to desc) }, enabled = title.isNotBlank() && desc.isNotBlank() && !isLoading) {
                Text("Send")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ReportDetailDialog(report: Report, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(report.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Description:-"); Text(report.description)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Response:-"); Text(if (report.adminResponse.isNotBlank()) report.adminResponse else "No response yet!")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Status:- ${report.status}")
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        },

    )
}
