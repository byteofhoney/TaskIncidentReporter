package com.task.incidentreporter.data.repository

import com.task.incidentreporter.data.firebase.FirebaseManager
import com.task.incidentreporter.data.model.Report
import com.task.incidentreporter.data.model.User

class AppRepository {
    private val firebaseManager = FirebaseManager()

    suspend fun signIn(email: String, password: String) =
        firebaseManager.signInWithEmailPassword(email, password)

    suspend fun signUp(name: String, email: String, password: String, role: String) =
        firebaseManager.createUser(name, email, password, role)

    suspend fun createReport(report: Report) =
        firebaseManager.createReport(report)

    fun getUserReports(
        userId: String,
        onResult: (List<Report>) -> Unit,
        onError: (String) -> Unit
    ) = firebaseManager.getUserReports(userId, onResult, onError)

    fun getAllReports(
        onResult: (List<Report>) -> Unit,
        onError: (String) -> Unit
    ) = firebaseManager.getAllReports(onResult, onError)

    suspend fun updateReport(reportId: String, adminResponse: String, status: String) =
        firebaseManager.updateReport(reportId, adminResponse, status)

    fun getCurrentUserId() = firebaseManager.getCurrentUserId()

    fun signOut() = firebaseManager.signOut()
}
