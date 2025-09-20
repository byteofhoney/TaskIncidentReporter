package com.task.incidentreporter.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.task.incidentreporter.data.model.Report
import com.task.incidentreporter.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReportUiState(
    val reports: List<Report> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val reportCreated: Boolean = false
)

class ReportViewModel : ViewModel() {
    private val repository = AppRepository()

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    fun loadUserReports(userId: String) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        repository.getUserReports(userId, onResult = { reports ->
            _uiState.value = _uiState.value.copy(reports = reports, isLoading = false, error = null)
        }, onError = { error ->
            _uiState.value = _uiState.value.copy(isLoading = false, error = error)
        })
    }

    fun loadAllReports() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        repository.getAllReports(onResult = { reports ->
            _uiState.value = _uiState.value.copy(reports = reports, isLoading = false, error = null)
        }, onError = { error ->
            _uiState.value = _uiState.value.copy(isLoading = false, error = error)
        })
    }

    fun createReport(title: String, description: String, imageUri: Uri? = null, reportedBy: String, reportedByName: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val report = Report(title = title, description = description, reportedBy = reportedBy, reportedByName = reportedByName)
            val r = repository.createReport(report)
            r.onSuccess {
                _uiState.value = _uiState.value.copy(isLoading = false, reportCreated = true, error = null)
            }.onFailure { ex ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = ex.message)
            }
        }
    }

    fun updateReport(reportId: String, adminResponse: String, status: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val r = repository.updateReport(reportId, adminResponse, status)
            r.onSuccess {
                _uiState.value = _uiState.value.copy(isLoading = false, error = null)
                loadAllReports()
            }.onFailure { ex ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = ex.message)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearReportCreated() {
        _uiState.value = _uiState.value.copy(reportCreated = false)
    }
}

