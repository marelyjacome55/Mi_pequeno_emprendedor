package com.example.mi_pequeno_emprendedor.data.repository

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
data class NegocioDetalle(
    val nombre: String = "",
    val descripcion: String? = null,
    val direccion: String? = null,
    val fecha_creacion: String? = null,
    val punto_venta: Boolean = false
)

interface NegocioRepository {
    suspend fun obtenerNegocio(): NegocioDetalle?
    suspend fun actualizarNegocio(
        nombre: String,
        descripcion: String,
        direccion: String,
        fechaCreacion: String?,
        puntoVenta: Boolean
    )
}

class NegocioRepositoryImpl(
    private val cliente: SupabaseClient = SupabaseConfig.client
) : NegocioRepository {
    override suspend fun obtenerNegocio(): NegocioDetalle? =
        cliente.postgrest.rpc("mi_negocio_detalle")
            .decodeSingleOrNull<NegocioDetalle>()

    override suspend fun actualizarNegocio(
        nombre: String,
        descripcion: String,
        direccion: String,
        fechaCreacion: String?,
        puntoVenta: Boolean
    ) {
        cliente.postgrest.rpc(
            "actualizar_negocio",
            buildJsonObject {
                put("p_nombre", nombre)
                put("p_descripcion", descripcion)
                put("p_direccion", direccion)
                put("p_fecha_creacion", fechaCreacion)
                put("p_punto_venta", puntoVenta)
            }
        )
    }
}
