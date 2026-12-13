package com.example.mi_pequeno_emprendedor.ui.registro

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistroValidatorTest {

    private val formato = DateTimeFormatter.ofPattern("dd/MM/uuuu")

    private fun haceAnios(anios: Long) = LocalDate.now().minusYears(anios).format(formato)

    @Test
    fun `datos validos no producen errores`() {
        val errores = validarRegistro(
            nombre = "Ana María",
            apellido = "Pérez",
            nickname = "ana2026",
            fechaNacimiento = "15/03/2000",
            email = "ana.perez+1@correo.com.mx",
            password = "Secreta1!",
            confirmacionPassword = "Secreta1!"
        )
        assertFalse(errores.hayErrores)
    }

    @Test
    fun `campos vacios y correo invalido producen errores`() {
        val errores = validarRegistro(
            nombre = "",
            apellido = "",
            nickname = "",
            fechaNacimiento = "",
            email = "ana-sin-arroba",
            password = "123",
            confirmacionPassword = "123"
        )
        assertTrue(errores.hayErrores)
        assertEquals("Ingresa tu nombre", errores.nombre)
        assertEquals("Ingresa tu apellido", errores.apellido)
        assertEquals("Ingresa un nickname", errores.nickname)
        assertEquals("Ingresa tu fecha de nacimiento", errores.fechaNacimiento)
        assertEquals("Ingresa un correo válido", errores.email)
        assertEquals(
            "Mínimo 8 caracteres con mayúscula, minúscula, número y símbolo",
            errores.password
        )
    }

    @Test
    fun `nombre y apellido solo aceptan letras y espacios`() {
        val errores = validarRegistro(
            nombre = "Ana123",
            apellido = "Pérez2",
            nickname = "ana2026",
            fechaNacimiento = "15/03/2000",
            email = "ana@correo.com",
            password = "Secreta1!",
            confirmacionPassword = "Secreta1!"
        )
        assertEquals("Solo letras y espacios", errores.nombre)
        assertEquals("Solo letras y espacios", errores.apellido)
    }

    @Test
    fun `nickname solo acepta letras y numeros`() {
        val errores = validarRegistro(
            nombre = "Ana",
            apellido = "Pérez",
            nickname = "ana_1!",
            fechaNacimiento = "15/03/2000",
            email = "ana@correo.com",
            password = "Secreta1!",
            confirmacionPassword = "Secreta1!"
        )
        assertEquals("Solo letras y números", errores.nickname)
    }

    @Test
    fun `correo debe tener estructura valida`() {
        val invalido = validarRegistro(
            "Ana", "Pérez", "ana2026", "15/03/2000",
            "ana@correo", "Secreta1!", "Secreta1!"
        )
        assertEquals("Ingresa un correo válido", invalido.email)

        val valido = validarRegistro(
            "Ana", "Pérez", "ana2026", "15/03/2000",
            "ana.perez+etiqueta@sub.correo.com.mx", "Secreta1!", "Secreta1!"
        )
        assertNull(valido.email)
    }

    @Test
    fun `contrasena exige longitud y tipos de caracteres`() {
        assertEquals(
            "Mínimo 8 caracteres con mayúscula, minúscula, número y símbolo",
            errorPassword("secreta1")
        )
        assertEquals(
            "Mínimo 8 caracteres con mayúscula, minúscula, número y símbolo",
            errorPassword("SECRETA1!")
        )
        assertEquals(
            "Mínimo 8 caracteres con mayúscula, minúscula, número y símbolo",
            errorPassword("Secreta!")
        )
        assertNull(errorPassword("Secreta1!"))
    }

    @Test
    fun `fecha de nacimiento exige entre 18 y 100 anios`() {
        assertEquals("Debes tener al menos 18 años", errorFechaNacimiento(haceAnios(10)))
        assertEquals(
            "Ingresa una fecha válida (máximo 100 años)",
            errorFechaNacimiento(haceAnios(120))
        )
        assertNull(errorFechaNacimiento(haceAnios(18)))
        assertEquals("Ingresa tu fecha de nacimiento", errorFechaNacimiento(""))
        assertEquals("Usa una fecha válida dd/mm/aaaa", errorFechaNacimiento("31/02/2000"))
    }

    @Test
    fun `contrasenas distintas producen error`() {
        val errores = validarRegistro(
            nombre = "Ana",
            apellido = "Pérez",
            nickname = "ana2026",
            fechaNacimiento = "15/03/2000",
            email = "ana@correo.com",
            password = "Secreta1!",
            confirmacionPassword = "Secreta2!"
        )
        assertEquals("Las contraseñas no coinciden", errores.confirmacionPassword)
    }

    @Test
    fun `confirmacion vacia o distinta se marca`() {
        assertEquals(
            "Confirma tu contraseña",
            validarRegistro("Ana", "Pérez", "ana2026", "15/03/2000", "ana@correo.com", "Secreta1!", "")
                .confirmacionPassword
        )
        assertEquals("Las contraseñas no coinciden", errorConfirmacion("Secreta1!", "Secreta2!"))
        assertNull(errorConfirmacion("Secreta1!", ""))
    }

    @Test
    fun `fecha futura e invalida son rechazadas`() {
        assertNull(fechaAIso("01/01/2999"))
        assertNull(fechaAIso("31/02/2000"))
        assertEquals("2000-03-15", fechaAIso("15/03/2000"))
    }
}
