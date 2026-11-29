
package com.example.mi_pequeno_emprendedor.feature.inventario.presentation.screens

import android.util.Log

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.mi_pequeno_emprendedor.feature.historial.data.repository.HistorialRepository
import com.example.mi_pequeno_emprendedor.feature.historial.data.repository.RegistroHistorial
import com.example.mi_pequeno_emprendedor.feature.inventario.domain.model.Producto
import com.example.mi_pequeno_emprendedor.feature.inventario.presentation.viewmodel.InventarioViewModel
import com.example.mi_pequeno_emprendedor.ui.components.NavegacionInferior

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

import java.util.Locale

// ==========================================
// COLORES ORIGINALES
// ==========================================

private val AzulDetalle = Color(0xFF0066E8)
private val AzulOscuroDetalle = Color(0xFF003BA6)
private val TextoDetalle = Color(0xFF101560)
private val GrisDetalle = Color(0xFF667092)
private val VerdeDetalle = Color(0xFF008E57)
private val RojoDetalle = Color(0xFFFF564B)
private val BordeDetalle = Color(0xFFE4EBF6)

// ==========================================
// FORMATO DE PRECIOS
// ==========================================

private fun formatoPrecio(valor: Double): String {
    return String.format(Locale.US, "$%,.2f", valor)
}

// ==========================================
// DETALLE DEL PRODUCTO
// ==========================================

