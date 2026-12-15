
package com.example.mi_pequeno_emprendedor.data.inicio

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class ResumenVentasHoy(
    val total_ventas_centavos: Long,
    val numero_ventas: Long,
    val ganancia_estimada_centavos: Long? = null
)

interface ResumenInicioRepository {
    suspend fun obtenerResumenHoy(): ResumenVentasHoy
    suspend fun obtenerUsuarioId(): Long?
    fun obtenerNombreUsuario(): String
}

class ResumenInicioRepositoryImpl(
    private val cliente: SupabaseClient = SupabaseConfig.client
) : ResumenInicioRepository {

    override suspend fun obtenerResumenHoy(): ResumenVentasHoy {
        return cliente.postgrest
            .rpc("mi_resumen_ventas_hoy")
            .decodeSingle<ResumenVentasHoy>()
    }

    override suspend fun obtenerUsuarioId(): Long? =
        cliente.postgrest
            .rpc("mi_usuario_id")
            .decodeAsOrNull<Long>()

    override fun obtenerNombreUsuario(): String =
        cliente.auth.currentUserOrNull()
            ?.userMetadata
            ?.get("nombre")
            ?.jsonPrimitive
            ?.contentOrNull
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "Usuario"
}
