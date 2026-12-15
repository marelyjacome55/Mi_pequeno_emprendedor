package com.example.mi_pequeno_emprendedor.feature.estadisticas.data.repository

import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import com.example.mi_pequeno_emprendedor.feature.estadisticas.data.remote.dto.NegocioIdDto
import com.example.mi_pequeno_emprendedor.feature.estadisticas.data.remote.dto.VentaConDetalleDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

@Serializable
private data class UsuarioIdDto(
    @SerialName("Usuario_id")
    val usuarioId: Long
)

class EstadisticasRepository(
    private val supabase: SupabaseClient = SupabaseConfig.client
) {
    /**
     * Resuelve el Negocio_id a partir de la sesión activa en Supabase Auth.
     */
    suspend fun obtenerNegocioIdDeSesionActual(): Long? {
        val authUserId = supabase.auth.currentUserOrNull()?.id ?: return null

        val usuario = supabase.from("Usuario")
            .select(columns = Columns.list("Usuario_id")) {
                filter {
                    eq("auth_user_id", authUserId)
                }
                limit(1)
            }
            .decodeList<UsuarioIdDto>()
            .firstOrNull() ?: return null

        val negocio = supabase.from("Negocio")
            .select(columns = Columns.list("Negocio_id")) {
                filter {
                    eq("usuario_id", usuario.usuarioId)
                }
                limit(1)
            }
            .decodeList<NegocioIdDto>()
            .firstOrNull()

        return negocio?.negocioId
    }

    /**
     * Trae todas las ventas desde el lunes de esta semana (o ayer) junto con detalle_venta.
     */
    suspend fun obtenerVentasSemanaYComparativa(negocioId: Long): List<VentaConDetalleDto> {
        val hoy = LocalDate.now()
        val inicioSemana = hoy.minusDays(30)
        val ayer = hoy.minusDays(1)
        val fechaInicioConsulta = minOf(inicioSemana, ayer)

        val inicioIso = fechaInicioConsulta.atStartOfDay().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

        return supabase.from("Venta")
            .select(
                columns = Columns.raw(
                    """
                    "Venta_id",
                    "Monto Total",
                    "Fecha",
                    "Metodo de pago",
                    detalle_venta(
                        nombre_producto,
                        cantidad_vendida
                    )
                    """.trimIndent()
                )
            ) {
                filter {
                    eq("negocio_id", negocioId)
                    gte("Fecha", inicioIso)
                }
            }
            .decodeList<VentaConDetalleDto>()
    }
}