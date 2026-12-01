package com.avialert.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.avialert.presentation.navigation.Rutas

@Composable
fun BarraInferior(rutaActual: String, onNavegar: (String) -> Unit) {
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
        NavigationBarItem(
            selected = rutaActual == Rutas.MAS,
            onClick = { onNavegar(Rutas.MAS) },
            icon = { Icon(Icons.Default.MoreHoriz, contentDescription = null) },
            label = { Text("Más") }
        )
    }
}
