package com.example.mi_pequeno_emprendedor.data.onboarding

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class FilaNegocio(val nombre: String? = null)

class OnboardingRepository(
    private val cliente: SupabaseClient = SupabaseConfig.client
) {

    /** true si el usuario autenticado todavía no tiene negocio. */
    suspend fun necesitaOnboarding(): Boolean =
        cliente.postgrest.rpc("mi_negocio")
            .decodeSingleOrNull<FilaNegocio>() == null

    suspend fun completarOnboarding(
        nombre: String,
        descripcion: String,
        direccion: String,
        fechaCreacion: String?,
        puntoVenta: Boolean,
        clasificacion: Int
    ) {
        cliente.postgrest.rpc(
            "completar_onboarding",
            buildJsonObject {
                put("p_nombre_negocio", nombre)
                put("p_descripcion", descripcion)
                put("p_direccion", direccion)
                put("p_fecha_creacion", fechaCreacion)
                put("p_punto_venta", puntoVenta)
                put("p_clasificacion", clasificacion)
            }
        )
    }
}
