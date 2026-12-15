package com.avialert.presentation.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.avialert.presentation.components.BotonCarga
import com.avialert.presentation.components.CampoFormulario
import com.avialert.presentation.components.MensajeError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarPasswordScreen(
    onVolver: () -> Unit,
    viewModel: RecuperarPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        // Animacion: cada paso entra deslizandose desde la derecha (avanzar) o la izquierda (volver)
        AnimatedContent(
            targetState = state.paso,
            transitionSpec = {
                val avanza = targetState.ordinal > initialState.ordinal
                val direccion = if (avanza) 1 else -1
                (slideInHorizontally(tween(300)) { it * direccion } + fadeIn(tween(300)))
                    .togetherWith(slideOutHorizontally(tween(300)) { -it * direccion } + fadeOut(tween(200)))
            },
            label = "pasosRecuperacion",
            modifier = Modifier.padding(padding)
        ) { paso ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                when (paso) {
                    PasoRecuperacion.CORREO -> PasoCorreo(state, viewModel)
                    PasoRecuperacion.CODIGO -> PasoCodigo(state, viewModel)
                    PasoRecuperacion.LISTO -> PasoListo(onVolver)
                }
            }
        }
    }
}

@Composable
private fun PasoCorreo(state: RecuperarUiState, viewModel: RecuperarPasswordViewModel) {
    Text("Paso 1 de 2", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(4.dp))
    Text(
        "Ingresa el correo de tu cuenta. Te enviaremos un código de 6 dígitos para crear una nueva contraseña.",
        style = MaterialTheme.typography.bodyMedium
    )
    Spacer(Modifier.height(16.dp))
    CampoFormulario(
        valor = state.email, onValorChange = viewModel::onEmailChange,
        etiqueta = "Correo electrónico", iconoInicial = Icons.Default.Email,
        error = state.emailError, tipoTeclado = KeyboardType.Email,
        imeAction = ImeAction.Done, alTerminar = viewModel::enviarCodigo
    )
    MensajeError(state.errorGeneral)
    Spacer(Modifier.height(16.dp))
    BotonCarga("Enviar código", state.cargando, viewModel::enviarCodigo)
}

@Composable
private fun PasoCodigo(state: RecuperarUiState, viewModel: RecuperarPasswordViewModel) {
    Text("Paso 2 de 2", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(4.dp))
    Text("Revisa tu correo ${state.email} e ingresa el código.", style = MaterialTheme.typography.bodyMedium)

    // Modo demostracion: no hay servidor de correo, el backend devuelve el codigo
    state.codigoDemo?.let { codigo ->
        Spacer(Modifier.height(12.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Email, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Column {
                    Text("Modo demostración (simula el correo)", style = MaterialTheme.typography.labelMedium)
                    Text("Tu código: $codigo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    CampoFormulario(
        valor = state.codigo, onValorChange = viewModel::onCodigoChange,
        etiqueta = "Código de 6 dígitos", iconoInicial = Icons.Default.VpnKey,
        error = state.codigoError, tipoTeclado = KeyboardType.NumberPassword
    )
    Spacer(Modifier.height(4.dp))
    CampoFormulario(
        valor = state.password, onValorChange = viewModel::onPasswordChange,
        etiqueta = "Nueva contraseña", iconoInicial = Icons.Default.Lock,
        error = state.passwordError, esPassword = true
    )
    Spacer(Modifier.height(4.dp))
    CampoFormulario(
        valor = state.confirmacion, onValorChange = viewModel::onConfirmacionChange,
        etiqueta = "Confirmar nueva contraseña", iconoInicial = Icons.Default.Lock,
        error = state.confirmacionError, esPassword = true,
        imeAction = ImeAction.Done, alTerminar = viewModel::restablecer
    )
    MensajeError(state.errorGeneral)
    Spacer(Modifier.height(16.dp))
    BotonCarga("Cambiar contraseña", state.cargando, viewModel::restablecer)
    TextButton(onClick = viewModel::volverACorreo, modifier = Modifier.fillMaxWidth()) {
        Text("Usar otro correo o pedir un código nuevo")
    }
}

@Composable
private fun PasoListo(onVolver: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            Icons.Default.CheckCircle, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text("¡Contraseña actualizada!", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            "Por seguridad se cerraron las sesiones abiertas. Ingresa con tu nueva contraseña.",
            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        BotonCarga("Ir a iniciar sesión", cargando = false, onClick = onVolver)
    }
}
