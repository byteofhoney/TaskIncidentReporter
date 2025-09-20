package com.task.incidentreporter.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.task.incidentreporter.ui.screens.AdminDashboard
import com.task.incidentreporter.ui.screens.InternDashboard
import com.task.incidentreporter.ui.screens.LoginScreen
import com.task.incidentreporter.ui.screens.WelcomeScreen
import com.task.incidentreporter.ui.viewmodel.AuthViewModel
import com.task.incidentreporter.ui.viewmodel.ReportViewModel

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    reportViewModel: ReportViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()
    val reportState by reportViewModel.uiState.collectAsState()

    var selectedRole by remember { mutableStateOf("") }

    // Auto-navigate when authentication state changes
    LaunchedEffect(authState.isAuthenticated) {
        if (authState.isAuthenticated) {
            val destination = if (authState.user?.role == "admin") "admin_dashboard" else "intern_dashboard"
            navController.navigate(destination) {
                popUpTo("welcome") { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") {
            WelcomeScreen(
                onRoleSelected = { role ->
                    selectedRole = role
                    navController.navigate("login")
                }
            )
        }

        composable("login") {
            LoginScreen(
                selectedRole = selectedRole,
                onLogin = { name, email, password ->
                    // Always create user with selected role from welcome screen
                    authViewModel.signUp(name, email, password, selectedRole)
                },
                isLoading = authState.isLoading,
                error = authState.error,
                onClearError = { authViewModel.clearError() },
                onBack = {
                    navController.popBackStack()
                    selectedRole = ""
                }
            )
        }

        composable("intern_dashboard") {
            authState.user?.let { user ->
                LaunchedEffect(user.id) {
                    reportViewModel.loadUserReports(user.id)
                }

                InternDashboard(
                    user = user,
                    reports = reportState.reports,
                    onCreateReport = { title, description ->
                        reportViewModel.createReport(title, description, null, user.id, user.name)
                    },
                    onSignOut = {
                        authViewModel.signOut()
                        navController.navigate("welcome") {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    isLoading = reportState.isLoading,
                    error = reportState.error,
                    onClearError = { reportViewModel.clearError() }
                )
            }
        }

        composable("admin_dashboard") {
            authState.user?.let { user ->
                LaunchedEffect(user.id) {
                    reportViewModel.loadAllReports()
                }

                AdminDashboard(
                    user = user,
                    reports = reportState.reports,
                    onUpdateReport = { reportId, response, status ->
                        reportViewModel.updateReport(reportId, response, status)
                    },
                    onSignOut = {
                        authViewModel.signOut()
                        navController.navigate("welcome") {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    error = reportState.error,
                    onClearError = { reportViewModel.clearError() }
                )
            }
        }
    }
}
