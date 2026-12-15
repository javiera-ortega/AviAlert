package com.avialert.presentation.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.avialert.presentation.components.BotonCarga
import com.avialert.presentation.components.CampoFormulario
import com.avialert.presentation.components.CampoSelector
import com.avialert.presentation.components.MensajeError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuarioFormScreen(
    onVolver: () -> Unit,
    viewModel: UsuarioFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.guardado) {
        if (state.guardado) onVolver()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.esNuevo) "Nuevo usuario" else "Editar usuario") },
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
                etiqueta = "Nombre completo", iconoInicial = Icons.Default.Person, error = state.nombreError
            )
            CampoFormulario(
                valor = state.email, onValorChange = viewModel::onEmailChange,
                etiqueta = "Correo electrónico", iconoInicial = Icons.Default.Email,
                error = state.emailError, tipoTeclado = KeyboardType.Email
            )
            CampoFormulario(
                valor = state.telefono, onValorChange = viewModel::onTelefonoChange,
                etiqueta = "Teléfono (opcional)", iconoInicial = Icons.Default.Phone,
                error = state.telefonoError, tipoTeclado = KeyboardType.Phone
            )
            CampoSelector(
                seleccion = state.rol, opciones = state.roles, etiquetaDe = { it.etiqueta },
                onSeleccion = viewModel::onRolChange, etiqueta = "Rol",
                iconoInicial = Icons.Default.Badge, error = state.rolError
            )
            // Descripcion del rol elegido, para que el admin sepa que permisos esta dando
            AnimatedVisibility(visible = state.rol != null) {
                val rol = state.rol
                if (rol != null) {
                    Text(
                        "${rol.descripcion.ifBlank { rol.etiqueta }} · ${rol.permisos.size} permiso(s)",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                if (state.esNuevo) "Contraseña inicial" else "Cambiar contraseña (déjala vacía para mantenerla)",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(4.dp))
            CampoFormulario(
                valor = state.password, onValorChange = viewModel::onPasswordChange,
                etiqueta = "Contraseña", iconoInicial = Icons.Default.Lock,
                error = state.passwordError, esPassword = true
            )
            AnimatedVisibility(visible = state.esNuevo || state.password.isNotEmpty()) {
                CampoFormulario(
                    valor = state.confirmacion, onValorChange = viewModel::onConfirmacionChange,
                    etiqueta = "Confirmar contraseña", iconoInicial = Icons.Default.Lock,
                    error = state.confirmacionError, esPassword = true
                )
            }

            Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cuenta activa", style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (state.activo) "Puede iniciar sesión" else "No podrá iniciar sesión",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(checked = state.activo, onCheckedChange = viewModel::onActivoChange)
                }
            }

            MensajeError(state.errorGeneral)
            Spacer(Modifier.height(16.dp))
            BotonCarga(
                texto = if (state.esNuevo) "Crear usuario" else "Guardar cambios",
                cargando = state.guardando,
                onClick = viewModel::guardar
            )
        }
    }
}
