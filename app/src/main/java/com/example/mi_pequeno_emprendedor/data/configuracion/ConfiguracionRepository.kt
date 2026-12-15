package com.example.mi_pequeno_emprendedor.data.configuracion

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

interface ConfiguracionRepository {
    suspend fun obtenerNotificacionesActivadas(): Boolean
    suspend fun actualizarNotificacionesActivadas(activa: Boolean)
    suspend fun obtener2faActivado(): Boolean
    suspend fun actualizar2fa(activa: Boolean)
}

class ConfiguracionRepositoryImpl(
    private val cliente: SupabaseClient = SupabaseConfig.client
) : ConfiguracionRepository {
    override suspend fun obtenerNotificacionesActivadas(): Boolean =
        cliente.postgrest.rpc("mi_notificaciones_activadas")
            .decodeAsOrNull<Boolean>()
            ?: true

    override suspend fun actualizarNotificacionesActivadas(activa: Boolean) {
        cliente.postgrest.rpc(
            "actualizar_notificaciones_activadas",
            buildJsonObject { put("p_activa", activa) }
        )
    }

    override suspend fun obtener2faActivado(): Boolean =
        cliente.postgrest.rpc("mi_2fa_activado")
            .decodeAsOrNull<Boolean>()
            ?: true

    override suspend fun actualizar2fa(activa: Boolean) {
        cliente.postgrest.rpc(
            "actualizar_2fa",
            buildJsonObject { put("p_activa", activa) }
        )
    }
}
