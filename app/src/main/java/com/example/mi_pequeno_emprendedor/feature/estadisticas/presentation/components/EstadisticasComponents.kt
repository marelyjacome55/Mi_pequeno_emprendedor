package com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.state.MojarraUiState
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

// Paleta de colores extraída de la maqueta
val AzulCabecera = Color(0xFF0A66C2)
val AzulBarraFuerte = Color(0xFF1976D2)
val AzulBarraSuave = Color(0xFF8AB9F1)
val VerdeMenta = Color(0xFF10B981)
val CoralSuave = Color(0xFFFB7185)
val AmarilloSol = Color(0xFFFBBF24)
val MoradoPastel = Color(0xFFA78BFA)
val FondoTarjeta = Color.White
val FondoPantalla = Color(0xFFF4F7FB)

private fun formatearMonedaEntera(valor: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }
    return "$${formatter.format(valor.roundToInt())}"
}

@Composable
fun EstadisticasHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0057CE))
            .statusBarsPadding()
            .height(84.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Estadísticas",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Resumen simple de tu negocio",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp
                )
            }
            Box {
                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notificaciones",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                // Punto rojo de notificación
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                        .align(Alignment.TopEnd)
                        .offset(x = (-10).dp, y = 10.dp)
                )
            }
        }
    }
}

