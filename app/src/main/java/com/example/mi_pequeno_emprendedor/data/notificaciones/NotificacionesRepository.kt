package com.example.mi_pequeno_emprendedor.data.notificaciones

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

@Serializable
data class Notificacion(
    val notificacion_id: Long,
    val titulo: String,
    val contenido: String,
    val fecha: String,
    val leida: Boolean = false,
    val origen_nombre: String? = null
)

interface NotificacionesRepository {
    suspend fun obtenerNotificaciones(): List<Notificacion>
}

class NotificacionesRepositoryImpl(
    private val cliente: SupabaseClient = SupabaseConfig.client
) : NotificacionesRepository {
    override suspend fun obtenerNotificaciones(): List<Notificacion> =
        cliente.postgrest.rpc("mis_notificaciones")
            .decodeList<Notificacion>()
}