@Composable
fun DetalleProductoScreen(
    productoId: Int,
    inventarioViewModel: InventarioViewModel,
    alVolver: () -> Unit,
    alCambiarSeccion: (String) -> Unit = {}
) {

    val scope = rememberCoroutineScope()

    // El producto se obtiene de la lista observable.
    // Cuando el ViewModel recarga productos, Compose
    // actualiza automáticamente esta pantalla.
    val producto = inventarioViewModel.obtenerProducto(productoId)

    var mostrarEdicion by remember(productoId) {
        mutableStateOf(false)
    }

    var mensaje by remember(productoId) {
        mutableStateOf<String?>(null)
    }

    // ==========================================
    // CORRECCIÓN DE LA CARGA DEL PRODUCTO
    // ==========================================

    // Evita mostrar un error antes de haber intentado
    // recuperar el producto desde Supabase.
    var cargaInicialSolicitada by remember(productoId) {
        mutableStateOf(false)
    }

    LaunchedEffect(productoId) {
        if (productoId > 0 &&
            inventarioViewModel.obtenerProducto(productoId) == null
        ) {
            cargaInicialSolicitada = true
            inventarioViewModel.cargarInventario()
        } else {
            cargaInicialSolicitada = true
        }
    }

    // ==========================================
    // HISTORIAL REAL DE SUPABASE
    // ==========================================

    val historialRepository = remember {
        HistorialRepository()
    }

    var movimientos by remember(productoId) {
        mutableStateOf<List<RegistroHistorial>>(emptyList())
    }

    var cargandoHistorial by remember(productoId) {
        mutableStateOf(true)
    }

    var errorHistorial by remember(productoId) {
        mutableStateOf<String?>(null)
    }

    var recargaHistorial by remember(productoId) {
        mutableIntStateOf(0)
    }

    LaunchedEffect(productoId, recargaHistorial) {
        cargandoHistorial = true
        errorHistorial = null

        try {
            val registros = historialRepository.obtenerHistorial()

            movimientos = registros.filter {
                it.producto_id == productoId.toLong()
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            Log.e(
                "DetalleProductoScreen",
                "Error cargando historial",
                e
            )

            errorHistorial =
                "No se pudo cargar el historial desde Supabase."

        } finally {
            cargandoHistorial = false
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        bottomBar = {
            NavegacionInferior(
                seccionSeleccionada = "Inicio",
                alCambiarSeccion = alCambiarSeccion
            )
        }

    ) { paddingInterno ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
        ) {

            // ==================================
            // ENCABEZADO AZUL
            // ==================================

            EncabezadoDetalle(
                nombreProducto = producto?.nombre ?: "Producto"
            )

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {

                // ==================================
                // VOLVER
                // ==================================

                Surface(
                    onClick = alVolver,
                    color = Color(0xFFF0F5FF),
                    shape = RoundedCornerShape(13.dp)
                ) {

                    Row(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 10.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = null,
                            tint = AzulDetalle
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "Volver",
                            color = AzulDetalle,
                            fontSize = 14.sp
                        )
                    }
                }

                // ==================================
                // PRODUCTO TODAVÍA NO CARGADO
                // ==================================

                if (producto == null) {

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFF6F9FF),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            BordeDetalle
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            if (
                                !cargaInicialSolicitada ||
                                inventarioViewModel.cargando
                            ) {

                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text(
                                    text = "Cargando información del producto...",
                                    color = GrisDetalle,
                                    fontSize = 14.sp
                                )

                            } else {

                                Icon(
                                    imageVector = Icons.Default.Inventory2,
                                    contentDescription = null,
                                    tint = AzulDetalle,
                                    modifier = Modifier.size(42.dp)
                                )

                                Text(
                                    text = "No se pudo cargar el producto.",
                                    color = TextoDetalle,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = inventarioViewModel.errorCarga
                                        ?: "Comprueba tu conexión y vuelve a intentarlo.",
                                    color = GrisDetalle,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )

                                TextButton(
                                    onClick = {
                                        inventarioViewModel.cargarInventario()
                                    }
                                ) {
                                    Text("Reintentar")
                                }
                            }
                        }
                    }

                } else {

                    // ==================================
                    // INFORMACIÓN GENERAL
                    // ==================================

                    InformacionProducto(
                        producto = producto
                    )

                    // ==================================
                    // EXISTENCIAS
                    // ==================================

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(17.dp),
                        color = Color(0xFFEAF3FF)
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Text(
                                text = "Existencias disponibles",
                                fontSize = 17.sp,
                                color = TextoDetalle,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "${producto.existencias}",
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Bold,
                                color = AzulDetalle
                            )

                            Text(
                                text = "unidades",
                                fontSize = 14.sp,
                                color = GrisDetalle
                            )

                            val estado = when {
                                producto.existencias == 0 ->
                                    "Agotado"

                                producto.existencias <= 3 ->
                                    "Stock bajo"

                                else ->
                                    "Disponible"
                            }

                            val colorEstado =
                                if (producto.existencias <= 3) {
                                    RojoDetalle
                                } else {
                                    VerdeDetalle
                                }

                            Surface(
                                color = colorEstado.copy(
                                    alpha = 0.12f
                                ),
                                shape = CircleShape
                            ) {

                                Text(
                                    text = estado,
                                    modifier = Modifier.padding(
                                        horizontal = 15.dp,
                                        vertical = 6.dp
                                    ),
                                    color = colorEstado,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            HorizontalDivider(
                                color = Color(0xFFD0E3FF)
                            )

                            Text(
                                text = "Ajuste rápido de inventario",
                                fontSize = 14.sp,
                                color = TextoDetalle
                            )

                            if (
                                inventarioViewModel.realizandoMovimiento
                            ) {

                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text(
                                    text = "Actualizando existencias...",
                                    fontSize = 12.sp,
                                    color = GrisDetalle
                                )
                            }

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(16.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                // ==================================
                                // BOTÓN -1
                                // ==================================

                                OutlinedButton(
                                    onClick = {

                                        scope.launch {

                                            val realizado =
                                                inventarioViewModel
                                                    .ajustarStockRemoto(
                                                        id = productoId,
                                                        diferencia = -1,
                                                        motivo = "ajuste"
                                                    )

                                            if (realizado) {

                                                mensaje =
                                                    "Se descontó 1 unidad correctamente."

                                                recargaHistorial++

                                            } else {

                                                mensaje =
                                                    inventarioViewModel
                                                        .errorMovimiento
                                                        ?: "No se pudo descontar la unidad."
                                            }
                                        }
                                    },

                                    enabled =
                                        producto.existencias > 0 &&
                                                !inventarioViewModel.realizandoMovimiento &&
                                                !inventarioViewModel.guardandoProducto,

                                    shape = RoundedCornerShape(13.dp)
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = null
                                    )

                                    Spacer(Modifier.width(5.dp))

                                    Text("-1")
                                }

                                // ==================================
                                // BOTÓN +1
                                // ==================================

                                Button(
                                    onClick = {

                                        scope.launch {

                                            val realizado =
                                                inventarioViewModel
                                                    .ajustarStockRemoto(
                                                        id = productoId,
                                                        diferencia = 1,
                                                        motivo = "ajuste"
                                                    )

                                            if (realizado) {

                                                mensaje =
                                                    "Se agregó 1 unidad correctamente."

                                                recargaHistorial++

                                            } else {

                                                mensaje =
                                                    inventarioViewModel
                                                        .errorMovimiento
                                                        ?: "No se pudo agregar la unidad."
                                            }
                                        }
                                    },

                                    enabled =
                                        !inventarioViewModel.realizandoMovimiento &&
                                                !inventarioViewModel.guardandoProducto,

                                    shape = RoundedCornerShape(13.dp),

                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AzulDetalle
                                    )
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null
                                    )

                                    Spacer(Modifier.width(5.dp))

                                    Text("+1")
                                }
                            }
                        }
                    }

                    // ==================================
                    // EDITAR PRODUCTO
                    // ==================================

                    Button(
                        onClick = {
                            inventarioViewModel.limpiarErrorProducto()
                            mostrarEdicion = true
                        },

                        enabled =
                            !inventarioViewModel.guardandoProducto &&
                                    !inventarioViewModel.realizandoMovimiento,

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(13.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulDetalle
                        )
                    ) {

                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text("Editar producto")
                    }

                    // ==================================
                    // HISTORIAL DEL PRODUCTO
                    // ==================================

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Historial de movimientos",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoDetalle,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                recargaHistorial++
                            },
                            enabled = !cargandoHistorial
                        ) {
                            Text("Actualizar")
                        }
                    }

                    if (cargandoHistorial) {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Cargando historial...",
                            fontSize = 12.sp,
                            color = GrisDetalle
                        )
                    }

                    if (errorHistorial != null) {

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFFFFF1F1),
                            shape = RoundedCornerShape(14.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = errorHistorial.orEmpty(),
                                    color = RojoDetalle,
                                    fontSize = 13.sp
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
                    }

                    if (
                        !cargandoHistorial &&
                        errorHistorial == null &&
                        movimientos.isEmpty()
                    ) {

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF6F9FF),
                            border = BorderStroke(
                                1.dp,
                                BordeDetalle
                            )
                        ) {

                            Text(
                                text = "Este producto todavía no tiene movimientos registrados.",
                                modifier = Modifier.padding(18.dp),
                                fontSize = 13.sp,
                                color = GrisDetalle
                            )
                        }
                    }

                    if (errorHistorial == null) {

                        movimientos.forEach { movimiento ->

                            TarjetaHistorialProducto(
                                movimiento = movimiento
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    // ==========================================
    // EDITAR PRODUCTO EN SUPABASE
    // ==========================================

    if (mostrarEdicion && producto != null) {

        DialogoEditarProductoRemoto(
            producto = producto,
            inventarioViewModel = inventarioViewModel,

            alCerrar = {
                mostrarEdicion = false
            },

            alGuardado = {
                mostrarEdicion = false

                mensaje = "Producto actualizado correctamente."

                recargaHistorial++
            }
        )
    }

    // ==========================================
    // MENSAJE DE CONFIRMACIÓN
    // ==========================================

    if (mensaje != null) {

        AlertDialog(
            onDismissRequest = {
                mensaje = null
            },

            title = {
                Text("Inventario")
            },

            text = {
                Text(mensaje.orEmpty())
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        mensaje = null
                    }
                ) {
                    Text("Aceptar")
                }
            }
        )
    }
}