@Composable
fun FilaKpisSuperiores(uiState: MojarraUiState) {
    val esPositivo = uiState.porcentajeVsAyer >= 0
    val badgeColorFondo = if (esPositivo) VerdeMenta.copy(alpha = 0.12f) else CoralSuave.copy(alpha = 0.15f)
    val badgeColorTexto = if (esPositivo) Color(0xFF059669) else Color(0xFFE11D48)
    val flecha = if (esPositivo) "↑" else "↓"
    val porcentajeMetaEntero = (uiState.porcentajeMeta * 100).roundToInt()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tarjeta 1: Ingresos hoy
        Card(
            colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .weight(1f)
                .height(175.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(VerdeMenta.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AttachMoney, contentDescription = null, tint = VerdeMenta)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Ingresos hoy", fontSize = 12.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                    Text(
                        text = formatearMonedaEntera(uiState.ingresosHoy),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulBarraFuerte,
                        maxLines = 1
                    )
                }
                Surface(
                    color = badgeColorFondo,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "$flecha ${abs(uiState.porcentajeVsAyer)}% vs ayer",
                        color = badgeColorTexto,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Tarjeta 2: Meta diaria
        Card(
            colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .weight(1f)
                .height(175.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CoralSuave.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.TrackChanges, contentDescription = null, tint = CoralSuave)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Meta diaria", fontSize = 12.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                    Text(
                        text = formatearMonedaEntera(uiState.metaDiaria),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulBarraFuerte,
                        maxLines = 1
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(
                        progress = { uiState.porcentajeMeta.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = VerdeMenta,
                        trackColor = Color(0xFFE2E8F0)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$porcentajeMetaEntero% de tu meta", fontSize = 10.sp, color = Color.Gray)
                }
            }
        }

        // Tarjeta 3: Producto top
        Card(
            colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .weight(1f)
                .height(175.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AzulBarraFuerte.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AzulBarraFuerte)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Producto top", fontSize = 12.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                    Text(
                        text = uiState.productoTopNombre,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulBarraFuerte,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(AmarilloSol),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${uiState.productoTopUnidades} unidades\nvendidas",
                        fontSize = 9.sp,
                        lineHeight = 11.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaDineroSemana(uiState: MojarraUiState) {
    val maxValor = uiState.maxValorSemana.coerceAtLeast(100f)
    val metaValor = uiState.metaDiaria.toFloat()

    // Escalones dinámicos para el eje Y alineados con maxValor
    val pasoY = maxValor / 4f
    val etiquetasY = listOf(
        formatearMonedaEntera((pasoY * 4).toDouble()),
        formatearMonedaEntera((pasoY * 3).toDouble()),
        formatearMonedaEntera((pasoY * 2).toDouble()),
        formatearMonedaEntera(pasoY.toDouble()),
        "$0"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text("Dinero de la semana", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Ingresos diarios vs meta", fontSize = 12.sp, color = Color.Gray)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AzulBarraSuave)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ingresos", fontSize = 11.sp, color = Color.DarkGray)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("--- Meta", fontSize = 11.sp, color = AzulBarraFuerte, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            ) {
                // Etiquetas del Eje Y dinámicas
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(bottom = 20.dp, end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    etiquetasY.forEach { etiqueta ->
                        Text(etiqueta, fontSize = 9.sp, color = Color.Gray)
                    }
                }

                // Contenedor de barras + Línea de Meta
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    // Línea punteada horizontal dibujada en la altura exacta de la meta
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 20.dp, top = 14.dp)
                    ) {
                        val fraccionMeta = (metaValor / maxValor).coerceIn(0f, 1f)
                        val yMeta = size.height * (1f - fraccionMeta)
                        drawLine(
                            color = AzulBarraFuerte,
                            start = Offset(0f, yMeta),
                            end = Offset(size.width, yMeta),
                            strokeWidth = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    // Columnas de días
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        uiState.ventasSemana.forEach { dia ->
                            val fraccionAltura = if (dia.monto > 0f) {
                                (dia.monto / maxValor).coerceIn(0.06f, 1f)
                            } else {
                                0.03f
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "$${dia.monto.toInt()}",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.DarkGray,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .fillMaxHeight(fraccionAltura * 0.78f)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(
                                            when {
                                                dia.monto <= 0f -> Color(0xFFE2E8F0)
                                                dia.alcanzoMeta -> AzulBarraFuerte
                                                else -> AzulBarraSuave
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(dia.etiqueta, fontSize = 11.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilaProductosYPagos(uiState: MojarraUiState) {
    val maxCantidadTop = (uiState.topProductos.maxOfOrNull { it.cantidad } ?: 1).coerceAtLeast(1)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Izquierda: Top 5 productos
        Card(
            colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .weight(1f)
                .height(225.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Lo que más vendes", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Top 5 productos más vendidos", fontSize = 10.sp, color = Color.Gray)
                }

                if (uiState.topProductos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sin ventas registradas",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        uiState.topProductos.forEach { prod ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = prod.nombre,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(68.dp),
                                    color = Color.DarkGray
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .padding(horizontal = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth((prod.cantidad / maxCantidadTop.toFloat()).coerceIn(0.08f, 1f))
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(prod.color)
                                    )
                                }
                                Text(
                                    text = "${prod.cantidad}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }
            }
        }

        // Derecha: Gráfico de Dona (¿Cómo te pagan?)
        Card(
            colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .weight(1f)
                .height(225.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("¿Cómo te pagan?", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Formas de pago de tus ventas", fontSize = 10.sp, color = Color.Gray)
                }

                if (uiState.pagosDistribucion.isEmpty() || uiState.totalPagosDonut <= 0.0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sin cobros registrados",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Dona dibujada dinámicamente con Canvas nativo
                        Box(
                            modifier = Modifier.size(82.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 18.dp.toPx()
                                val radius = (size.minDimension - strokeWidth) / 2f
                                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                                val arcSize = Size(radius * 2f, radius * 2f)

                                var startAngle = -90f
                                uiState.pagosDistribucion.forEach { pago ->
                                    if (pago.monto > 0.0) {
                                        val sweep = ((pago.monto / uiState.totalPagosDonut) * 360.0).toFloat()
                                        drawArc(
                                            color = pago.color,
                                            startAngle = startAngle,
                                            sweepAngle = sweep,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                        )
                                        startAngle += sweep
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = formatearMonedaEntera(uiState.totalPagosDonut),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(uiState.etiquetaTotalDonut, fontSize = 9.sp, color = Color.Gray)
                            }
                        }

                        // Leyenda lateral
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            uiState.pagosDistribucion.forEach { pago ->
                                LeyendaPagoItem(
                                    color = pago.color,
                                    titulo = pago.metodo,
                                    detalle = "${pago.porcentaje}%  ${formatearMonedaEntera(pago.monto)}"
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun LeyendaPagoItem(color: Color, titulo: String, detalle: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 3.dp)
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(titulo, fontSize = 9.sp, fontWeight = FontWeight.Medium)
            Text(detalle, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
    }
}

@Composable
fun FilaHorariosYClientes(uiState: MojarraUiState) {
    val maxClientesDia = (uiState.transaccionesPorDia.maxOfOrNull { it.cantidad } ?: 1).coerceAtLeast(1)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Izquierda: ¿Cuándo vendes más?
        Card(
            colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .weight(1f)
                .height(195.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("¿Cuándo vendes más?", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Ventas por momento del día", fontSize = 10.sp, color = Color.Gray)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    uiState.horarios.forEach { horario ->
                        val (icono, colorBarra) = when (horario.turno) {
                            "Mañana" -> Icons.Outlined.WbTwilight to AzulBarraSuave
                            "Tarde" -> Icons.Outlined.WbSunny to CoralSuave.copy(alpha = 0.75f)
                            else -> Icons.Outlined.NightsStay to AzulBarraSuave
                        }
                        ColumnaHorario(
                            porcentaje = "${horario.porcentaje}%",
                            alturaRelativa = horario.alturaRelativa,
                            color = colorBarra,
                            icono = icono,
                            etiqueta = horario.turno,
                            monto = formatearMonedaEntera(horario.monto)
                        )
                    }
                }
            }
        }

        // Derecha: Días con más clientes
        Card(
            colors = CardDefaults.cardColors(containerColor = FondoTarjeta),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .weight(1f)
                .height(195.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Días con más clientes", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Total de ventas por día de la semana", fontSize = 10.sp, color = Color.Gray)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    uiState.transaccionesPorDia.forEach { dia ->
                        val alturaDp = if (dia.cantidad > 0) {
                            ((dia.cantidad / maxClientesDia.toFloat()) * 68f).coerceAtLeast(6f).dp
                        } else {
                            4.dp
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${dia.cantidad}", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .width(12.dp)
                                    .height(alturaDp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(
                                        when {
                                            dia.cantidad == 0 -> Color(0xFFE2E8F0)
                                            dia.esTop -> AzulBarraFuerte
                                            else -> AzulBarraSuave
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(dia.etiqueta, fontSize = 9.sp, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnaHorario(
    porcentaje: String,
    alturaRelativa: Float,
    color: Color,
    icono: ImageVector,
    etiqueta: String,
    monto: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(porcentaje, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(30.dp)
                .height((55 * alturaRelativa.coerceIn(0.12f, 1f)).dp)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Icon(icono, contentDescription = null, modifier = Modifier.size(14.dp), tint = AzulBarraFuerte)
        Text(etiqueta, fontSize = 9.sp, color = Color.DarkGray)
        Text(monto, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
    }
}

@Composable
fun BannerConsejoPerfil(
    perfilTitulo: String = "Consejo Mojarra:",
    mensaje: String = "Revisa lo que más vendes para surtirte mejor."
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF3FE)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AzulBarraFuerte),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "M",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = perfilTitulo,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = mensaje,
                    fontSize = 12.sp,
                    color = Color(0xFF334155)
                )
            }
        }
    }
}