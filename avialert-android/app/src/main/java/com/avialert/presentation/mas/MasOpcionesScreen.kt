package com.avialert.presentation.mas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.avialert.presentation.components.BarraInferior
import com.avialert.presentation.navigation.Rutas

/**
 * Seccion "Mas opciones": accesos en tarjetas del mismo tamano (grilla 2 x 2),
 * todas parejas y alineadas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasOpcionesScreen(
    onNavegar: (String) -> Unit,
    onAbrirReporte: () -> Unit,
    onAbrirNotificaciones: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: MasOpcionesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Más opciones") }) },
        bottomBar = { BarraInferior(rutaActual = Rutas.MAS, onNavegar = onNavegar, mostrarAdmin = state.rol.esAdministrador) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Usuario conectado
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.size(12.dp))
                    Column {
                        Text(state.nombre.ifBlank { "Usuario" }, style = MaterialTheme.typography.titleMedium)
                        Text("${state.rol.etiqueta} · ${state.email}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaOpcion(
                    icono = Icons.Default.Assessment,
                    titulo = "Reportes",
                    descripcion = "Resumen de galpones, PDF y Excel",
                    onClick = onAbrirReporte,
                    modifier = Modifier.weight(1f)
                )
                TarjetaOpcion(
                    icono = Icons.Default.NotificationsActive,
                    titulo = "Notificaciones",
                    descripcion = "Avisos de colores por estado",
                    onClick = onAbrirNotificaciones,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaOpcion(
                    icono = Icons.Default.Info,
                    titulo = "Acerca de",
                    descripcion = "Versión e información de la app",
                    onClick = viewModel::mostrarAcercaDe,
                    modifier = Modifier.weight(1f)
                )
                TarjetaOpcion(
                    icono = Icons.Default.PowerSettingsNew,
                    titulo = "Cerrar sesión",
                    descripcion = "Salir de tu cuenta",
                    onClick = {
                        viewModel.cerrarSesion()
                        onCerrarSesion()
                    },
                    colorIcono = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (state.mostrandoAcercaDe) {
        AlertDialog(
            onDismissRequest = viewModel::cerrarAcercaDe,
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = { Text("AviAlert 3.0") },
            text = {
                Text(
                    "Monitoreo de temperatura y humedad en galpones avícolas.\n\n" +
                        "App Android (Kotlin + Jetpack Compose) conectada a los microservicios " +
                        "ms-galpones y ms-alertas (Spring Boot + Supabase) y a la API externa Open-Meteo.\n\n" +
                        "DSY1105 · Desarrollo de Aplicaciones Móviles · Duoc UC"
                )
            },
            confirmButton = { TextButton(onClick = viewModel::cerrarAcercaDe) { Text("Cerrar") } }
        )
    }
}

/** Tarjeta de altura fija: todas las opciones quedan del mismo tamano. */
@Composable
private fun TarjetaOpcion(
    icono: ImageVector,
    titulo: String,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colorIcono: Color = MaterialTheme.colorScheme.primary
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(150.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icono, contentDescription = null, tint = colorIcono, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(10.dp))
            Text(titulo, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(
                descripcion,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
