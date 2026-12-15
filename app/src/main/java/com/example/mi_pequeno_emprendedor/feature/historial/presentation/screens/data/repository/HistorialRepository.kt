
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
)

interface HistorialRepository {
    suspend fun obtenerHistorial(): List<RegistroHistorial>
}

class HistorialRepositoryImpl(
    private val cliente: SupabaseClient = SupabaseConfig.client
) : HistorialRepository {
    override suspend fun obtenerHistorial(): List<RegistroHistorial> {
        return cliente.postgrest
            .rpc("mi_historial_producto")
            .decodeList<RegistroHistorial>()
    }
}
