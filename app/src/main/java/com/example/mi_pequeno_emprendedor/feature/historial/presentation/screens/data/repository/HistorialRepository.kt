
package com.example.mi_pequeno_emprendedor.feature.historial.data.repository

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

@Serializable
data class RegistroHistorial(
    val historial_id: Long,
    val producto_id: Long,
    val nombre_producto: String,
    val fecha: String,
    val tipo_cambio: String,
    val valor_anterior: String? = null,
    val valor_nuevo: String? = null,
    val motivo: String? = null
) {
    val esStock: Boolean
        get() = tipo_cambio == "stock"

    val esEntrada: Boolean
        get() = esStock && motivo == "entrada"

    val esBaja: Boolean
        get() = esStock && motivo == "baja"

    val esAjuste: Boolean
        get() = esStock && !esEntrada && !esBaja

    val esCreacion: Boolean
        get() = tipo_cambio == "creacion"

    val esEdicion: Boolean
        get() = !esStock && !esCreacion

    val titulo: String
        get() = when {
            esEntrada -> "Entrada de mercancía"
            esBaja -> "Baja de mercancía"
            esAjuste -> "Ajuste de inventario"
            esCreacion -> "Producto registrado"
            tipo_cambio == "precio_venta" ->
                "Cambio de precio de venta"
            tipo_cambio == "precio_compra" ->
                "Cambio de precio de compra"
            tipo_cambio == "nombre" ->
                "Cambio de nombre"
            tipo_cambio == "cantidad" ->
                "Cambio de presentación"
            tipo_cambio == "edicion" ->
                "Edición de producto"
            else -> "Modificación de producto"
        }

    val descripcionValores: String
        get() {
            val anterior = valor_anterior ?: "Sin dato"
            val nuevo = valor_nuevo ?: "Sin dato"

            return when {
                esCreacion ->
                    "Existencias iniciales: $nuevo"

                esStock ->
                    "$anterior → $nuevo unidades"

                tipo_cambio == "precio_venta" ||
                        tipo_cambio == "precio_compra" ->
                    "$$anterior → $$nuevo"

                else ->
                    "$anterior → $nuevo"
            }
        }

    val diferenciaStock: Int?
        get() {
            if (!esStock) return null

            val anterior = valor_anterior?.toIntOrNull()
                ?: return null

            val nuevo = valor_nuevo?.toIntOrNull()
                ?: return null

            return nuevo - anterior
        }
}

class HistorialRepository(
    private val cliente: SupabaseClient = SupabaseConfig.client
) {
    suspend fun obtenerHistorial(): List<RegistroHistorial> {
        return cliente.postgrest
            .rpc("mi_historial_producto")
            .decodeList<RegistroHistorial>()
    }
}
