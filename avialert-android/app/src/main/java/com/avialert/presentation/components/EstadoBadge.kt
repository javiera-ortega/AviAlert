package com.avialert.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.avialert.domain.model.EstadoGalpon

@Composable
fun colorDeEstado(estado: EstadoGalpon) = when (estado) {
    EstadoGalpon.NORMAL -> MaterialTheme.colorScheme.primary
    EstadoGalpon.ADVERTENCIA -> MaterialTheme.colorScheme.tertiary
    EstadoGalpon.CRITICO -> MaterialTheme.colorScheme.error
}

/** Etiqueta de estado: el color cambia con animacion y el estado critico pulsa para llamar la atencion. */
@Composable
fun EstadoBadge(estado: EstadoGalpon, modifier: Modifier = Modifier) {
    val color by animateColorAsState(colorDeEstado(estado), animationSpec = tween(500), label = "colorEstado")
    val alfa = if (estado == EstadoGalpon.CRITICO) {
        val transicion = rememberInfiniteTransition(label = "pulso")
        val valor by transicion.animateFloat(
            initialValue = 1f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
            label = "alfaPulso"
        )
        valor
    } else 1f

    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (estado) {
                    EstadoGalpon.NORMAL -> Icons.Default.CheckCircle
                    EstadoGalpon.ADVERTENCIA -> Icons.Default.Warning
                    EstadoGalpon.CRITICO -> Icons.Default.Error
                },
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp).alpha(alfa)
            )
            Spacer(Modifier.width(6.dp))
            Text(estado.etiqueta, color = color, style = MaterialTheme.typography.labelMedium)
        }
    }
}
