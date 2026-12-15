package com.avialert.presentation.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario
import com.avialert.presentation.components.Avatar
import com.avialert.presentation.components.BarraInferior
import com.avialert.presentation.components.EstadoVacio
import com.avialert.presentation.navigation.Rutas

/** Panel de administracion: solo visible para roles con el permiso GESTIONAR_USUARIOS. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onNavegar: (String) -> Unit,
    onEditarUsuario: (Long) -> Unit,
    onEditarRol: (Long) -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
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
                title = {
                    Column {
                        Text("Administración")
                        Text(
                            "${state.usuarios.size} usuarios · ${state.totalActivos} activos · ${state.roles.size} roles",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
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
        bottomBar = { BarraInferior(rutaActual = Rutas.ADMIN, onNavegar = onNavegar, mostrarAdmin = true) },
        floatingActionButton = {
            // El boton cambia segun la pestaña activa
            AnimatedContent(targetState = state.pestana, label = "fab") { pestana ->
                when (pestana) {
                    PestanaAdmin.USUARIOS -> ExtendedFloatingActionButton(
                        onClick = { onEditarUsuario(-1L) },
                        icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                        text = { Text("Nuevo usuario") }
                    )
                    PestanaAdmin.ROLES -> ExtendedFloatingActionButton(
                        onClick = { onEditarRol(-1L) },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Nuevo rol") }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = state.pestana.ordinal) {
                PestanaAdmin.entries.forEach { pestana ->
                    Tab(
                        selected = state.pestana == pestana,
                        onClick = { viewModel.cambiarPestana(pestana) },
                        text = { Text(pestana.titulo) },
                        icon = {
                            Icon(
                                if (pestana == PestanaAdmin.USUARIOS) Icons.Default.Group else Icons.Default.Security,
                                contentDescription = null
                            )
                        }
                    )
                }
            }
            AnimatedContent(
                targetState = state.pestana,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "contenidoAdmin"
            ) { pestana ->
                when {
                    state.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    pestana == PestanaAdmin.USUARIOS -> ListaUsuarios(state, viewModel, onEditarUsuario)
                    else -> ListaRoles(state, viewModel, onEditarRol)
                }
            }
        }
    }

    // ---------- Dialogos de confirmacion ----------
    state.usuarioAEliminar?.let { usuario ->
        DialogoEliminar(
            titulo = "Eliminar usuario",
            texto = "Se eliminará la cuenta de ${usuario.nombre} (${usuario.email}). Esta acción no se puede deshacer.",
            onConfirmar = viewModel::confirmarEliminacion,
            onCancelar = viewModel::cancelarEliminacion
        )
    }
    state.rolAEliminar?.let { rol ->
        DialogoEliminar(
            titulo = "Eliminar rol",
            texto = "Se eliminará el rol ${rol.etiqueta}. Esta acción no se puede deshacer.",
            onConfirmar = viewModel::confirmarEliminacion,
            onCancelar = viewModel::cancelarEliminacion
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ListaUsuarios(state: AdminUiState, viewModel: AdminViewModel, onEditar: (Long) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.busqueda,
            onValueChange = viewModel::onBusquedaChange,
            placeholder = { Text("Buscar por nombre o correo") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp)
        )
        // Filtro por rol con chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = state.filtroRolId == null,
                    onClick = { viewModel.onFiltroRol(null) },
                    label = { Text("Todos") }
                )
            }
            items(state.roles, key = { it.id }) { rol ->
                FilterChip(
                    selected = state.filtroRolId == rol.id,
                    onClick = { viewModel.onFiltroRol(rol.id) },
                    label = { Text(rol.etiqueta) }
                )
            }
        }
        val lista = state.usuariosFiltrados
        if (lista.isEmpty()) {
            EstadoVacio(Icons.Default.Group, "No hay usuarios que coincidan")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(lista, key = { it.id }) { usuario ->
                    UsuarioItem(
                        usuario = usuario,
                        esYo = usuario.id == state.idAdminActual,
                        onClick = { onEditar(usuario.id) },
                        onActivoChange = { viewModel.alternarActivo(usuario) },
                        onEliminar = { viewModel.pedirEliminarUsuario(usuario) },
                        modifier = Modifier.animateItemPlacement()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UsuarioItem(
    usuario: Usuario,
    esYo: Boolean,
    onClick: () -> Unit,
    onActivoChange: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    // La tarjeta de un usuario desactivado se ve atenuada (con animacion)
    val fondo by animateColorAsState(
        if (usuario.activo) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        label = "fondoUsuario"
    )
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = fondo),
        modifier = modifier.fillMaxWidth().animateContentSize()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(
                iniciales = usuario.iniciales, fotoUri = null,
                modifier = Modifier.alpha(if (usuario.activo) 1f else 0.4f)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    usuario.nombre + if (esYo) " (tú)" else "",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    usuario.email, style = MaterialTheme.typography.bodySmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                AssistChip(onClick = onClick, label = { Text(usuario.rol.etiqueta) })
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(checked = usuario.activo, onCheckedChange = { onActivoChange() }, enabled = !esYo)
                Text(if (usuario.activo) "Activo" else "Inactivo", style = MaterialTheme.typography.labelSmall)
            }
            IconButton(onClick = onEliminar, enabled = !esYo) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar ${usuario.nombre}")
            }
        }
    }
}

@Composable
private fun ListaRoles(state: AdminUiState, viewModel: AdminViewModel, onEditar: (Long) -> Unit) {
    if (state.roles.isEmpty()) {
        EstadoVacio(Icons.Default.Security, "No hay roles cargados")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(state.roles, key = { it.id }) { rol ->
            RolItem(rol = rol, onEditar = { onEditar(rol.id) }, onEliminar = { viewModel.pedirEliminarRol(rol) })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RolItem(rol: Rol, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Card(onClick = onEditar, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(rol.etiqueta, style = MaterialTheme.typography.titleMedium)
                        if (rol.sistema) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Default.Lock, contentDescription = "Rol del sistema",
                                modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                    Text(
                        "${rol.cantidadUsuarios} usuario(s) · ${rol.codigo}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(onClick = onEditar) { Icon(Icons.Default.Edit, contentDescription = "Editar rol") }
                if (!rol.sistema) {
                    IconButton(onClick = onEliminar) { Icon(Icons.Default.Delete, contentDescription = "Eliminar rol") }
                }
            }
            if (rol.descripcion.isNotBlank()) {
                Text(rol.descripcion, style = MaterialTheme.typography.bodyMedium)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rol.permisos.sortedBy { it.ordinal }.forEach { permiso ->
                    AssistChip(onClick = onEditar, label = { Text(permiso.etiqueta, style = MaterialTheme.typography.labelSmall) })
                }
            }
        }
    }
}

@Composable
private fun DialogoEliminar(titulo: String, texto: String, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = { Icon(Icons.Default.Delete, contentDescription = null) },
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = {
            TextButton(onClick = onConfirmar) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
