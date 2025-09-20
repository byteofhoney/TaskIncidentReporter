package com.task.incidentreporter.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.task.incidentreporter.data.model.Report
import com.task.incidentreporter.data.model.User

@Composable
fun InternDashboard(
    user: User,
    reports: List<Report>,
    onCreateReport: (String, String) -> Unit,
    onSignOut: () -> Unit,
    isLoading: Boolean,
    error: String?,
    onClearError: () -> Unit = {}
) {
    var showDialog by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Report?>(null) }

    LaunchedEffect(error) {
        if (error != null) {
            kotlinx.coroutines.delay(2500)
            onClearError()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Welcome, ${user.name}", style = MaterialTheme.typography.titleLarge)
            Button(onClick = onSignOut) { Text("Sign Out") }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Text("+ New Report")
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (reports.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No reports yet")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(reports) { r ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { selected = r }) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(r.title, style = MaterialTheme.typography.titleMedium)
                            Text(r.description, style = MaterialTheme.typography.bodyMedium)
                            Text("Status: ${r.status}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        CreateReportDialog(onDismiss = { showDialog = false }, onConfirm = {
            onCreateReport(it.first, it.second)
            showDialog = false
        }, isLoading = isLoading)
    }

    selected?.let { r ->
        ReportDetailDialog(report = r, onDismiss = { selected = null })
    }
}

