package com.avialert.presentation.alertas

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.avialert.domain.model.Alerta
import com.avialert.presentation.components.BarraInferior
import com.avialert.presentation.components.EstadoBadge
import com.avialert.presentation.components.EstadoVacio
import com.avialert.presentation.components.CampoFormulario
import com.avialert.presentation.navigation.Rutas
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AlertasScreen(
    onNavegar: (String) -> Unit,
    viewModel: AlertasViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alertas activas") },
                actions = {
                    // Vuelve a pedir las alertas al microservicio ms-alertas
                    IconButton(onClick = viewModel::refrescar, enabled = !state.sincronizando) {
                        if (state.sincronizando) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                        }
                    }
                }
            )
        },
        bottomBar = { BarraInferior(rutaActual = Rutas.ALERTAS, onNavegar = onNavegar, mostrarAdmin = state.rol.esAdministrador) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        when {
            state.cargando -> Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.alertas.isEmpty() -> EstadoVacio(Icons.Default.CheckCircle, "No hay alertas activas", Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // animateItemPlacement: al confirmar una alerta, las demas se reacomodan con animacion.
                items(state.alertas, key = { it.id }) { alerta ->
                    AlertaItem(
                        alerta = alerta,
                        puedeAtender = state.rol.puedeAtenderAlertas,
                        onConfirmar = { viewModel.abrirConfirmacion(alerta) },
                        modifier = Modifier.animateItemPlacement()
                    )
                }
            }
        }
    }

    state.alertaEnConfirmacion?.let { alerta ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarConfirmacion,
            title = { Text("Confirmar acción") },
            text = {
                Column {
                    Text("${alerta.galponNombre}: ${alerta.mensaje}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    CampoFormulario(
                        valor = state.observacion,
                        onValorChange = viewModel::onObservacionChange,
                        etiqueta = "¿Qué acción realizaste?",
                        iconoInicial = Icons.Default.Edit,
                        error = state.observacionError,
                        lineasMaximas = 3
                    )
                }
            },
            confirmButton = {
                Button(onClick = viewModel::confirmarAccion, enabled = !state.enviando) {
                    Text(if (state.enviando) "Enviando..." else "Confirmar")
                }
            },
            dismissButton = { TextButton(onClick = viewModel::cerrarConfirmacion) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun AlertaItem(alerta: Alerta, puedeAtender: Boolean, onConfirmar: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth().animateContentSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(alerta.galponNombre, style = MaterialTheme.typography.titleMedium)
                EstadoBadge(alerta.severidad)
            }
            Spacer(Modifier.size(4.dp))
            Text(alerta.mensaje, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.size(4.dp))
            Text(formatearFecha(alerta.fechaHora), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.size(8.dp))
            // Solo roles con el permiso ATENDER_ALERTAS (Supervisor, Jefatura, Administrador)
            if (puedeAtender) {
                Button(onClick = onConfirmar, modifier = Modifier.align(Alignment.End)) {
                    Text("Confirmar acción")
                }
            } else {
                Text(
                    "Avisa a tu supervisor para atender esta alerta",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

private fun formatearFecha(epochMillis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL")).format(Date(epochMillis))
