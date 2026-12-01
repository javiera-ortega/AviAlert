package com.avialert.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

/** Contenedor para recordar el ultimo mensaje y evitar parpadeos mientras el error se anima al salir. */
private class UltimoMensaje { var valor: String = "" }

/**
 * Campo de formulario reutilizable. No contiene logica de validacion: solo muestra
 * el error que le entrega el ViewModel (icono de error/ok, borde rojo y mensaje animado).
 */
@Composable
fun CampoFormulario(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    iconoInicial: ImageVector,
    error: String?,
    modifier: Modifier = Modifier,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    esPassword: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    alTerminar: (() -> Unit)? = null,
    lineasMaximas: Int = 1
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val hayError = error != null
    val ultimo = remember { UltimoMensaje() }
    if (error != null) ultimo.valor = error

    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(etiqueta) },
        modifier = modifier.fillMaxWidth(),
        singleLine = lineasMaximas == 1,
        maxLines = lineasMaximas,
        isError = hayError,
        leadingIcon = { Icon(iconoInicial, contentDescription = null) },
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                when {
                    hayError -> Icon(Icons.Default.Error, contentDescription = "Campo con error", tint = MaterialTheme.colorScheme.error)
                    valor.isNotEmpty() -> Icon(Icons.Default.CheckCircle, contentDescription = "Campo válido", tint = MaterialTheme.colorScheme.primary)
                }
                if (esPassword) {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                        )
                    }
                }
            }
        },
        supportingText = {
            AnimatedVisibility(
                visible = hayError,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) { Text(ultimo.valor) }
        },
        visualTransformation = if (esPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (esPassword) KeyboardType.Password else tipoTeclado,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(onDone = { alTerminar?.invoke() })
    )
}

/** Selector desplegable con validacion visual (usado para el rol del usuario). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> CampoSelector(
    seleccion: T?,
    opciones: List<T>,
    etiquetaDe: (T) -> String,
    onSeleccion: (T) -> Unit,
    etiqueta: String,
    iconoInicial: ImageVector,
    error: String?,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    val hayError = error != null
    val ultimo = remember { UltimoMensaje() }
    if (error != null) ultimo.valor = error

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = seleccion?.let(etiquetaDe) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            isError = hayError,
            leadingIcon = { Icon(iconoInicial, contentDescription = null) },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hayError) Icon(Icons.Default.Error, contentDescription = "Campo con error", tint = MaterialTheme.colorScheme.error)
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
                }
            },
            supportingText = {
                AnimatedVisibility(
                    visible = hayError,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) { Text(ultimo.valor) }
            },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(etiquetaDe(opcion)) },
                    onClick = {
                        onSeleccion(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}
