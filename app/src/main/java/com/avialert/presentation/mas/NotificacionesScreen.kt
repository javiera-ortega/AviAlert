package com.avialert.presentation.mas

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.avialert.device.NotificadorEstados
import com.avialert.domain.model.EstadoGalpon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificacionesScreen(
    onVolver: () -> Unit,
    viewModel: NotificacionesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.actualizarPermiso()
    }

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let { snackbar.showSnackbar(it); viewModel.mensajeMostrado() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notificaciones") },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Recibir notificaciones", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Avisa cuando un galpón cambia de estado. Se revisa al abrir la app y cada 15 minutos, aunque esté cerrada.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Switch(checked = state.activadas, onCheckedChange = viewModel::onActivadasChange)
                }
            }

            if (!state.permisoConcedido) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Las notificaciones están bloqueadas", style = MaterialTheme.typography.titleSmall)
                        Text("Android necesita tu permiso para mostrar avisos de la app.", style = MaterialTheme.typography.bodySmall)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Button(onClick = { permiso.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Permitir notificaciones") }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Colores de las notificaciones", style = MaterialTheme.typography.titleMedium)
                    Leyenda(EstadoGalpon.NORMAL, "Normal", "El galpón volvió a menos de 28 °C")
                    Leyenda(EstadoGalpon.ADVERTENCIA, "Advertencia", "Entre 28 y 31,9 °C: reforzar ventilación")
                    Leyenda(EstadoGalpon.CRITICO, "Crítico", "32 °C o más: actuar de inmediato (con sonido)")
                }
            }

            OutlinedButton(
                onClick = viewModel::enviarPrueba,
                enabled = state.activadas,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Enviar notificaciones de prueba")
            }
        }
    }
}

@Composable
private fun Leyenda(estado: EstadoGalpon, titulo: String, descripcion: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(20.dp)
                .background(Color(NotificadorEstados.colorDe(estado)), CircleShape)
        )
        Spacer(Modifier.size(12.dp))
        Column {
            Text(titulo, style = MaterialTheme.typography.titleSmall)
            Text(descripcion, style = MaterialTheme.typography.bodySmall)
        }
    }
}
