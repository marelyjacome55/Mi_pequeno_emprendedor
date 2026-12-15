package com.example.mi_pequeno_emprendedor.feature.beluguia.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.example.mi_pequeno_emprendedor.R

@Composable
fun BeluguiaFloatingButton(
    onOpenChat: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding() // Respeta la barra de gestos de Android
            .padding(end = 16.dp, bottom = 84.dp), // 84.dp lo deja flotando justo encima de NavegacionInferior
    ) {
        val density = LocalDensity.current
        val buttonSize = 60.dp
        val buttonSizePx = with(density) { buttonSize.toPx() }

        // Límites para mantener la burbuja dentro de la pantalla.
        val maxWidthPx = with(density) { maxWidth.toPx() } - buttonSizePx
        val maxHeightPx = with(density) { maxHeight.toPx() } - buttonSizePx

        // Posición inicial: esquina inferior derecha.
        var offsetX by remember {
            mutableFloatStateOf(maxWidthPx.coerceAtLeast(0f))
        }

        var offsetY by remember {
            mutableFloatStateOf((maxHeightPx - 70f).coerceAtLeast(0f))
        }

        Surface(
            onClick = onOpenChat,
            shape = CircleShape,
            color = Color(0xFF005AC1),
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = offsetX.roundToInt(),
                        y = offsetY.roundToInt()
                    )
                }
                .size(buttonSize)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape
                )
                .pointerInput(maxWidthPx, maxHeightPx) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()

                        offsetX = (offsetX + dragAmount.x)
                            .coerceIn(0f, maxWidthPx.coerceAtLeast(0f))

                        offsetY = (offsetY + dragAmount.y)
                            .coerceIn(0f, maxHeightPx.coerceAtLeast(0f))
                    }
                }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD0E4FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground), // Tu imagen adjunta
                    contentDescription = "Abrir chat de Beluguía",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            // Este zoom de 1.25x saca las 4 esquinas blancas fuera del círculo
                            // manteniendo centrada a la beluga y las chispas.
                            scaleX = 1.25f,
                            scaleY = 1.25f
                        )
                )
                }
            }
        }
    }
}