package com.avialert.presentation.galpones

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.avialert.device.CamaraHelper
import com.avialert.presentation.components.CampoFormulario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalponFormScreen(
    onVolver: () -> Unit,
    viewModel: GalponFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val contexto = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.guardado) { if (state.guardado) onVolver() }
    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    // ---------- Recurso nativo 1: camara (permiso en tiempo de ejecucion + TakePicture)
    var uriPendiente by rememberSaveable { mutableStateOf<Uri?>(null) }
    val lanzadorCamara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        if (exito) uriPendiente?.let { viewModel.onFotoCapturada(it.toString()) }
    }
    fun abrirCamara() {
        val uri = CamaraHelper.crearUriFoto(contexto)
        uriPendiente = uri
        lanzadorCamara.launch(uri)
    }
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) abrirCamara() else viewModel.onPermisoDenegado("cámara")
    }

    // ---------- Recurso nativo 2: ubicacion (permiso en tiempo de ejecucion + FusedLocation)
    val permisoUbicacion = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
        if (resultado.values.any { it }) viewModel.obtenerUbicacion() else viewModel.onPermisoDenegado("ubicación")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.esEdicion) "Editar galpón" else "Nuevo galpón") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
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
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            CampoFormulario(
                valor = state.nombre, onValorChange = viewModel::onNombreChange,
                etiqueta = "Nombre del galpón", iconoInicial = Icons.Default.Home, error = state.nombreError
            )
            Spacer(Modifier.height(4.dp))
            CampoFormulario(
                valor = state.granja, onValorChange = viewModel::onGranjaChange,
                etiqueta = "Granja", iconoInicial = Icons.Default.Agriculture, error = state.granjaError,
                imeAction = if (state.esEdicion) ImeAction.Done else ImeAction.Next
            )

            if (!state.esEdicion) {
                Spacer(Modifier.height(4.dp))
                CampoFormulario(
                    valor = state.temperatura, onValorChange = viewModel::onTemperaturaChange,
                    etiqueta = "Temperatura inicial (°C)", iconoInicial = Icons.Default.Thermostat,
                    error = state.temperaturaError, tipoTeclado = KeyboardType.Decimal
                )
                Spacer(Modifier.height(4.dp))
                CampoFormulario(
                    valor = state.humedad, onValorChange = viewModel::onHumedadChange,
                    etiqueta = "Humedad inicial (%)", iconoInicial = Icons.Default.WaterDrop,
                    error = state.humedadError, tipoTeclado = KeyboardType.Decimal, imeAction = ImeAction.Done
                )
            }

            Spacer(Modifier.height(16.dp))
            Text("Foto del galpón", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth().animateContentSize()) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedVisibility(
                        visible = state.fotoUri != null,
                        enter = fadeIn() + scaleIn(initialScale = 0.9f),
                        exit = fadeOut() + scaleOut()
                    ) {
                        AsyncImage(
                            model = state.fotoUri,
                            contentDescription = "Foto del galpón",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.medium)
                        )
                    }
                    if (state.fotoUri == null) {
                        Text("Aún no has tomado una foto", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = {
                        if (ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                            abrirCamara()
                        } else {
                            permisoCamara.launch(Manifest.permission.CAMERA)
                        }
                    }) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(if (state.fotoUri == null) "Tomar foto" else "Cambiar foto")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Ubicación", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth().animateContentSize()) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (state.tieneUbicacion) "Lat ${"%.5f".format(state.latitud)} · Lon ${"%.5f".format(state.longitud)}"
                        else "Sin ubicación registrada",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    state.direccion?.let { direccion ->
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = direccion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            permisoUbicacion.launch(
                                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                            )
                        },
                        enabled = !state.obteniendoUbicacion
                    ) {
                        if (state.obteniendoUbicacion) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.size(8.dp))
                        Text(if (state.tieneUbicacion) "Actualizar ubicación" else "Obtener ubicación actual")
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = viewModel::guardar,
                enabled = !state.guardando,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (state.guardando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(if (state.esEdicion) "Guardar cambios" else "Crear galpón")
                }
            }
        }
    }
}
