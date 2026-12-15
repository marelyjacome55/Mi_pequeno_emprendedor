package com.example.mi_pequeno_emprendedor.ui.verificacion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mi_pequeno_emprendedor.core.di.AppContainer
import com.example.mi_pequeno_emprendedor.data.auth.AuthRepository
import com.example.mi_pequeno_emprendedor.data.auth.ModoVerificacion
import com.example.mi_pequeno_emprendedor.ui.theme.AzulBotones
import com.example.mi_pequeno_emprendedor.ui.theme.AzulTexto
import com.example.mi_pequeno_emprendedor.ui.theme.BordeCampo
import com.example.mi_pequeno_emprendedor.ui.theme.RojoTexto
import com.example.mi_pequeno_emprendedor.ui.theme.TextoSecundario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LONGITUD_CODIGO = 6
private const val SEGUNDOS_REENVIO = 120

@Composable
fun VerificacionScreen(
    correo: String,
    esLogin: Boolean = false,
    onVerificado: () -> Unit,
    repositorio: AuthRepository = AppContainer.authRepository
) {
    val modo = if (esLogin) ModoVerificacion.LOGIN else ModoVerificacion.REGISTRO
    val scope = rememberCoroutineScope()

    var codigo by rememberSaveable { mutableStateOf("") }
    var verificando by remember { mutableStateOf(false) }
    var reenviando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var segundos by remember { mutableIntStateOf(SEGUNDOS_REENVIO) }
    var reinicio by remember { mutableIntStateOf(0) }

    LaunchedEffect(reinicio) {
        segundos = SEGUNDOS_REENVIO
        while (segundos > 0) {
            delay(1000)
            segundos--
        }
    }

    fun verificar() {
        if (verificando) return
        if (codigo.length != LONGITUD_CODIGO) {
            error = "Ingresa los 6 dígitos del código."
            return
        }
        verificando = true
        error = null
        scope.launch {
            try {
                val ok = repositorio.verificarCorreo(correo, codigo, modo)
                if (ok) {
                    onVerificado()
                } else {
                    error = "No se pudo verificar el código. Intenta de nuevo."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = "Código incorrecto o expirado."
            } finally {
                verificando = false
            }
        }
    }

    fun reenviar() {
        if (reenviando || segundos > 0) return
        reenviando = true
        error = null
        scope.launch {
            try {
                repositorio.reenviarCodigo(correo, modo)
                reinicio++
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = "No se pudo reenviar el código. Intenta de nuevo."
            } finally {
                reenviando = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))
        Text(
            "Confirma tu correo",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = AzulTexto,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Enviamos un código de 6 dígitos a",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario,
            textAlign = TextAlign.Center
        )
        Text(
            correo,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = AzulTexto,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, BordeCampo),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = codigo,
                    onValueChange = { valor ->
                        codigo = valor.filter { it.isDigit() }.take(LONGITUD_CODIGO)
                        error = null
                    },
                    label = { Text("Código de 6 dígitos") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = TextStyle(
                        textAlign = TextAlign.Center,
                        fontSize = 24.sp,
                        letterSpacing = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulTexto
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        cursorColor = AzulBotones,
                        focusedBorderColor = AzulBotones,
                        unfocusedBorderColor = BordeCampo,
                        focusedLabelColor = AzulBotones,
                        unfocusedLabelColor = TextoSecundario
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))
                Text(
                    if (segundos > 0) {
                        "Puedes solicitar otro código en " +
                                "%02d:%02d".format(segundos / 60, segundos % 60)
                    } else {
                        "Ya puedes solicitar otro código."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )

                error?.let { mensaje ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        mensaje,
                        color = RojoTexto,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { verificar() },
                    enabled = codigo.length == LONGITUD_CODIGO && !verificando,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulBotones),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (verificando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text("Verificar", fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = { reenviar() },
                    enabled = segundos == 0 && !reenviando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (reenviando) "Enviando..." else "Reenviar código",
                        color = if (segundos == 0) AzulBotones else TextoSecundario,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Si no lo recibes, revisa tu carpeta de spam.",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario,
            textAlign = TextAlign.Center
        )
    }
}
