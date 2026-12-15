package com.avialert.presentation.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.avialert.domain.model.Permiso
import com.avialert.presentation.components.BotonCarga
import com.avialert.presentation.components.CampoFormulario
import com.avialert.presentation.components.MensajeError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RolFormScreen(
    onVolver: () -> Unit,
    viewModel: RolFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.guardado) {
        if (state.guardado) onVolver()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.esNuevo) "Nuevo rol" else "Editar rol") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            CampoFormulario(
                valor = state.nombre, onValorChange = viewModel::onNombreChange,
                etiqueta = "Nombre del rol", iconoInicial = Icons.Default.Security, error = state.nombreError
            )
            if (state.codigoVistaPrevia.isNotEmpty()) {
                Text(
                    "Código: ${state.codigoVistaPrevia}" + if (state.sistema) " · rol del sistema" else "",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                )
            }
            CampoFormulario(
                valor = state.descripcion, onValorChange = viewModel::onDescripcionChange,
                etiqueta = "Descripción (opcional)", iconoInicial = Icons.Default.Description,
                error = state.descripcionError, lineasMaximas = 3
            )

            Spacer(Modifier.height(8.dp))
            Text("Permisos", style = MaterialTheme.typography.titleMedium)
            Text(
                "Elige qué puede hacer este rol en la app",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            Permiso.entries.forEach { permiso ->
                FilaPermiso(
                    permiso = permiso,
                    marcado = permiso in state.permisos,
                    bloqueado = state.permisoBloqueado(permiso),
                    onClick = { viewModel.alternarPermiso(permiso) }
                )
            }
            AnimatedVisibility(
                visible = state.permisosError != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    state.permisosError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                )
            }

            MensajeError(state.errorGeneral)
            Spacer(Modifier.height(16.dp))
            BotonCarga(
                texto = if (state.esNuevo) "Crear rol" else "Guardar cambios",
                cargando = state.guardando,
                onClick = viewModel::guardar
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilaPermiso(permiso: Permiso, marcado: Boolean, bloqueado: Boolean, onClick: () -> Unit) {
    // El fondo cambia de color con animacion al marcar el permiso
    val fondo by animateColorAsState(
        if (marcado) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        label = "fondoPermiso"
    )
    Card(
        onClick = onClick,
        enabled = !bloqueado,
        colors = CardDefaults.cardColors(containerColor = fondo, disabledContainerColor = fondo),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = marcado, onCheckedChange = { onClick() }, enabled = !bloqueado)
            Spacer(Modifier.width(4.dp))
            Column {
                Text(permiso.etiqueta, style = MaterialTheme.typography.titleSmall)
                Text(
                    if (bloqueado) "Obligatorio para el Administrador" else permiso.descripcion,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
