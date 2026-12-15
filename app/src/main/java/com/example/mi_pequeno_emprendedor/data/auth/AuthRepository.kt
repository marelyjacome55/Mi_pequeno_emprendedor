
package com.example.mi_pequeno_emprendedor.data.auth

import com.example.mi_pequeno_emprendedor.BuildConfig
import com.example.mi_pequeno_emprendedor.core.supabase.SupabaseConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.OtpVerifyResult
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

@Serializable
private data class CorreoRow(val correo: String)

/** La cuenta existe pero el correo aún no está confirmado. */
class CorreoNoConfirmadoException(val correo: String) : Exception("Correo no confirmado")

enum class ModoVerificacion { REGISTRO, LOGIN }

sealed interface ResultadoInicioSesion {
    data object SesionIniciada : ResultadoInicioSesion
    data class CodigoEnviado(val correo: String) : ResultadoInicioSesion
}

interface AuthRepository {
    suspend fun registrar(
        correo: String,
        contrasena: String,
        nombre: String,
        apellido: String,
        nickname: String,
        fechaNacimiento: String
    ): Boolean

    suspend fun nicknameDisponible(nickname: String): Boolean
    suspend fun iniciarSesion(nickname: String, contrasena: String)
    suspend fun iniciarSesionConCodigo(nickname: String, contrasena: String): ResultadoInicioSesion
    suspend fun cambiarContrasena(actual: String, nueva: String)
    suspend fun verificarCorreo(
        correo: String,
        codigo: String,
        modo: ModoVerificacion = ModoVerificacion.REGISTRO
    ): Boolean
    suspend fun reenviarCodigo(
        correo: String,
        modo: ModoVerificacion = ModoVerificacion.REGISTRO
    )
    fun haySesionActiva(): Boolean
    suspend fun cerrarSesion()
    suspend fun cerrarSesionLocal()
    fun tokenActual(): String?
    suspend fun cerrarSesionServidor(accessToken: String)
}

class AuthRepositoryImpl(
    private val cliente: SupabaseClient = SupabaseConfig.client
) : AuthRepository {

    /** Registra una cuenta y devuelve true si se creó una sesión inmediatamente. */
    override suspend fun registrar(
        correo: String,
        contrasena: String,
        nombre: String,
        apellido: String,
        nickname: String,
        fechaNacimiento: String
    ): Boolean {
        cliente.auth.signUpWith(Email) {
            email = correo
            password = contrasena
            data = buildJsonObject {
                put("nombre", nombre)
                put("apellido", apellido)
                put("nickname", nickname)
                put("fecha_nacimiento", fechaNacimiento)
            }
        }

        return cliente.auth.currentSessionOrNull() != null
    }

    override suspend fun nicknameDisponible(nickname: String): Boolean =
        emailPorNickname(nickname) == null

    override suspend fun iniciarSesion(nickname: String, contrasena: String) {
        val correo = emailPorNickname(nickname)
            ?: throw IllegalArgumentException(
                "Nickname o contraseña incorrectos"
            )

        try {
            cliente.auth.signInWith(Email) {
                email = correo
                password = contrasena
            }
        } catch (e: Exception) {
            if (e.message?.contains("not confirmed", ignoreCase = true) == true) {
                throw CorreoNoConfirmadoException(correo)
            }
            throw e
        }
    }

    /** Valida nickname/contraseña y, según la preferencia 2FA, envía el código o inicia sesión. */
    override suspend fun iniciarSesionConCodigo(
        nickname: String,
        contrasena: String
    ): ResultadoInicioSesion {
        val correo = emailPorNickname(nickname)
            ?: throw IllegalArgumentException("Nickname o contraseña incorrectos")

        try {
            cliente.auth.signInWith(Email) {
                email = correo
                password = contrasena
            }
        } catch (e: Exception) {
            if (e.message?.contains("not confirmed", ignoreCase = true) == true) {
                throw CorreoNoConfirmadoException(correo)
            }
            throw e
        }

        val dobleFactor = runCatching {
            cliente.postgrest.rpc("mi_2fa_activado")
                .decodeAsOrNull<Boolean>()
                ?: true
        }.getOrDefault(true)

        if (!dobleFactor) {
            return ResultadoInicioSesion.SesionIniciada
        }

        try {
            cliente.auth.signInWith(OTP) {
                email = correo
                createUser = false
            }
        } catch (e: Exception) {
            runCatching { cliente.auth.clearSession() }
            throw IllegalStateException("No se pudo enviar el código de verificación")
        }

        runCatching { cliente.auth.clearSession() }
        return ResultadoInicioSesion.CodigoEnviado(correo)
    }

    override suspend fun cambiarContrasena(actual: String, nueva: String) {
        val correo = cliente.auth.currentUserOrNull()?.email
            ?: throw IllegalStateException("No hay una sesión activa")

        cliente.auth.signInWith(Email) {
            email = correo
            password = actual
        }

        cliente.auth.updateUser {
            password = nueva
        }
    }

    override suspend fun verificarCorreo(
        correo: String,
        codigo: String,
        modo: ModoVerificacion
    ): Boolean {
        val tipo = if (modo == ModoVerificacion.LOGIN) {
            OtpType.Email.MAGIC_LINK
        } else {
            OtpType.Email.SIGNUP
        }
        return cliente.auth.verifyEmailOtp(
            type = tipo,
            email = correo,
            token = codigo
        ) is OtpVerifyResult.Authenticated
    }

    override suspend fun reenviarCodigo(
        correo: String,
        modo: ModoVerificacion
    ) {
        if (modo == ModoVerificacion.LOGIN) {
            // El endpoint de resend no admite "magiclink"; se pide un OTP nuevo.
            cliente.auth.signInWith(OTP) {
                email = correo
                createUser = false
            }
        } else {
            cliente.auth.resendEmail(OtpType.Email.SIGNUP, correo)
        }
    }

    /** Comprueba si Supabase tiene una sesión activa. */
    override fun haySesionActiva(): Boolean {
        return cliente.auth.currentSessionOrNull() != null
    }

    /** Cierra la sesión actual, limpiando la sesión local aunque falle la red. */
    override suspend fun cerrarSesion() {
        try {
            cliente.auth.signOut()
        } finally {
            runCatching { cliente.auth.clearSession() }
        }
    }

    /** Limpia la sesión del dispositivo sin esperar al servidor. */
    override suspend fun cerrarSesionLocal() {
        cliente.auth.clearSession()
    }

    /** Token de acceso actual, para cerrar la sesión en el servidor en segundo plano. */
    override fun tokenActual(): String? = cliente.auth.currentSessionOrNull()?.accessToken

    /** Revoca la sesión en Supabase sin bloquear la navegación. */
    override suspend fun cerrarSesionServidor(accessToken: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                val conexion = URL(
                    "${BuildConfig.SUPABASE_URL.trimEnd('/')}/auth/v1/logout?scope=local"
                ).openConnection() as HttpURLConnection
                conexion.requestMethod = "POST"
                conexion.setRequestProperty("apikey", BuildConfig.SUPABASE_KEY)
                conexion.setRequestProperty("Authorization", "Bearer $accessToken")
                conexion.doOutput = true
                conexion.outputStream.use { it.write("{}".toByteArray()) }
                conexion.responseCode
                conexion.disconnect()
            }
        }
    }

    private suspend fun emailPorNickname(nickname: String): String? =
        cliente.postgrest.rpc(
            "email_por_nickname",
            buildJsonObject {
                put("nick", nickname)
            }
        ).decodeSingleOrNull<CorreoRow>()?.correo
}
