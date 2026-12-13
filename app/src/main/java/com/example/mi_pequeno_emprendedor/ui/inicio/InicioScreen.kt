
package com.example.mi_pequeno_emprendedor.ui.inicio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import com.example.mi_pequeno_emprendedor.data.inicio.ResumenInicioRepository
import com.example.mi_pequeno_emprendedor.data.inicio.ResumenVentasHoy
import com.example.mi_pequeno_emprendedor.feature.historial.data.repository.HistorialRepository
import com.example.mi_pequeno_emprendedor.feature.historial.data.repository.RegistroHistorial
import com.example.mi_pequeno_emprendedor.ui.components.NavegacionInferior

import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

import java.text.NumberFormat
import java.util.Locale

private val AzulPrincipal = Color(0xFF245DD1)
private val AzulOscuro = Color(0xFF1746AF)
private val AzulTextoInicio = Color(0xFF101650)
private val VerdeInicio = Color(0xFF34956B)
private val RojoInicio = Color(0xFFE16B56)

@Composable
fun InicioScreen(
    alRealizarVenta: () -> Unit,
    alCambiarSeccion: (String) -> Unit,
    alAbrirInventario: () -> Unit = {},
    alAbrirHistorial: () -> Unit = {}
) {

    // =====================================
    // USUARIO AUTENTICADO
    // =====================================

    val nombreUsuario = remember {
        SupabaseConfig.client.auth.currentUserOrNull()
            ?.userMetadata
            ?.get("nombre")
            ?.jsonPrimitive
            ?.contentOrNull
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "Emprendedor"
    }

    val inicial = nombreUsuario
        .firstOrNull()
        ?.uppercaseChar()
        ?.toString()
        ?: "E"

    // =====================================
    // ACTIVIDADES RECIENTES
    // =====================================

    val historialRepository = remember {
        HistorialRepository()
    }

    var actividades by remember {
        mutableStateOf<List<RegistroHistorial>>(emptyList())
    }

    var cargandoHistorial by remember {
        mutableStateOf(true)
    }

    var errorHistorial by remember {
        mutableStateOf(false)
    }

    var recargaHistorial by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(historialRepository, recargaHistorial) {
        cargandoHistorial = true
        errorHistorial = false

        try {
            actividades = historialRepository.obtenerHistorial()
                .sortedWith(
                    compareByDescending<RegistroHistorial> {
                        it.fecha
                    }.thenByDescending {
                        it.historial_id
                    }
                )
                .take(3)

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            android.util.Log.e(
                "InicioScreen",
                "Error cargando actividades recientes",
                e
            )

            errorHistorial = true

        } finally {
            cargandoHistorial = false
        }
    }

    // =====================================
    // RESUMEN DE VENTAS DEL DÍA
    // =====================================

    val resumenRepository = remember {
        ResumenInicioRepository()
    }

    var resumenHoy by remember {
        mutableStateOf<ResumenVentasHoy?>(null)
    }

    var cargandoResumen by remember {
        mutableStateOf(true)
    }

    var errorResumen by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(resumenRepository) {
        cargandoResumen = true
        errorResumen = false

        try {
            resumenHoy = resumenRepository.obtenerResumenHoy()

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            android.util.Log.e(
                "InicioScreen",
                "Error cargando resumen de ventas",
                e
            )

            errorResumen = true
            resumenHoy = null

        } finally {
            cargandoResumen = false
        }
    }

    val formatoMoneda = remember {
        NumberFormat.getCurrencyInstance(
            Locale("es", "MX")
        )
    }

    val ventasHoyTexto = when {
        cargandoResumen -> "..."
        errorResumen || resumenHoy == null -> "Sin datos"
        else -> formatoMoneda.format(
            resumenHoy!!.total_ventas_centavos / 100.0
        )
    }

    val gananciaHoyTexto = when {
        cargandoResumen -> "..."
        errorResumen || resumenHoy == null -> "Sin datos"
        resumenHoy!!.ganancia_estimada_centavos == null ->
            "Sin costo"

        else -> formatoMoneda.format(
            resumenHoy!!.ganancia_estimada_centavos!! / 100.0
        )
    }

    // =====================================
    // INTERFAZ PRINCIPAL
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {

            // =====================================
            // ENCABEZADO AZUL
            // =====================================

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF3479E5),
                                AzulPrincipal,
                                AzulOscuro
                            )
                        )
                    )
            ) {

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                        .align(Alignment.BottomCenter)
                ) {

                    val onda1 = Path().apply {
                        moveTo(
                            0f,
                            size.height * 0.46f
                        )

                        quadraticBezierTo(
                            size.width * 0.18f,
                            size.height * 0.05f,
                            size.width * 0.38f,
                            size.height * 0.62f
                        )

                        quadraticBezierTo(
                            size.width * 0.57f,
                            size.height * 0.97f,
                            size.width * 0.75f,
                            size.height * 0.18f
                        )

                        quadraticBezierTo(
                            size.width * 0.88f,
                            -size.height * 0.05f,
                            size.width,
                            size.height * 0.28f
                        )

                        lineTo(
                            size.width,
                            size.height
                        )

                        lineTo(
                            0f,
                            size.height
                        )

                        close()
                    }

                    drawPath(
                        path = onda1,
                        color = Color(0xFF3F81E5)
                            .copy(alpha = 0.55f)
                    )

                    val onda2 = Path().apply {
                        moveTo(
                            0f,
                            size.height * 0.75f
                        )

                        quadraticBezierTo(
                            size.width * 0.15f,
                            size.height * 0.33f,
                            size.width * 0.34f,
                            size.height * 0.77f
                        )

                        quadraticBezierTo(
                            size.width * 0.51f,
                            size.height * 1.12f,
                            size.width * 0.65f,
                            size.height * 0.72f
                        )

                        quadraticBezierTo(
                            size.width * 0.8f,
                            size.height * 0.45f,
                            size.width,
                            size.height * 0.78f
                        )

                        lineTo(
                            size.width,
                            size.height
                        )

                        lineTo(
                            0f,
                            size.height
                        )

                        close()
                    }

                    drawPath(
                        path = onda2,
                        color = Color(0xFF5B9AF0)
                            .copy(alpha = 0.45f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 22.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.NotificationsNone,
                            contentDescription = "Notificaciones",
                            tint = Color.White,
                            modifier = Modifier.size(29.dp)
                        )

                        Spacer(
                            Modifier.width(20.dp)
                        )

                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    Color(0xFF6198F0)
                                )
                                .clickable {
                                    alCambiarSeccion("Perfil")
                                },
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = inicial,
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(
                        Modifier.height(24.dp)
                    )

                    Text(
                        text = "Hola, $nombreUsuario",
                        color = Color.White,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(
                        Modifier.height(5.dp)
                    )

                    Text(
                        text = "ID: —",
                        color = Color.White.copy(
                            alpha = 0.82f
                        ),
                        fontSize = 18.sp
                    )
                }
            }

            Spacer(
                Modifier.height(20.dp)
            )

            // =====================================
            // TARJETAS DE RESUMEN
            // =====================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement =
                    Arrangement.spacedBy(7.dp)
            ) {

                // Ventas de hoy:
                // muestra ingresos, no abre ventas.
                TarjetaResumenInicio(
                    titulo = "Ventas de hoy",
                    descripcion = ventasHoyTexto,
                    icono = Icons.Default.ShoppingCart,
                    fondo = Color(0xFFF7F9FF),
                    colorIcono = Color(0xFF2867D8),
                    modifier = Modifier.weight(1f)
                )

                // Ganancia del día:
                // utiliza el costo de compra actual.
                TarjetaResumenInicio(
                    titulo = "Ganancia estimada",
                    descripcion = gananciaHoyTexto,
                    icono = Icons.Default.TrendingUp,
                    fondo = Color(0xFFF5FAF8),
                    colorIcono = VerdeInicio,
                    modifier = Modifier.weight(1f)
                )

                TarjetaResumenInicio(
                    titulo = "Historial",
                    descripcion = "Tus movimientos",
                    icono = Icons.Default.History,
                    fondo = Color(0xFFEDFAF5),
                    colorIcono = VerdeInicio,
                    modifier = Modifier.weight(1f),
                    alPulsar = alAbrirHistorial
                )

                TarjetaResumenInicio(
                    titulo = "Inventario",
                    descripcion = "Controla existencias",
                    icono = Icons.Default.Inventory2,
                    fondo = Color(0xFFFFF3EF),
                    colorIcono = RojoInicio,
                    modifier = Modifier.weight(1f),
                    alPulsar = alAbrirInventario
                )
            }

            Spacer(
                Modifier.height(25.dp)
            )

            // =====================================
            // ACTIVIDAD RECIENTE
            // =====================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Actividad reciente",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulTextoInicio
                )

                TextButton(
                    onClick = alAbrirHistorial
                ) {
                    Text(
                        text = "Ver todas",
                        color = AzulPrincipal
                    )
                }
            }

            Spacer(
                Modifier.height(10.dp)
            )

            when {

                cargandoHistorial -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(26.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = AzulPrincipal
                        )
                    }
                }

                errorHistorial -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "No se pudieron cargar las actividades.",
                            color = Color.Gray
                        )

                        TextButton(
                            onClick = {
                                recargaHistorial++
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                actividades.isEmpty() -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF4F7FC)
                    ) {
                        Text(
                            text = "Todavía no hay movimientos registrados.",
                            modifier = Modifier.padding(20.dp),
                            color = AzulTextoInicio
                        )
                    }
                }

                else -> {

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        shadowElevation = 3.dp,
                        border = BorderStroke(
                            1.dp,
                            Color(0xFFE7EAF1)
                        )
                    ) {

                        Column {

                            actividades.forEachIndexed {
                                    indice, registro ->

                                FilaActividadInicio(
                                    registro = registro,
                                    alPulsar = alAbrirHistorial
                                )

                                if (
                                    indice <
                                    actividades.lastIndex
                                ) {
                                    HorizontalDivider(
                                        color = Color(0xFFE9EDF3)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(
                Modifier.height(20.dp)
            )

            // =====================================
            // DESLIZAR PARA REALIZAR VENTA
            // =====================================

            AccesoVentaDeslizable(
                alRealizarVenta = alRealizarVenta
            )
        }

        // Navegación inferior del equipo.
        NavegacionInferior(
            seccionSeleccionada = "Inicio",
            alCambiarSeccion = alCambiarSeccion
        )
    }
}

// =====================================
// TARJETA DE RESUMEN
// =====================================

@Composable
private fun TarjetaResumenInicio(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    fondo: Color,
    colorIcono: Color,
    modifier: Modifier = Modifier,
    alPulsar: (() -> Unit)? = null
) {

    val contenido: @Composable () -> Unit = {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .padding(
                    horizontal = 4.dp,
                    vertical = 13.dp
                ),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(47.dp)
                    .clip(CircleShape)
                    .background(
                        colorIcono.copy(alpha = 0.10f)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = colorIcono,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(
                Modifier.height(14.dp)
            )

            Text(
                text = titulo,
                color = AzulTextoInicio,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2
            )

            Spacer(
                Modifier.height(10.dp)
            )

            Text(
                text = descripcion,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (
                    descripcion == "..." ||
                    descripcion == "Sin datos" ||
                    descripcion == "Sin costo"
                ) {
                    Color(0xFF718096)
                } else {
                    colorIcono
                },
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(
                Modifier.weight(1f)
            )

            if (alPulsar != null) {

                Box(
                    modifier = Modifier
                        .size(29.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = AzulTextoInicio,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }

    if (alPulsar != null) {

        Surface(
            onClick = alPulsar,
            modifier = modifier,
            shape = RoundedCornerShape(17.dp),
            color = fondo,
            shadowElevation = 3.dp,
            border = BorderStroke(
                1.dp,
                Color(0xFFE8EAF0)
            )
        ) {
            contenido()
        }

    } else {

        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(17.dp),
            color = fondo,
            shadowElevation = 3.dp,
            border = BorderStroke(
                1.dp,
                Color(0xFFE8EAF0)
            )
        ) {
            contenido()
        }
    }
}

// =====================================
// FILA DE ACTIVIDAD RECIENTE
// =====================================

@Composable
private fun FilaActividadInicio(
    registro: RegistroHistorial,
    alPulsar: () -> Unit
) {

    val colorIcono = when {
        registro.esEntrada -> VerdeInicio
        registro.esBaja -> RojoInicio
        else -> AzulPrincipal
    }

    val icono = when {
        registro.esEntrada ->
            Icons.Default.TrendingUp

        registro.esBaja ->
            Icons.Default.Inventory2

        else ->
            Icons.Default.History
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = alPulsar)
            .padding(
                horizontal = 12.dp,
                vertical = 15.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    colorIcono.copy(alpha = 0.10f)
                ),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = colorIcono,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(
            Modifier.width(12.dp)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = registro.titulo,
                color = AzulTextoInicio,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = registro.nombre_producto,
                color = AzulTextoInicio,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(
                Modifier.height(5.dp)
            )

            Text(
                text = registro.fecha
                    .replace("T", " ")
                    .take(16),
                color = Color(0xFF8A94A8),
                fontSize = 11.sp
            )
        }

        registro.diferenciaStock?.let { diferencia ->

            Text(
                text = if (diferencia > 0) {
                    "+$diferencia"
                } else {
                    diferencia.toString()
                },
                color = if (diferencia >= 0) {
                    VerdeInicio
                } else {
                    RojoInicio
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                Modifier.width(7.dp)
            )
        }

        Icon(
            imageVector = Icons.Default.ArrowForward,
            contentDescription = "Ver historial",
            tint = Color(0xFF818CA2),
            modifier = Modifier.size(18.dp)
        )
    }
}

// =====================================
// ACCESO DESLIZABLE A VENTAS
// =====================================

@Composable
private fun AccesoVentaDeslizable(
    alRealizarVenta: () -> Unit
) {

    var arrastreVertical by remember {
        mutableFloatStateOf(0f)
    }

    val abrirVenta by rememberUpdatedState(
        alRealizarVenta
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
            .pointerInput(Unit) {

                detectVerticalDragGestures(

                    onDragStart = {
                        arrastreVertical = 0f
                    },

                    onVerticalDrag = {
                            cambio, distancia ->

                        cambio.consume()
                        arrastreVertical += distancia
                    },

                    onDragEnd = {

                        if (arrastreVertical < -85f) {
                            abrirVenta()
                        }

                        arrastreVertical = 0f
                    },

                    onDragCancel = {
                        arrastreVertical = 0f
                    }
                )
            }
            .clickable {
                abrirVenta()
            },
        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            val onda = Path().apply {

                moveTo(
                    0f,
                    size.height * 0.70f
                )

                quadraticBezierTo(
                    size.width * 0.13f,
                    size.height * 0.52f,
                    size.width * 0.30f,
                    size.height * 0.83f
                )

                quadraticBezierTo(
                    size.width * 0.50f,
                    size.height * 1.08f,
                    size.width * 0.69f,
                    size.height * 0.79f
                )

                quadraticBezierTo(
                    size.width * 0.85f,
                    size.height * 0.48f,
                    size.width,
                    size.height * 0.63f
                )

                lineTo(
                    size.width,
                    size.height
                )

                lineTo(
                    0f,
                    size.height
                )

                close()
            }

            drawPath(
                path = onda,
                color = Color(0xFFEAF3FF)
            )
        }

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally,
            modifier = Modifier.padding(
                bottom = 20.dp
            )
        ) {

            Icon(
                imageVector =
                    Icons.Default.KeyboardArrowUp,
                contentDescription = null,
                tint = Color(0xFF0066FF),
                modifier = Modifier.size(59.dp)
            )

            Icon(
                imageVector =
                    Icons.Default.KeyboardArrowUp,
                contentDescription = null,
                tint = Color(0xFF6CA8FF),
                modifier = Modifier
                    .size(49.dp)
                    .offset(y = (-20).dp)
            )

            Icon(
                imageVector =
                    Icons.Default.KeyboardArrowUp,
                contentDescription = null,
                tint = Color(0xFFB5D6FF),
                modifier = Modifier
                    .size(39.dp)
                    .offset(y = (-39).dp)
            )

            Text(
                text = "Desliza para arriba\ny realiza una venta",
                color = Color(0xFF0066FF),
                fontSize = 21.sp,
                lineHeight = 27.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(
                    y = (-20).dp
                )
            )
        }
    }
}
