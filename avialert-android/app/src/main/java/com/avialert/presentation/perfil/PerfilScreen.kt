package com.avialert.presentation.perfil

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.avialert.device.CamaraHelper
import com.avialert.device.GaleriaHelper
import com.avialert.domain.model.Permiso
import com.avialert.presentation.components.Avatar
import com.avialert.presentation.components.BarraInferior
import com.avialert.presentation.components.BotonCarga
import com.avialert.presentation.components.CampoFormulario
import com.avialert.presentation.navigation.Rutas
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    // ---------- Recurso nativo: camara (permiso CAMERA en tiempo de ejecucion) ----------
    var uriPendiente by rememberSaveable { mutableStateOf<Uri?>(null) }
    val lanzadorCamara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        if (exito) uriPendiente?.let { viewModel.onFotoSeleccionada(it.toString()) }
    }
    fun abrirCamara() {
        val uri = CamaraHelper.crearUriFoto(contexto, prefijo = "perfil")
        uriPendiente = uri
        lanzadorCamara.launch(uri)
    }
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) abrirCamara() else viewModel.onPermisoDenegado("cámara")
    }

    // ---------- Recurso nativo: galeria (Photo Picker, no requiere permiso) ----------
    val lanzadorGaleria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                // Copiar el archivo es trabajo de disco: se hace fuera del hilo principal
                val copia = withContext(Dispatchers.IO) {
                    GaleriaHelper.copiarAFotosPrivadas(contexto, uri, prefijo = "perfil")
                }
                if (copia != null) viewModel.onFotoSeleccionada(copia.toString()) else viewModel.onErrorFoto()
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi perfil") }) },
        bottomBar = {
            BarraInferior(
                rutaActual = Rutas.PERFIL,
                onNavegar = onNavegar,
                mostrarAdmin = state.usuario?.rol?.esAdministrador == true
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ---------- Foto ----------
            Avatar(iniciales = state.usuario?.iniciales.orEmpty(), fotoUri = state.fotoUri, tamano = 112.dp)
            Spacer(Modifier.height(8.dp))
            Text(state.usuario?.nombre.orEmpty(), style = MaterialTheme.typography.titleLarge)
            Text(state.usuario?.email.orEmpty(), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = {
                    if (ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        abrirCamara()
                    } else {
                        permisoCamara.launch(Manifest.permission.CAMERA)
                    }
                }) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cámara")
                }
                OutlinedButton(onClick = {
                    lanzadorGaleria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Galería")
                }
            }
            AnimatedVisibility(visible = state.fotoUri != null) {
                TextButton(onClick = viewModel::quitarFoto) { Text("Quitar foto") }
            }

            Spacer(Modifier.height(16.dp))
            TarjetaRol(state)

            // ---------- Datos personales ----------
            Spacer(Modifier.height(24.dp))
            Text(
                "Datos personales", style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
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
                error = state.telefonoError, tipoTeclado = KeyboardType.Phone,
                imeAction = ImeAction.Done, alTerminar = viewModel::guardarPerfil
            )
            Spacer(Modifier.height(8.dp))
            BotonCarga(
                texto = "Guardar cambios", cargando = state.guardando,
                onClick = viewModel::guardarPerfil, habilitado = state.hayCambios
            )

            // ---------- Cambio de contraseña (desplegable animado) ----------
            Spacer(Modifier.height(24.dp))
            SeccionPassword(state, viewModel)

            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = {
                    viewModel.cerrarSesion()
                    onCerrarSesion()
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar sesión")
            }
        }
    }
}

/** Muestra el rol y lo que puede hacer (los permisos que tiene activos). */
@Composable
private fun TarjetaRol(state: PerfilUiState) {
    val rol = state.usuario?.rol ?: return
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Badge, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Rol: ${rol.etiqueta}", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Permiso.entries.forEach { permiso ->
                val tiene = rol.tiene(permiso)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    Icon(
                        if (tiene) Icons.Default.Check else Icons.Default.Lock,
                        contentDescription = if (tiene) "Permitido" else "No permitido",
                        tint = if (tiene) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        permiso.etiqueta,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (tiene) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeccionPassword(state: PerfilUiState, viewModel: PerfilViewModel) {
    // La flecha gira 180° al abrir/cerrar la seccion
    val rotacion by animateFloatAsState(if (state.mostrarCambioPassword) 180f else 0f, label = "flecha")
    OutlinedCard(onClick = viewModel::alternarCambioPassword, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Lock, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Cambiar contraseña", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.rotate(rotacion))
        }
    }
    AnimatedVisibility(
        visible = state.mostrarCambioPassword,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Column(modifier = Modifier.padding(top = 8.dp)) {
            CampoFormulario(
                valor = state.passwordActual, onValorChange = viewModel::onPasswordActualChange,
                etiqueta = "Contraseña actual", iconoInicial = Icons.Default.Lock,
                error = state.passwordActualError, esPassword = true
            )
            CampoFormulario(
                valor = state.passwordNueva, onValorChange = viewModel::onPasswordNuevaChange,
                etiqueta = "Nueva contraseña", iconoInicial = Icons.Default.Lock,
                error = state.passwordNuevaError, esPassword = true
            )
            CampoFormulario(
                valor = state.passwordConfirmacion, onValorChange = viewModel::onPasswordConfirmacionChange,
                etiqueta = "Confirmar nueva contraseña", iconoInicial = Icons.Default.Lock,
                error = state.passwordConfirmacionError, esPassword = true,
                imeAction = ImeAction.Done, alTerminar = viewModel::cambiarPassword
            )
            Spacer(Modifier.height(8.dp))
            BotonCarga("Actualizar contraseña", state.cambiandoPassword, viewModel::cambiarPassword)
        }
    }
}
