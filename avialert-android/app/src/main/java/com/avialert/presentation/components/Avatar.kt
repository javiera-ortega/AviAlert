package com.avialert.presentation.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/**
 * Avatar circular: muestra la foto (recortada en circulo, con borde del color primario)
 * o las iniciales si no hay foto. Crossfade anima el cambio entre ambos.
 */
@Composable
fun Avatar(iniciales: String, fotoUri: String?, modifier: Modifier = Modifier, tamano: Dp = 48.dp) {
    Crossfade(targetState = fotoUri, label = "avatar", modifier = modifier) { uri ->
        if (uri != null) {
            AsyncImage(
                model = uri,
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(tamano)
                    .clip(CircleShape)
                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
            )
        } else {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(tamano)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        iniciales.ifEmpty { "?" },
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = (tamano.value * 0.38f).sp
                    )
                }
            }
        }
    }
}
