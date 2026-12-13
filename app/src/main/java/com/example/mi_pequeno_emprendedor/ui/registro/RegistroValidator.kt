package com.example.mi_pequeno_emprendedor.ui.registro

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

data class ErroresRegistro(
    val nombre: String? = null,
    val apellido: String? = null,
    val nickname: String? = null,
    val fechaNacimiento: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmacionPassword: String? = null
) {
    val hayErrores: Boolean
        get() = listOf(nombre, apellido, nickname, fechaNacimiento, email, password, confirmacionPassword)
            .any { it != null }
}

private val FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)
private val REGEX_SOLO_LETRAS_ESPACIOS = Regex("^[\\p{L} ]+$")
private val REGEX_ALFANUMERICO = Regex("^[\\p{L}\\p{N}]+$")
private val REGEX_EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

/** Convierte dd/MM/aaaa a ISO (aaaa-MM-dd). Devuelve null si la fecha no es válida o es futura. */
fun fechaAIso(fecha: String): String? = runCatching {
    LocalDate.parse(fecha.trim(), FORMATO_FECHA)
}.getOrNull()
    ?.takeIf { !it.isAfter(LocalDate.now()) }
    ?.toString()

/** Error de confirmación mientras se escribe: vacío no marca error, distinto sí. */
fun errorConfirmacion(password: String, confirmacion: String): String? =
    if (confirmacion.isBlank() || confirmacion == password) null else "Las contraseñas no coinciden"

/** La fecha debe ser válida y la persona debe tener entre 18 y 100 años. */
fun errorFechaNacimiento(fecha: String): String? {
    if (fecha.isBlank()) return "Ingresa tu fecha de nacimiento"
    val local = fechaAIso(fecha)?.let(LocalDate::parse)
        ?: return "Usa una fecha válida dd/mm/aaaa"
    val edad = Period.between(local, LocalDate.now()).years
    return when {
        edad < 18 -> "Debes tener al menos 18 años"
        edad > 100 -> "Ingresa una fecha válida (máximo 100 años)"
        else -> null
    }
}

/** Mínimo 8 caracteres, con mayúscula, minúscula, número y símbolo. */
fun errorPassword(password: String): String? {
    val cumple = password.length >= 8 &&
            password.any { it.isLowerCase() } &&
            password.any { it.isUpperCase() } &&
            password.any { it.isDigit() } &&
            password.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    return if (cumple) null else "Mínimo 8 caracteres con mayúscula, minúscula, número y símbolo"
}

fun validarRegistro(
    nombre: String,
    apellido: String,
    nickname: String,
    fechaNacimiento: String,
    email: String,
    password: String,
    confirmacionPassword: String
) = ErroresRegistro(
    nombre = when {
        nombre.isBlank() -> "Ingresa tu nombre"
        !REGEX_SOLO_LETRAS_ESPACIOS.matches(nombre.trim()) -> "Solo letras y espacios"
        else -> null
    },
    apellido = when {
        apellido.isBlank() -> "Ingresa tu apellido"
        !REGEX_SOLO_LETRAS_ESPACIOS.matches(apellido.trim()) -> "Solo letras y espacios"
        else -> null
    },
    nickname = when {
        nickname.isBlank() -> "Ingresa un nickname"
        !REGEX_ALFANUMERICO.matches(nickname.trim()) -> "Solo letras y números"
        else -> null
    },
    fechaNacimiento = errorFechaNacimiento(fechaNacimiento),
    email = if (REGEX_EMAIL.matches(email.trim())) null else "Ingresa un correo válido",
    password = errorPassword(password),
    confirmacionPassword = when {
        confirmacionPassword.isBlank() -> "Confirma tu contraseña"
        else -> errorConfirmacion(password, confirmacionPassword)
    }
)
