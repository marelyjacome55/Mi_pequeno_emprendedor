
package com.example.mi_pequeno_emprendedor.feature.configuracion.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.example.mi_pequeno_emprendedor.core.di.AppContainer
import com.example.mi_pequeno_emprendedor.data.auth.AuthRepository
import com.example.mi_pequeno_emprendedor.data.configuracion.ConfiguracionRepository
import com.example.mi_pequeno_emprendedor.ui.components.NavegacionInferior
import com.example.mi_pequeno_emprendedor.ui.registro.errorConfirmacion
import com.example.mi_pequeno_emprendedor.ui.registro.errorPassword

private val AzulSeguridad = Color(0xFF0057CE)
private val TextoSeguridad = Color(0xFF0808AE)
private val GrisSeguridad = Color(0xFF667092)
private val FondoSeguridad = Color.White
private val BordeSeguridad = Color(0xFFDCE3EF)
private val FondoAzulSeguridad = Color(0xFFE5F0FF)
private val RojoSeguridad = Color(0xFFFD0B33)

@Composable
fun SeguridadScreen(
    modifier: Modifier = Modifier,
    alVolver: () -> Unit = {},
    alCambiarSeccion: (String) -> Unit = {},
    alAbrirNotificaciones: () -> Unit = {},
    configuracionRepository: ConfiguracionRepository = AppContainer.configuracionRepository,
    authRepository: AuthRepository = AppContainer.authRepository
) {
    val scope = rememberCoroutineScope()

    var dobleFactor by remember { mutableStateOf(true) }
    var cargando2fa by remember { mutableStateOf(true) }
    var guardando2fa by remember { mutableStateOf(false) }

    var contrasenaActual by rememberSaveable { mutableStateOf("") }
    var nuevaContrasena by rememberSaveable { mutableStateOf("") }
    var confirmarContrasena by rememberSaveable { mutableStateOf("") }

    var errorContrasena by rememberSaveable { mutableStateOf("") }
    var guardandoContrasena by remember { mutableStateOf(false) }
    var mostrarConfirmacionContrasena by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        dobleFactor = runCatching {
            configuracionRepository.obtener2faActivado()
        }.getOrDefault(true)
        cargando2fa = false
    }

    fun cambiar2fa(activa: Boolean) {
        if (guardando2fa) return
        val anterior = dobleFactor
        dobleFactor = activa
        guardando2fa = true
        scope.launch {
            try {
                configuracionRepository.actualizar2fa(activa)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                dobleFactor = anterior
            } finally {
                guardando2fa = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .background(FondoSeguridad)
    ) {
        EncabezadoSeguridad(
            alVolver = alVolver,
            alAbrirNotificaciones = alAbrirNotificaciones
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Seguridad",
                color = TextoSeguridad,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Administra el acceso y la seguridad de tu cuenta.",
                color = GrisSeguridad,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(25.dp))

            // VERIFICACIÓN EN DOS PASOS
            Text(
                text = "Verificación en dos pasos",
                color = TextoSeguridad,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Pide un código al iniciar sesión además de tu contraseña.",
                color = GrisSeguridad,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        FondoAzulSeguridad,
                        RoundedCornerShape(13.dp)
                    )
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "2FA con correo",
                        color = TextoSeguridad,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (dobleFactor) {
                            "Se pedirá un código de 6 dígitos al iniciar sesión."
                        } else {
                            "No se pedirá código al iniciar sesión."
                        },
                        color = GrisSeguridad,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = dobleFactor,
                    onCheckedChange = { cambiar2fa(it) },
                    enabled = !cargando2fa && !guardando2fa
                )
            }

            Spacer(Modifier.height(30.dp))

            HorizontalDivider(color = BordeSeguridad)

            Spacer(Modifier.height(25.dp))

            // CAMBIO DE CONTRASEÑA
            Text(
                text = "Contraseña",
                color = TextoSeguridad,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Utiliza una contraseña segura para proteger tu cuenta.",
                color = GrisSeguridad,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(16.dp))

            CampoSeguridad(
                etiqueta = "Contraseña actual",
                valor = contrasenaActual,
                alCambiar = {
                    contrasenaActual = it
                    errorContrasena = ""
                },
                placeholder = "Ingresa tu contraseña actual",
                tipo = KeyboardType.Password,
                esContrasena = true
            )

            Spacer(Modifier.height(14.dp))

            CampoSeguridad(
                etiqueta = "Nueva contraseña",
                valor = nuevaContrasena,
                alCambiar = {
                    nuevaContrasena = it
                    errorContrasena = ""
                },
                placeholder = "Ingresa una nueva contraseña",
                tipo = KeyboardType.Password,
                esContrasena = true
            )

            Spacer(Modifier.height(14.dp))

            CampoSeguridad(
                etiqueta = "Confirmar nueva contraseña",
                valor = confirmarContrasena,
                alCambiar = {
                    confirmarContrasena = it
                    errorContrasena = ""
                },
                placeholder = "Confirma tu nueva contraseña",
                tipo = KeyboardType.Password,
                esContrasena = true
            )

            errorConfirmacion(nuevaContrasena, confirmarContrasena)?.let { aviso ->
                Text(
                    aviso,
                    color = RojoSeguridad,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (errorContrasena.isNotEmpty()) {
                Text(
                    errorContrasena,
                    color = RojoSeguridad,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    val coinciden = confirmarContrasena.isNotBlank() &&
                            confirmarContrasena == nuevaContrasena
                    errorContrasena = when {
                        contrasenaActual.isBlank() ||
                                nuevaContrasena.isBlank() ||
                                confirmarContrasena.isBlank() ->
                            "Completa todos los campos."

                        contrasenaActual == nuevaContrasena ->
                            "La nueva contraseña debe ser diferente."

                        else -> errorPassword(nuevaContrasena) ?: ""
                    }

                    if (errorContrasena.isEmpty() && coinciden) {
                        guardandoContrasena = true
                        scope.launch {
                            try {
                                authRepository.cambiarContrasena(
                                    actual = contrasenaActual,
                                    nueva = nuevaContrasena
                                )
                                contrasenaActual = ""
                                nuevaContrasena = ""
                                confirmarContrasena = ""
                                mostrarConfirmacionContrasena = true
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                errorContrasena =
                                    "No se pudo actualizar. Verifica tu contraseña actual."
                            } finally {
                                guardandoContrasena = false
                            }
                        }
                    }
                },
                enabled = !guardandoContrasena,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulSeguridad
                )
            ) {
                Text(if (guardandoContrasena) "Guardando..." else "Actualizar contraseña")
            }

            Spacer(Modifier.height(20.dp))
        }

        NavegacionInferior(
            seccionSeleccionada = "Perfil",
            alCambiarSeccion = alCambiarSeccion
        )
    }

    if (mostrarConfirmacionContrasena) {
        AlertDialog(
            onDismissRequest = {
                mostrarConfirmacionContrasena = false
            },
            containerColor = FondoSeguridad,
            title = {
                Text(
                    "¡Contraseña actualizada!",
                    color = TextoSeguridad,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Tu contraseña se actualizó correctamente.",
                    color = GrisSeguridad
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacionContrasena = false
                        contrasenaActual = ""
                        nuevaContrasena = ""
                        confirmarContrasena = ""
                    }
                ) {
                    Text("Aceptar", color = AzulSeguridad)
                }
            }
        )
    }
}

