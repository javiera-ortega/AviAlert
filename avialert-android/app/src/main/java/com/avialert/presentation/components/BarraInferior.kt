package com.avialert.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.avialert.presentation.navigation.Rutas

/**
 * Navegacion principal. La pestaña "Admin" solo aparece si el rol del usuario tiene el
 * permiso GESTIONAR_USUARIOS (la pantalla igual lo vuelve a comprobar el backend).
 */
@Composable
fun BarraInferior(rutaActual: String, onNavegar: (String) -> Unit, mostrarAdmin: Boolean = false) {
    NavigationBar {
        NavigationBarItem(
            selected = rutaActual == Rutas.GALPONES,
            onClick = { onNavegar(Rutas.GALPONES) },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Galpones") }
        )
        NavigationBarItem(
            selected = rutaActual == Rutas.ALERTAS,
            onClick = { onNavegar(Rutas.ALERTAS) },
            icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
            label = { Text("Alertas") }
        )
        if (mostrarAdmin) {
            NavigationBarItem(
                selected = rutaActual == Rutas.ADMIN,
                onClick = { onNavegar(Rutas.ADMIN) },
                icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                label = { Text("Admin") }
            )
        }
        NavigationBarItem(
            selected = rutaActual == Rutas.MAS,
            onClick = { onNavegar(Rutas.MAS) },
            icon = { Icon(Icons.Default.MoreHoriz, contentDescription = null) },
            label = { Text("Más") }
        )
        NavigationBarItem(
            selected = rutaActual == Rutas.PERFIL,
            onClick = { onNavegar(Rutas.PERFIL) },
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Perfil") }
        )
    }
}
