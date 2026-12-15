package com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mi_pequeno_emprendedor.feature.estadisticas.data.remote.dto.VentaConDetalleDto
import com.example.mi_pequeno_emprendedor.feature.estadisticas.data.repository.EstadisticasRepository
import com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.components.*
import com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.state.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToInt

// Cambia únicamente la firma de la clase y el método de carga en EstadisticasViewModel.kt:
class EstadisticasViewModel(
    private val repository: EstadisticasRepository = EstadisticasRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MojarraUiState())
    val uiState: StateFlow<MojarraUiState> = _uiState.asStateFlow()

    fun cargarEstadisticasMojarra(metaDiaria: Double = 1800.0) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, metaDiaria = metaDiaria) }
            try {
                val negocioId = repository.obtenerNegocioIdDeSesionActual()
                if (negocioId == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "No se encontró un negocio vinculado a tu cuenta."
                        )
                    }
                    return@launch
                }

                val ventas = repository.obtenerVentasSemanaYComparativa(negocioId)
                _uiState.value = procesarVentasMojarra(ventas, metaDiaria)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar estadísticas: ${e.message}"
                    )
                }
            }
        }
    }

    private fun procesarVentasMojarra(
        ventas: List<VentaConDetalleDto>,
        metaDiaria: Double
    ): MojarraUiState {
        val hoy = LocalDate.now()
        val ayer = hoy.minusDays(1)
        val inicioSemana = hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        // Parsear fechas de forma segura (timestamp without time zone de Postgres)
        val ventasConFecha = ventas.mapNotNull { venta ->
            val ldt = parsearFechaPostgres(venta.fecha) ?: return@mapNotNull null
            venta to ldt
        }

        val ventasHoy = ventasConFecha.filter { it.second.toLocalDate() == hoy }
        val ventasAyer = ventasConFecha.filter { it.second.toLocalDate() == ayer }
        val ventasSemanaActual = ventasConFecha.filter { !it.second.toLocalDate().isBefore(inicioSemana) }

        // 1. KPIs superiores: Ingresos hoy vs ayer y meta
        val ingresosHoy = ventasHoy.sumOf { (it.first.montoTotal ?: 0L).toDouble() }
        val ingresosAyer = ventasAyer.sumOf { (it.first.montoTotal ?: 0L).toDouble() }

        val porcentajeVsAyer = when {
            ingresosAyer > 0.0 -> (((ingresosHoy - ingresosAyer) / ingresosAyer) * 100).roundToInt()
            ingresosHoy > 0.0 -> 100
            else -> 0
        }

        val porcentajeMeta = if (metaDiaria > 0.0) (ingresosHoy / metaDiaria).toFloat() else 0f

        // Producto top (prioriza ventas de hoy; si hoy no hay, usa el de la semana)
        val baseTopKpi = ventasHoy.ifEmpty { ventasSemanaActual }
        val conteoProductosKpi = mutableMapOf<String, Int>()
        baseTopKpi.forEach { (venta, _) ->
            venta.detalles.forEach { det ->
                conteoProductosKpi[det.nombreProducto] =
                    (conteoProductosKpi[det.nombreProducto] ?: 0) + det.cantidadVendida.roundToInt()
            }
        }
        val mejorProductoKpi = conteoProductosKpi.maxByOrNull { it.value }

        // 2. Dinero de la semana (Lunes a Domingo)
        val diasOrden = listOf(
            DayOfWeek.MONDAY to "L",
            DayOfWeek.TUESDAY to "M",
            DayOfWeek.WEDNESDAY to "M",
            DayOfWeek.THURSDAY to "J",
            DayOfWeek.FRIDAY to "V",
            DayOfWeek.SATURDAY to "S",
            DayOfWeek.SUNDAY to "D"
        )

        val montosPorDia = diasOrden.map { (dayOfWeek, letra) ->
            val montoDia = ventasSemanaActual
                .filter { it.second.dayOfWeek == dayOfWeek }
                .sumOf { (it.first.montoTotal ?: 0L).toDouble() }
                .toFloat()
            DiaMontoUi(
                etiqueta = letra,
                monto = montoDia,
                alcanzoMeta = montoDia >= metaDiaria.toFloat() && montoDia > 0f
            )
        }
        val picoSemana = montosPorDia.maxOfOrNull { it.monto } ?: 0f
        val maxEscalaGrafica = maxOf(metaDiaria.toFloat() * 1.3f, picoSemana * 1.15f, 100f)

        // 3. Top 5 productos de toda la semana
        val paletaProductos = listOf(
            AzulBarraFuerte,
            CoralSuave,
            AzulBarraSuave,
            AmarilloSol,
            MoradoPastel
        )
        val conteoSemana = mutableMapOf<String, Int>()
        ventasSemanaActual.forEach { (venta, _) ->
            venta.detalles.forEach { det ->
                conteoSemana[det.nombreProducto] =
                    (conteoSemana[det.nombreProducto] ?: 0) + det.cantidadVendida.roundToInt()
            }
        }
        val top5Productos = conteoSemana.entries
            .sortedByDescending { it.value }
            .take(5)
            .mapIndexed { index, entry ->
                ProductoTopUi(
                    nombre = entry.key,
                    cantidad = entry.value,
                    color = paletaProductos[index % paletaProductos.size]
                )
            }

        // 4. Formas de pago (si hay ventas hoy muestra "hoy", si no, muestra "semana")
        val usarHoyParaDonut = ventasHoy.isNotEmpty()
        val fuentePagos = if (usarHoyParaDonut) ventasHoy else ventasSemanaActual
        val totalDonut = fuentePagos.sumOf { (it.first.montoTotal ?: 0L).toDouble() }

        var montoEfectivo = 0.0
        var montoTransferencia = 0.0
        var montoTarjeta = 0.0

        fuentePagos.forEach { (venta, _) ->
            val monto = (venta.montoTotal ?: 0L).toDouble()
            val metodo = venta.metodoPago?.lowercase()?.trim().orEmpty()
            when {
                metodo.contains("efectivo") -> montoEfectivo += monto
                metodo.contains("transfer") -> montoTransferencia += monto
                metodo.contains("tarjeta") -> montoTarjeta += monto
                else -> montoEfectivo += monto
            }
        }

        val listaPagos = if (totalDonut > 0.0) {
            listOf(
                PagoMetodoUi(
                    metodo = "Efectivo",
                    porcentaje = ((montoEfectivo / totalDonut) * 100).roundToInt(),
                    monto = montoEfectivo,
                    color = AzulBarraFuerte
                ),
                PagoMetodoUi(
                    metodo = "Transferencia",
                    porcentaje = ((montoTransferencia / totalDonut) * 100).roundToInt(),
                    monto = montoTransferencia,
                    color = CoralSuave
                ),
                PagoMetodoUi(
                    metodo = "Tarjeta",
                    porcentaje = ((montoTarjeta / totalDonut) * 100).roundToInt(),
                    monto = montoTarjeta,
                    color = VerdeMenta
                )
            )
        } else {
            emptyList()
        }

        // 5. Horarios del día (Mañana: 05-11h, Tarde: 12-18h, Noche: 19-04h)
        var montoManana = 0.0
        var montoTarde = 0.0
        var montoNoche = 0.0

        fuentePagos.forEach { (venta, ldt) ->
            val monto = (venta.montoTotal ?: 0L).toDouble()
            when (ldt.hour) {
                in 5..11 -> montoManana += monto
                in 12..18 -> montoTarde += monto
                else -> montoNoche += monto
            }
        }
        val totalHorarios = montoManana + montoTarde + montoNoche
        val maxHorario = maxOf(montoManana, montoTarde, montoNoche, 1.0)

        val listaHorarios = listOf(
            HorarioUi(
                turno = "Mañana",
                porcentaje = if (totalHorarios > 0) ((montoManana / totalHorarios) * 100).roundToInt() else 0,
                alturaRelativa = if (totalHorarios > 0) (montoManana / maxHorario).toFloat().coerceIn(0.15f, 1f) else 0.15f,
                monto = montoManana
            ),
            HorarioUi(
                turno = "Tarde",
                porcentaje = if (totalHorarios > 0) ((montoTarde / totalHorarios) * 100).roundToInt() else 0,
                alturaRelativa = if (totalHorarios > 0) (montoTarde / maxHorario).toFloat().coerceIn(0.15f, 1f) else 0.15f,
                monto = montoTarde
            ),
            HorarioUi(
                turno = "Noche",
                porcentaje = if (totalHorarios > 0) ((montoNoche / totalHorarios) * 100).roundToInt() else 0,
                alturaRelativa = if (totalHorarios > 0) (montoNoche / maxHorario).toFloat().coerceIn(0.15f, 1f) else 0.15f,
                monto = montoNoche
            )
        )

        // 6. Días con más clientes (conteo de transacciones por día L-D)
        val conteosPorDia = diasOrden.map { (dayOfWeek, letra) ->
            val count = ventasSemanaActual.count { it.second.dayOfWeek == dayOfWeek }
            letra to count
        }
        val maxClientesDia = conteosPorDia.maxOfOrNull { it.second } ?: 0
        val listaClientesDias = conteosPorDia.map { (letra, count) ->
            DiaClientesUi(
                etiqueta = letra,
                cantidad = count,
                esTop = count == maxClientesDia && count > 0
            )
        }

        // Consejo dinámico según los datos reales
        val consejo = if (top5Productos.isNotEmpty()) {
            "Tu producto estrella de la semana es ${top5Productos.first().nombre} (${top5Productos.first().cantidad} uds). Asegúrate de tener suficiente stock."
        } else {
            "Registra tus ventas del día para ver tus productos estrella y comparar contra tu meta."
        }

        return MojarraUiState(
            isLoading = false,
            error = null,
            ingresosHoy = ingresosHoy,
            porcentajeVsAyer = porcentajeVsAyer,
            metaDiaria = metaDiaria,
            porcentajeMeta = porcentajeMeta,
            productoTopNombre = mejorProductoKpi?.key ?: "Sin datos",
            productoTopUnidades = mejorProductoKpi?.value ?: 0,
            ventasSemana = montosPorDia,
            maxValorSemana = maxEscalaGrafica,
            topProductos = top5Productos,
            totalPagosDonut = totalDonut,
            etiquetaTotalDonut = if (usarHoyParaDonut) "hoy" else "semana",
            pagosDistribucion = listaPagos,
            horarios = listaHorarios,
            transaccionesPorDia = listaClientesDias,
            consejoMensaje = consejo
        )
    }

    private fun parsearFechaPostgres(fechaRaw: String?): LocalDateTime? {
        if (fechaRaw.isNullOrBlank()) return null
        return try {
            // Soporta tanto "2026-12-14T15:30:00" como "2026-12-14 15:30:00.12345"
            val limpia = fechaRaw.replace(" ", "T").substringBefore("+").substringBefore("Z")
            LocalDateTime.parse(limpia, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        } catch (_: Exception) {
            try {
                LocalDate.parse(fechaRaw.take(10)).atStartOfDay()
            } catch (_: Exception) {
                null
            }
        }
    }
}