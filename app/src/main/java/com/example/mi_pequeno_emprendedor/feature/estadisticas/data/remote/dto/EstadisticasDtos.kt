package com.example.mi_pequeno_emprendedor.feature.estadisticas.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NegocioIdDto(
    @SerialName("Negocio_id")
    val negocioId: Long
)

@Serializable
data class VentaConDetalleDto(
    @SerialName("Venta_id")
    val ventaId: Long,
    @SerialName("Monto Total")
    val montoTotal: Long? = 0L,
    @SerialName("Fecha")
    val fecha: String? = null,
    @SerialName("Metodo de pago")
    val metodoPago: String? = null,
    @SerialName("detalle_venta")
    val detalles: List<DetalleVentaStatsDto> = emptyList()
)

@Serializable
data class DetalleVentaStatsDto(
    @SerialName("nombre_producto")
    val nombreProducto: String,
    @SerialName("cantidad_vendida")
    val cantidadVendida: Double
)