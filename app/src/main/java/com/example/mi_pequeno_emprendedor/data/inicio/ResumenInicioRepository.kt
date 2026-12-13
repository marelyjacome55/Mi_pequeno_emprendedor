
package com.example.mi_pequeno_emprendedor.data.inicio

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

@Serializable
data class ResumenVentasHoy(
    val total_ventas_centavos: Long,
    val numero_ventas: Long,
    val ganancia_estimada_centavos: Long? = null
)

class ResumenInicioRepository {

    suspend fun obtenerResumenHoy(): ResumenVentasHoy {
        return SupabaseConfig.client.postgrest
            .rpc("mi_resumen_ventas_hoy")
            .decodeSingle<ResumenVentasHoy>()
    }

    suspend fun obtenerUsuarioId(): Long? =
        SupabaseConfig.client.postgrest
            .rpc("mi_usuario_id")
            .decodeAsOrNull<Long>()
}
