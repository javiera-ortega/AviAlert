package com.avialert.presentation.galpones

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.avialert.domain.model.Galpon
import com.avialert.presentation.components.BarraInferior
import com.avialert.presentation.components.EstadoBadge
import com.avialert.presentation.components.EstadoVacio
import com.avialert.presentation.navigation.Rutas

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GalponesListScreen(
    onGalponClick: (Long) -> Unit,
    onNuevoGalpon: () -> Unit,
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: GalponesListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbar.showSnackbar(it)
            viewModel.errorMostrado()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Galpones")
                        Text(
                            "${state.nombreUsuario} · ${state.rol.etiqueta}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
                    // Vuelve a pedir los datos al microservicio ms-galpones
                    IconButton(onClick = viewModel::refrescar, enabled = !state.sincronizando) {
                        if (state.sincronizando) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                        }
                    }
                    IconButton(onClick = {
                        viewModel.cerrarSesion()
                        onCerrarSesion()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        bottomBar = { BarraInferior(rutaActual = Rutas.GALPONES, onNavegar = onNavegar, mostrarAdmin = state.rol.esAdministrador) },
        floatingActionButton = {
            if (state.rol.puedeGestionarGalpones) {
                FloatingActionButton(onClick = onNuevoGalpon) {
                    Icon(Icons.Default.Add, contentDescription = "Nuevo galpón")
                }
            }
        }
    ) { padding ->
        when {
            state.cargando || (state.sincronizando && state.galpones.isEmpty()) -> Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.galpones.isEmpty() -> EstadoVacio(Icons.Default.Home, "Aún no hay galpones registrados", Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                item { ResumenEstados(state) }
                items(state.galpones, key = { it.id }) { galpon ->
                    GalponItem(
                        galpon = galpon,
                        onClick = { onGalponClick(galpon.id) },
                        modifier = Modifier.animateItemPlacement()
                    )
                }
            }
        }
    }
}

@Composable
private fun ResumenEstados(state: GalponesListState) {
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Contador("Normal", state.normales, MaterialTheme.colorScheme.primary)
            Contador("Advertencia", state.advertencias, MaterialTheme.colorScheme.tertiary)
            Contador("Crítico", state.criticos, MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun Contador(etiqueta: String, cantidad: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(cantidad.toString(), style = MaterialTheme.typography.headlineMedium, color = color)
        Text(etiqueta, style = MaterialTheme.typography.labelMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GalponItem(galpon: Galpon, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth().animateContentSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(galpon.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(galpon.granja, style = MaterialTheme.typography.bodySmall)

                }
                EstadoBadge(estado = galpon.estado)
            }
            Spacer(Modifier.size(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Thermostat, contentDescription = "Temperatura", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("${"%.1f".format(galpon.temperatura)} °C", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(24.dp))
                Icon(Icons.Default.WaterDrop, contentDescription = "Humedad", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("${"%.0f".format(galpon.humedad)} %", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
