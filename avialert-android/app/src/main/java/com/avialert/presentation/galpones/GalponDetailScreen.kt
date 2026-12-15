package com.avialert.presentation.galpones

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.avialert.domain.model.DescripcionClima
import com.avialert.domain.model.Galpon
import com.avialert.domain.model.Medicion
import com.avialert.presentation.components.CampoFormulario
import com.avialert.presentation.components.EstadoBadge
import com.avialert.presentation.components.colorDeEstado
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GalponDetailScreen(
    onVolver: () -> Unit,
    onEditar: (Long) -> Unit,
    viewModel: GalponDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }
    LaunchedEffect(state.eliminado) { if (state.eliminado) onVolver() }
    // Al registrar una medicion se pliega el formulario con animacion.
    LaunchedEffect(state.medicionRegistrada) {
        if (state.medicionRegistrada) {
            mostrarFormulario = false
            viewModel.medicionConfirmada()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.galpon?.nombre ?: "Detalle") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    val galpon = state.galpon
                    // Cada accion depende de un permiso distinto del rol
                    if (galpon != null && state.rol.puedeGestionarGalpones) {
                        IconButton(onClick = { onEditar(galpon.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar galpón")
                        }
                    }
                    if (galpon != null && state.rol.puedeEliminarGalpones) {
                        IconButton(onClick = viewModel::pedirEliminacion, enabled = !state.eliminando) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar galpón")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val galpon = state.galpon
        if (galpon == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { FotoGalpon(galpon) }
                item { ResumenGalpon(galpon) }
                item { ClimaExterior(state, onReintentar = { viewModel.cargarClima() }) }
                item {
                    Column(modifier = Modifier.animateContentSize()) {
                        // Solo roles con el permiso REGISTRAR_MEDICIONES
                        OutlinedButton(
                            onClick = { mostrarFormulario = !mostrarFormulario },
                            enabled = state.rol.puedeRegistrarMediciones,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                if (mostrarFormulario) Icons.Default.Close else Icons.Default.Add,
                                contentDescription = null, modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                when {
                                    !state.rol.puedeRegistrarMediciones -> "Tu rol no registra mediciones"
                                    mostrarFormulario -> "Cancelar"
                                    else -> "Registrar medición"
                                }
                            )
                        }
                        AnimatedVisibility(
                            visible = mostrarFormulario,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    CampoFormulario(
                                        valor = state.temperatura, onValorChange = viewModel::onTemperaturaChange,
                                        etiqueta = "Temperatura (°C)", iconoInicial = Icons.Default.Thermostat,
                                        error = state.temperaturaError, tipoTeclado = KeyboardType.Decimal
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    CampoFormulario(
                                        valor = state.humedad, onValorChange = viewModel::onHumedadChange,
                                        etiqueta = "Humedad (%)", iconoInicial = Icons.Default.WaterDrop,
                                        error = state.humedadError, tipoTeclado = KeyboardType.Decimal,
                                        imeAction = ImeAction.Done, alTerminar = viewModel::registrarMedicion
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = viewModel::registrarMedicion,
                                        enabled = !state.guardando,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (state.guardando) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp), strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        } else {
                                            Text("Guardar medición")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Text("Historial de mediciones", style = MaterialTheme.typography.titleMedium) }
                if (state.historial.isEmpty()) {
                    item { Text("Sin mediciones registradas", style = MaterialTheme.typography.bodySmall) }
                }
                items(state.historial, key = { it.id }) { medicion ->
                    HistorialItem(medicion, modifier = Modifier.animateItemPlacement())
                }
            }
        }
    }

    if (state.confirmandoEliminacion) {
        AlertDialog(
            onDismissRequest = viewModel::cancelarEliminacion,
            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
            title = { Text("Eliminar galpón") },
            text = { Text("Se eliminará ${state.galpon?.nombre ?: "el galpón"} junto con sus mediciones y alertas. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = viewModel::eliminar) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = viewModel::cancelarEliminacion) { Text("Cancelar") } }
        )
    }
}

/** Tarjeta con los datos de la API externa Open-Meteo (separada de los datos del microservicio). */
@Composable
private fun ClimaExterior(state: GalponDetailState, onReintentar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().animateContentSize()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Cloud, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Clima exterior", style = MaterialTheme.typography.titleMedium)
            }
            val clima = state.clima
            when {
                state.cargandoClima -> CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                clima != null -> {
                    Text(clima.descripcion, style = MaterialTheme.typography.bodyLarge)
                    FilaDato(Icons.Default.Thermostat, "Temperatura", "${"%.1f".format(clima.temperatura)} °C", MaterialTheme.colorScheme.onSurface)
                    FilaDato(Icons.Default.WaterDrop, "Humedad", "${"%.0f".format(clima.humedad)} %", MaterialTheme.colorScheme.onSurface)
                    FilaDato(Icons.Default.Air, "Viento", "${"%.1f".format(clima.viento)} km/h", MaterialTheme.colorScheme.onSurface)
                    Text(
                        DescripcionClima.recomendacion(clima.temperatura),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        if (state.climaUbicacionPorDefecto) "Fuente: Open-Meteo · ubicación por defecto (Melipilla)"
                        else "Fuente: Open-Meteo · ubicación del galpón",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(state.climaError ?: "Sin datos de clima", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = onReintentar) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reintentar")
                    }
                }
            }
        }
    }
}

@Composable
private fun FotoGalpon(galpon: Galpon) {
    val forma = MaterialTheme.shapes.medium
    if (galpon.fotoUri != null) {
        AsyncImage(
            model = galpon.fotoUri,
            contentDescription = "Foto de ${galpon.nombre}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(180.dp).clip(forma)
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth().height(120.dp).clip(forma)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
                Text("Sin foto", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
private fun ResumenGalpon(galpon: Galpon) {
    Card(modifier = Modifier.fillMaxWidth().animateContentSize()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(galpon.granja, style = MaterialTheme.typography.titleMedium)
                EstadoBadge(galpon.estado)
            }
            FilaDato(Icons.Default.Thermostat, "Temperatura", "${"%.1f".format(galpon.temperatura)} °C", colorDeEstado(galpon.estado))
            FilaDato(Icons.Default.WaterDrop, "Humedad", "${"%.0f".format(galpon.humedad)} %", MaterialTheme.colorScheme.onSurface)
            FilaDato(
                Icons.Default.LocationOn, "Ubicación",
                if (galpon.latitud != null && galpon.longitud != null) "${"%.4f".format(galpon.latitud)}, ${"%.4f".format(galpon.longitud)}" else "No registrada",
                MaterialTheme.colorScheme.onSurface
            )
            galpon.direccion?.let { direccion ->
                Text(
                    direccion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "Actualizado: ${formatearFecha(galpon.ultimaActualizacion)}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun FilaDato(icono: ImageVector, etiqueta: String, valor: String, colorValor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(etiqueta, style = MaterialTheme.typography.bodyMedium)
        }
        Text(valor, style = MaterialTheme.typography.bodyMedium, color = colorValor)
    }
}

@Composable
private fun HistorialItem(medicion: Medicion, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatearFecha(medicion.fechaHora), style = MaterialTheme.typography.bodySmall)
            Text(
                "${"%.1f".format(medicion.temperatura)} °C · ${"%.0f".format(medicion.humedad)} %",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun formatearFecha(epochMillis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL")).format(Date(epochMillis))
