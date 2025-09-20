package com.task.incidentreporter.data.model

import com.google.firebase.Timestamp

data class Report(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val status: String = "open", // "open" or "close"
    val reportedBy: String = "",
    val reportedByName: String = "",
    val adminResponse: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)
