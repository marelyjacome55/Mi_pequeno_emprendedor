package com.example.mi_pequeno_emprendedor.feature.configuracion.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mi_pequeno_emprendedor.data.notificaciones.Notificacion
import com.example.mi_pequeno_emprendedor.feature.notificaciones.presentation.viewmodel.NotificacionesViewModel
import com.example.mi_pequeno_emprendedor.ui.components.NavegacionInferior

private val AzulNotificaciones = Color(0xFF0057CE)
private val TextoNotificaciones = Color(0xFF0808AE)
private val GrisNotificaciones = Color(0xFF667092)
private val FondoAzulNotificaciones = Color(0xFFE5F0FF)

@Composable
fun NotificacionesScreen(
    modifier: Modifier = Modifier,
    alVolver: () -> Unit = {},
    alCambiarSeccion: (String) -> Unit = {},
    viewModel: NotificacionesViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        EncabezadoNotificaciones(alVolver)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                estado.cargando -> {
                    CircularProgressIndicator(
                        color = AzulNotificaciones,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                estado.error != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            estado.error!!,
                            color = GrisNotificaciones
                        )
                        TextButton(onClick = viewModel::cargar) {
                            Text("Reintentar", color = AzulNotificaciones)
                        }
                    }
                }

                estado.notificaciones.isEmpty() -> {
                    Text(
                        "No tienes notificaciones.",
                        color = GrisNotificaciones,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            estado.notificaciones,
                            key = { it.notificacion_id }
                        ) { notificacion ->
                            TarjetaNotificacion(notificacion)
                        }
                    }
                }
            }
        }

        NavegacionInferior(
            seccionSeleccionada = "Perfil",
            alCambiarSeccion = alCambiarSeccion
        )
    }
}

@Composable
private fun EncabezadoNotificaciones(alVolver: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0057CE))
            .statusBarsPadding()
            .height(84.dp)
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = alVolver) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White
                )
            }

            Text(
                "Notificaciones",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TarjetaNotificacion(notificacion: Notificacion) {
    val noLeida = !notificacion.leida

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (noLeida) FondoAzulNotificaciones else Color.White,
        border = BorderStroke(
            1.dp,
            if (noLeida) Color(0xFFBFD7FF) else Color(0xFFE7EAF1)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = AzulNotificaciones,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        notificacion.titulo,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoNotificaciones,
                        modifier = Modifier.weight(1f)
                    )
                    if (noLeida) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(AzulNotificaciones, CircleShape)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    notificacion.contenido,
                    fontSize = 13.sp,
                    color = GrisNotificaciones
                )
                Spacer(Modifier.height(6.dp))
                val fecha = notificacion.fecha.replace("T", " ").take(16)
                val origen = notificacion.origen_nombre?.takeIf { it.isNotBlank() }
                Text(
                    if (origen != null) "$fecha · $origen" else fecha,
                    fontSize = 11.sp,
                    color = GrisNotificaciones
                )
            }
        }
    }
}
