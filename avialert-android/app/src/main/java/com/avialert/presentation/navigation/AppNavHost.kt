 package com.avialert.presentation.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.avialert.presentation.alertas.AlertasScreen
import com.avialert.presentation.auth.LoginScreen
import com.avialert.presentation.auth.RegistroScreen
import com.avialert.presentation.galpones.GalponDetailScreen
import com.avialert.presentation.galpones.GalponFormScreen
import com.avialert.presentation.galpones.GalponesListScreen
import com.avialert.presentation.mas.MasOpcionesScreen
import com.avialert.presentation.mas.NotificacionesScreen
import com.avialert.presentation.mas.ReporteScreen

@Composable
fun AppNavHost(navController: NavHostController, destinoInicial: String) {

    fun irATab(ruta: String) {
        navController.navigate(ruta) {
            popUpTo(Rutas.GALPONES) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun cerrarSesion() {
        navController.navigate(Rutas.LOGIN) { popUpTo(0) { inclusive = true } }
    }

    val argumentoGalpon = listOf(navArgument(Rutas.ARG_GALPON_ID) { type = NavType.LongType })

    NavHost(
        navController = navController,
        startDestination = destinoInicial,
        enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 8 } },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { it / 8 } }
    ) {
        composable(Rutas.LOGIN) {
            LoginScreen(
                onLoginExitoso = {
                    navController.navigate(Rutas.GALPONES) { popUpTo(Rutas.LOGIN) { inclusive = true } }
                },
                onIrARegistro = { navController.navigate(Rutas.REGISTRO) }
            )
        }
        composable(Rutas.REGISTRO) {
            RegistroScreen(
                onRegistroExitoso = {
                    navController.navigate(Rutas.GALPONES) { popUpTo(Rutas.LOGIN) { inclusive = true } }
                },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(Rutas.GALPONES) {
            GalponesListScreen(
                onGalponClick = { navController.navigate(Rutas.detalle(it)) },
                onNuevoGalpon = { navController.navigate(Rutas.formulario()) },
                onNavegar = ::irATab,
                onCerrarSesion = ::cerrarSesion
            )
        }
        composable(Rutas.ALERTAS) {
            AlertasScreen(onNavegar = ::irATab)
        }
        composable(Rutas.MAS) {
            MasOpcionesScreen(
                onNavegar = ::irATab,
                onAbrirReporte = { navController.navigate(Rutas.REPORTE) },
                onAbrirNotificaciones = { navController.navigate(Rutas.NOTIFICACIONES) },
                onCerrarSesion = ::cerrarSesion
            )
        }
        composable(Rutas.REPORTE) {
            ReporteScreen(onVolver = { navController.popBackStack() })
        }
        composable(Rutas.NOTIFICACIONES) {
            NotificacionesScreen(onVolver = { navController.popBackStack() })
        }
        composable(Rutas.DETALLE, arguments = argumentoGalpon) {
            GalponDetailScreen(
                onVolver = { navController.popBackStack() },
                onEditar = { navController.navigate(Rutas.formulario(it)) }
            )
        }
        composable(Rutas.FORMULARIO, arguments = argumentoGalpon) {
            GalponFormScreen(onVolver = { navController.popBackStack() })
        }
    }
}
