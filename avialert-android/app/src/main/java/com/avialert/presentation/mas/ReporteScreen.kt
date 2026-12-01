package com.avialert.presentation.mas

import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.avialert.device.NotificadorEstados
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.reporte.GeneradorReporte
import com.avialert.domain.reporte.ReporteGalpones
import com.avialert.domain.reporte.ResumenGalpon
import com.avialert.presentation.components.EstadoBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporteScreen(
    onVolver: () -> Unit,
    viewModel: ReporteViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    // Cuando el archivo esta listo se abre el menu "Compartir" de Android
    LaunchedEffect(state.archivoParaCompartir) {
        state.archivoParaCompartir?.let { archivo ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = archivo.mime
                putExtra(Intent.EXTRA_STREAM, archivo.uri)
                putExtra(Intent.EXTRA_SUBJECT, "Reporte de galpones AviAlert")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir ${archivo.nombre}"))
            viewModel.archivoCompartido()
        }
    }
    LaunchedEffect(state.mensaje) {
        state.mensaje?.let { snackbar.showSnackbar(it); viewModel.mensajeMostrado() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reporte de galpones") },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                },
                actions = {
                    IconButton(onClick = viewModel::generar, enabled = !state.cargando) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar reporte")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val reporte = state.reporte
        when {
            state.cargando -> Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("Generando reporte...")
                }
            }
            reporte != null -> LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.sinConexion) {
                    item {
                        Text(
                            "Sin conexión con el servidor: el reporte usa los últimos datos guardados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                item { ResumenPorEstado(reporte) }
                item { ResumenGeneral(reporte) }
                item { BotonesExportar(state.exportando, viewModel::exportarPdf, viewModel::exportarCsv) }
                item { Text("Detalle por galpón", style = MaterialTheme.typography.titleMedium) }
                items(reporte.galpones, key = { it.galpon.id }) { TarjetaResumenGalpon(it) }
            }
            else -> Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay datos para el reporte")
            }
        }
    }
}

/** Tres cuadros del mismo tamano, uno por estado, con su color. */
@Composable
private fun ResumenPorEstado(reporte: ReporteGalpones) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            Triple("Normal", reporte.normales, EstadoGalpon.NORMAL),
            Triple("Advertencia", reporte.advertencias, EstadoGalpon.ADVERTENCIA),
            Triple("Crítico", reporte.criticos, EstadoGalpon.CRITICO)
        ).forEach { (nombre, cantidad, estado) ->
            Card(
                modifier = Modifier.weight(1f).height(88.dp),
                colors = CardDefaults.cardColors(containerColor = Color(NotificadorEstados.colorDe(estado)))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("$cantidad", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(nombre, style = MaterialTheme.typography.labelMedium, color = Color.White, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun ResumenGeneral(reporte: ReporteGalpones) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Resumen general", style = MaterialTheme.typography.titleMedium)
            Fila("Generado", GeneradorReporte.formatearFecha(reporte.generadoEn))
            Fila("Galpones", "${reporte.totalGalpones}")
            Fila("Temperatura promedio actual", "${GeneradorReporte.decimal(reporte.temperaturaPromedioActual)} °C")
            Fila("Mediciones registradas", "${reporte.totalMediciones}")
            Fila("Alertas activas", "${reporte.alertasActivas}")
        }
    }
}

@Composable
private fun BotonesExportar(exportando: Boolean, onPdf: () -> Unit, onCsv: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = onPdf, enabled = !exportando, modifier = Modifier.weight(1f).height(48.dp)) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Exportar PDF")
        }
        OutlinedButton(onClick = onCsv, enabled = !exportando, modifier = Modifier.weight(1f).height(48.dp)) {
            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Excel (CSV)")
        }
    }
    if (exportando) {
        Spacer(Modifier.height(8.dp))
        Text("Creando archivo...", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TarjetaResumenGalpon(r: ResumenGalpon) {
    val g = r.galpon
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(12.dp)
                        .background(Color(NotificadorEstados.colorDe(g.estado)), CircleShape)
                )
                Spacer(Modifier.size(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(g.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(g.granja, style = MaterialTheme.typography.bodySmall)
                }
                EstadoBadge(g.estado)
            }
            HorizontalDivider()
            Fila("Actual", "${GeneradorReporte.decimal(g.temperatura)} °C · ${GeneradorReporte.decimal(g.humedad)} %")
            Fila("Temperatura promedio", "${GeneradorReporte.decimal(r.temperaturaPromedio)} °C")
            Fila("Mínima / máxima", "${GeneradorReporte.decimal(r.temperaturaMinima)} / ${GeneradorReporte.decimal(r.temperaturaMaxima)} °C")
            Fila("Humedad promedio", "${GeneradorReporte.decimal(r.humedadPromedio)} %")
            Fila("Mediciones", "${r.totalMediciones}")
            Fila("Alertas activas", "${r.alertasActivas}")
            g.direccion?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Fila(etiqueta: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.size(12.dp))
        Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, textAlign = TextAlign.End)
    }
}
