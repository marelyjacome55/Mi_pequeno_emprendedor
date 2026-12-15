package com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.state

import androidx.compose.ui.graphics.Color
import com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.components.*

data class MojarraUiState(
    val isLoading: Boolean = true,
    val error: String? = null,

    // KPIs superiores
    val ingresosHoy: Double = 0.0,
    val porcentajeVsAyer: Int = 0, // Ej: 12 o -5
    val metaDiaria: Double = 1800.0,
    val porcentajeMeta: Float = 0f, // 0f a 1f
    val productoTopNombre: String = "Sin ventas",
    val productoTopUnidades: Int = 0,

    // Dinero de la semana (Lunes a Domingo)
    val ventasSemana: List<DiaMontoUi> = emptyList(),
    val maxValorSemana: Float = 2400f,

    // Top 5 productos de la semana
    val topProductos: List<ProductoTopUi> = emptyList(),

    // Formas de pago (de hoy o de la semana, configurado abajo con hoy y fallback a semana)
    val totalPagosDonut: Double = 0.0,
    val etiquetaTotalDonut: String = "hoy",
    val pagosDistribucion: List<PagoMetodoUi> = emptyList(),

    // Horarios del día
    val horarios: List<HorarioUi> = emptyList(),

    // Días con más clientes (transacciones por día L-D)
    val transaccionesPorDia: List<DiaClientesUi> = emptyList(),

    // Consejo dinámico
    val consejoMensaje: String = "Revisa lo que más vendes para surtirte mejor."
)

data class DiaMontoUi(
    val etiqueta: String, // "L", "M", "M", "J", "V", "S", "D"
    val monto: Float,
    val alcanzoMeta: Boolean
)

data class ProductoTopUi(
    val nombre: String,
    val cantidad: Int,
    val color: Color
)

data class PagoMetodoUi(
    val metodo: String,
    val porcentaje: Int,
    val monto: Double,
    val color: Color
)

data class HorarioUi(
    val turno: String, // "Mañana", "Tarde", "Noche"
    val porcentaje: Int,
    val alturaRelativa: Float,
    val monto: Double
)

data class DiaClientesUi(
    val etiqueta: String,
    val cantidad: Int,
    val esTop: Boolean
)