@Composable
private fun EncabezadoSeguridad(
    alVolver: () -> Unit,
    alAbrirNotificaciones: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0057CE))
            .statusBarsPadding()
            .height(84.dp)
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = alVolver) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White
                )
            }

            Text(
                "Seguridad",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            /*IconButton(onClick = alAbrirNotificaciones) {
                Icon(
                    Icons.Default.Notifications,
                    contentDescription = "Notificaciones",
                    tint = Color.White
                )
            }*/
        }
    }
}

@Composable
private fun CampoSeguridad(
    etiqueta: String,
    valor: String,
    alCambiar: (String) -> Unit,
    placeholder: String,
    tipo: KeyboardType = KeyboardType.Text,
    esContrasena: Boolean = false
) {
    Column {
        Text(
            etiqueta,
            color = TextoSeguridad,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(7.dp))

        OutlinedTextField(
            value = valor,
            onValueChange = alCambiar,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(placeholder, color = GrisSeguridad)
            },
            singleLine = true,
            visualTransformation = if (esContrasena) {
                PasswordVisualTransformation()
            } else {
                androidx.compose.ui.text.input.VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = tipo
            ),
            shape = RoundedCornerShape(13.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzulSeguridad,
                unfocusedBorderColor = BordeSeguridad,
                focusedTextColor = TextoSeguridad,
                unfocusedTextColor = TextoSeguridad,
                cursorColor = AzulSeguridad
            )
        )
    }
}