// ==========================================
// TARJETA DEL HISTORIAL
// ==========================================

@Composable
private fun TarjetaHistorialProducto(
    movimiento: RegistroHistorial
) {

    val diferencia = movimiento.diferenciaStock

    val colorMovimiento = when {
        movimiento.esEntrada -> VerdeDetalle
        movimiento.esBaja -> RojoDetalle
        movimiento.esAjuste -> AzulDetalle
        movimiento.esCreacion -> VerdeDetalle
        else -> AzulDetalle
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BordeDetalle),
        shadowElevation = 2.dp
    ) {

        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(43.dp)
                    .background(
                        colorMovimiento.copy(alpha = 0.12f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = when {
                        movimiento.esEntrada ||
                                movimiento.esCreacion ->
                            Icons.Default.TrendingUp

                        movimiento.esBaja ->
                            Icons.Default.TrendingDown

                        else ->
                            Icons.Default.Edit
                    },
                    contentDescription = null,
                    tint = colorMovimiento
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(5.dp)
            ) {

                Text(
                    text = movimiento.titulo,
                    color = TextoDetalle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = movimiento.fecha,
                    color = GrisDetalle,
                    fontSize = 11.sp
                )

                Text(
                    text = movimiento.descripcionValores,
                    color = GrisDetalle,
                    fontSize = 12.sp
                )

                if (!movimiento.motivo.isNullOrBlank()) {

                    Text(
                        text = "Motivo: ${movimiento.motivo}",
                        color = GrisDetalle,
                        fontSize = 11.sp
                    )
                }
            }

            if (diferencia != null) {

                Text(
                    text = if (diferencia > 0) {
                        "+$diferencia"
                    } else {
                        "$diferencia"
                    },
                    color = colorMovimiento,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// ==========================================
// ENCABEZADO AZUL ORIGINAL
// ==========================================

@Composable
private fun EncabezadoDetalle(
    nombreProducto: String
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .background(
                Brush.linearGradient(
                    listOf(
                        AzulDetalle,
                        AzulOscuroDetalle
                    )
                )
            )
    ) {

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            val ancho = size.width
            val alto = size.height

            val onda = Path().apply {

                moveTo(0f, alto * 0.8f)

                cubicTo(
                    ancho * 0.3f,
                    alto * 0.6f,
                    ancho * 0.45f,
                    alto * 1.05f,
                    ancho * 0.68f,
                    alto * 0.8f
                )

                cubicTo(
                    ancho * 0.84f,
                    alto * 0.68f,
                    ancho * 0.9f,
                    alto * 0.8f,
                    ancho,
                    alto * 0.68f
                )

                lineTo(ancho, alto)
                lineTo(0f, alto)
                close()
            }

            drawPath(
                path = onda,
                color = Color(0xFF49A2FF).copy(
                    alpha = 0.45f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(18.dp),
            verticalArrangement = Arrangement.Bottom
        ) {

            Text(
                text = "Inventario",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Detalle de $nombreProducto",
                color = Color(0xFFE0EDFF),
                fontSize = 15.sp
            )
        }
    }
}

// ==========================================
// INFORMACIÓN GENERAL DEL PRODUCTO
// ==========================================

@Composable
private fun InformacionProducto(
    producto: Producto
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        color = Color.White,
        border = BorderStroke(
            1.dp,
            BordeDetalle
        ),
        shadowElevation = 3.dp
    ) {

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement =
                Arrangement.spacedBy(13.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .background(
                            Color(0xFFEAF3FF),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = AzulDetalle,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Column {

                    Text(
                        text = producto.nombre,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoDetalle
                    )

                    Text(
                        text = producto.presentacion,
                        fontSize = 15.sp,
                        color = GrisDetalle
                    )
                }
            }

            HorizontalDivider(
                color = BordeDetalle
            )

            FilaInformacion(
                etiqueta = "Nombre",
                valor = producto.nombre
            )

            FilaInformacion(
                etiqueta = "Presentación",
                valor = producto.presentacion
            )

            FilaInformacion(
                etiqueta = "Carpeta",
                valor = producto.carpeta
            )

            FilaInformacion(
                etiqueta = "Precio de compra",
                valor = formatoPrecio(producto.precioCompra)
            )

            FilaInformacion(
                etiqueta = "Precio de venta",
                valor = formatoPrecio(producto.precioVenta)
            )

            FilaInformacion(
                etiqueta = "Existencia actual",
                valor = "${producto.existencias} unidades"
            )

            FilaInformacion(
                etiqueta = "Última actualización",
                valor = producto.ultimaEntrada
            )
        }
    }
}

// ==========================================
// FILA DE INFORMACIÓN
// ==========================================

@Composable
private fun FilaInformacion(
    etiqueta: String,
    valor: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = etiqueta,
            color = GrisDetalle,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = valor,
            color = TextoDetalle,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
