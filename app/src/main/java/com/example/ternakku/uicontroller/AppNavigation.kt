package com.example.ternakku.uicontroller

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.uicontroller.route.DestinasiNavigasi
import com.example.ternakku.view.*
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel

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

    LaunchedEffect(hewanState.message) {
        hewanState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            hewanViewModel.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = DestinasiNavigasi.LOGIN,
            modifier = Modifier.padding(innerPadding)
        ) {

            // HALAMAN LOGIN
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

            // HALAMAN REGISTER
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

            // HALAMAN DASHBOARD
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
