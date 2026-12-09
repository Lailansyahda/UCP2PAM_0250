
package com.example.ternakku.uicontroller

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.uicontroller.route.DestinasiNavigasi
import com.example.ternakku.view.*
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

private val MaroonSnackbar = Color(0xFF762E40)

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val authState by authViewModel.state
    val hewanState by hewanViewModel.state

    val navController = rememberNavController()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // Notifikasi Login dan Register
    LaunchedEffect(authState.message) {
        authState.message?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            authViewModel.clearMessage()
        }
    }

    // Notifikasi Data Hewan
    LaunchedEffect(hewanState.message) {
        hewanState.message?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            hewanViewModel.clearMessage()
        }
    }

    // Navigasi Login dan Dashboard
    LaunchedEffect(authState.loggedIn) {
        val destination = if (authState.loggedIn) {
            DestinasiNavigasi.DASHBOARD
        } else {
            DestinasiNavigasi.LOGIN
        }

        navController.navigate(destination) {
            popUpTo(navController.graph.id) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            ) { snackbarData ->
                Snackbar(
                    snackbarData = snackbarData,
                    containerColor = MaroonSnackbar,
                    contentColor = Color.White,
                    actionColor = Color.White
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = DestinasiNavigasi.LOGIN,
            modifier = Modifier.padding(innerPadding)
        ) {

            // LOGIN
            composable(DestinasiNavigasi.LOGIN) {
                LoginScreen(
                    state = authState,
                    onLogin = { email, password ->
                        authViewModel.login(email, password)
                    },
                    onRegisterClick = {
                        authViewModel.clearMessage()
                        navController.navigate(
                            DestinasiNavigasi.REGISTER
                        )
                    }
                )
            }

            // REGISTER
            composable(DestinasiNavigasi.REGISTER) {
                RegisterScreen(
                    state = authState,
                    onRegister = { username, email, password ->
                        authViewModel.register(
                            username,
                            email,
                            password
                        )
                    },
                    onBack = {
                        authViewModel.clearMessage()
                        navController.popBackStack()
                    }
                )
            }

            // DASHBOARD
            composable(DestinasiNavigasi.DASHBOARD) {
                DashboardScreen(
                    onOpenData = {
                        navController.navigate(
                            DestinasiNavigasi.HEWAN
                        )
                    },
                    onLogout = {
                        authViewModel.logout()
                    }
                )
            }

            // DAFTAR HEWAN
            composable(DestinasiNavigasi.HEWAN) {
                HewanScreen(
                    state = hewanState,
                    onLoad = {
                        hewanViewModel.loadHewan()
                    },
                    onAdd = {
                        navController.navigate("form?id=-1")
                    },
                    onDetail = { id ->
                        navController.navigate("detail/$id")
                    },
                    onDelete = { id ->
                        hewanViewModel.delete(id)
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            // DETAIL HEWAN
            composable(
                route = DestinasiNavigasi.DETAIL,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val id = entry.arguments?.getInt("id") ?: 0

                DetailHewanScreen(
                    state = hewanState,
                    onLoad = {
                        hewanViewModel.loadDetail(id)
                    },
                    onEdit = {
                        navController.navigate("form?id=$id")
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            // FORM TAMBAH DAN EDIT
            composable(
                route = DestinasiNavigasi.FORM,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { entry ->

                val id = entry.arguments?.getInt("id") ?: -1

                val existing = if (id >= 0) {
                    hewanState.selected
                } else {
                    null
                }

                FormHewanScreen(
                    existing = existing,
                    loading = hewanState.loading,
                    onSave = { nama, jenis, tanggal, harga, status ->
                        hewanViewModel.save(
                            id.takeIf { it >= 0 },
                            nama,
                            jenis,
                            tanggal,
                            harga,
                            status
                        )
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
