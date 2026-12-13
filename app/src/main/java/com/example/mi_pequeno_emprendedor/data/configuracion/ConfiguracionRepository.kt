package com.example.mi_pequeno_emprendedor.data.configuracion

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ConfiguracionRepository(
    private val cliente: SupabaseClient = SupabaseConfig.client
) {
    suspend fun obtenerNotificacionesActivadas(): Boolean =
        cliente.postgrest.rpc("mi_notificaciones_activadas")
            .decodeAsOrNull<Boolean>()
            ?: true

    suspend fun actualizarNotificacionesActivadas(activa: Boolean) {
        cliente.postgrest.rpc(
            "actualizar_notificaciones_activadas",
            buildJsonObject { put("p_activa", activa) }
        )
    }

    suspend fun obtener2faActivado(): Boolean =
        cliente.postgrest.rpc("mi_2fa_activado")
            .decodeAsOrNull<Boolean>()
            ?: true

    suspend fun actualizar2fa(activa: Boolean) {
        cliente.postgrest.rpc(
            "actualizar_2fa",
            buildJsonObject { put("p_activa", activa) }
        )
    }
}
