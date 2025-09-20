package com.task.incidentreporter.data.firebase

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.task.incidentreporter.data.model.Report
import com.task.incidentreporter.data.model.User
import kotlinx.coroutines.tasks.await

class FirebaseManager {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    // Authentication
    suspend fun signInWithEmailPassword(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: return Result.failure(Exception("Authentication failed"))

            val userDoc = firestore.collection("users").document(userId).get().await()
            if (userDoc.exists()) {
                val user = userDoc.toObject(User::class.java)?.copy(id = userId)
                    ?: return Result.failure(Exception("User data corrupted"))
                Result.success(user)
            } else {
                Result.failure(Exception("User not found. Please sign up first."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Login failed: ${e.message}"))
        }
    }

    suspend fun createUser(name: String, email: String, password: String, role: String): Result<User> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = authResult.user?.uid ?: return Result.failure(Exception("Failed to create account"))

            val user = User(
                id = userId,
                name = name,
                email = email,
                role = role
            )

            firestore.collection("users").document(userId).set(user).await()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception("Signup failed: ${e.message}"))
        }
    }

    // Reports
    suspend fun createReport(report: Report): Result<String> {
        return try {
            val docRef = firestore.collection("reports").document()
            val reportWithId = report.copy(id = docRef.id, createdAt = Timestamp.now(), updatedAt = Timestamp.now())
            docRef.set(reportWithId).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to create report: ${e.message}"))
        }
    }

    fun getUserReports(userId: String, onResult: (List<Report>) -> Unit, onError: (String) -> Unit) {
        try {
            firestore.collection("reports")
                .whereEqualTo("reportedBy", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        onError("Failed to load reports: ${error.message}")
                        return@addSnapshotListener
                    }
                    val reports = snapshot?.documents?.mapNotNull { doc ->
                        try {
                            doc.toObject(Report::class.java)
                        } catch (e: Exception) {
                            null
                        }
                    } ?: emptyList()
                    onResult(reports)
                }
        } catch (e: Exception) {
            onError("Failed to setup reports listener: ${e.message}")
        }
    }

    fun getAllReports(onResult: (List<Report>) -> Unit, onError: (String) -> Unit) {
        try {
            firestore.collection("reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        onError("Failed to load reports: ${error.message}")
                        return@addSnapshotListener
                    }
                    val reports = snapshot?.documents?.mapNotNull { doc ->
                        try {
                            doc.toObject(Report::class.java)
                        } catch (e: Exception) {
                            null
                        }
                    } ?: emptyList()
                    onResult(reports)
                }
        } catch (e: Exception) {
            onError("Failed to setup reports listener: ${e.message}")
        }
    }

    suspend fun updateReport(reportId: String, adminResponse: String, status: String): Result<Unit> {
        return try {
            firestore.collection("reports").document(reportId)
                .update(
                    mapOf(
                        "adminResponse" to adminResponse,
                        "status" to status,
                        "updatedAt" to Timestamp.now()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to update report: ${e.message}"))
        }
    }

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun signOut() = auth.signOut()
}
