package com.example.mi_pequeno_emprendedor.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mi_pequeno_emprendedor.ui.components.Campo
import com.example.mi_pequeno_emprendedor.ui.registro.fechaAIso
import com.example.mi_pequeno_emprendedor.ui.theme.AzulBotones
import com.example.mi_pequeno_emprendedor.ui.theme.AzulEtiqueta
import com.example.mi_pequeno_emprendedor.ui.theme.AzulTexto
import com.example.mi_pequeno_emprendedor.ui.theme.BordeCampo
import com.example.mi_pequeno_emprendedor.ui.theme.RojoTexto
import com.example.mi_pequeno_emprendedor.ui.theme.TextoPrincipal
import com.example.mi_pequeno_emprendedor.ui.theme.TextoSecundario
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onCompletado: () -> Unit,
    viewModel: OnboardingViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    var mostrarCalendario by remember { mutableStateOf(false) }

    LaunchedEffect(estado.exito) {
        if (estado.exito) {
            viewModel.consumirExito()
            onCompletado()
        }
    }

    val totalPreguntas = PREGUNTAS_ONBOARDING.size
    val totalPasos = totalPreguntas + 2
    val esResultado = estado.paso == totalPreguntas + 1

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
        Text(
            "Conozcamos tu negocio",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = AzulTexto,
            textAlign = TextAlign.Center
        )
        Text(
            "Paso ${estado.paso + 1} de $totalPasos",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario
        )
        Spacer(Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, BordeCampo),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                when {
                    estado.paso == 0 -> PasoNegocio(
                        estado = estado,
                        onNombre = viewModel::onNombreChange,
                        onDescripcion = viewModel::onDescripcionChange,
                        onDireccion = viewModel::onDireccionChange,
                        onFechaClick = { mostrarCalendario = true },
                        onPuntoVenta = viewModel::alternarPuntoVenta
                    )

                    estado.paso in 1..totalPreguntas -> {
                        val indice = estado.paso - 1
                        PasoPregunta(
                            numero = estado.paso,
                            total = totalPreguntas,
                            pregunta = PREGUNTAS_ONBOARDING[indice],
                            seleccion = estado.respuestas[indice],
                            onSeleccionar = { puntos ->
                                viewModel.seleccionarRespuesta(indice, puntos)
                            }
                        )
                    }

                    else -> PasoResultado(estado)
                }
            }
        }

        estado.errorGeneral?.let { mensaje ->
            Spacer(Modifier.height(12.dp))
            Text(
                mensaje,
                color = RojoTexto,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (estado.paso > 0) {
                OutlinedButton(
                    onClick = viewModel::atras,
                    enabled = !estado.guardando,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AzulBotones),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AzulBotones)
                ) {
                    Text("Atrás", fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.weight(1f))
            }

            val puedeAvanzar = when {
                estado.guardando -> false
                estado.paso in 1..totalPreguntas -> estado.respuestas[estado.paso - 1] != 0
                else -> true
            }

            Button(
                onClick = {
                    if (esResultado) viewModel.completar() else viewModel.siguiente()
                },
                enabled = puedeAvanzar,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulBotones),
                modifier = Modifier.height(48.dp)
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text(
                        if (esResultado) "Comenzar" else "Siguiente",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (mostrarCalendario) {
        val inicial = fechaAIso(estado.fechaCreacion)
            ?.let { LocalDate.parse(it).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }
        val selector = rememberDatePickerState(initialSelectedDateMillis = inicial)
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selector.selectedDateMillis?.let { millis ->
                            val fecha = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            viewModel.onFechaChange(fecha.format(FORMATO_FECHA))
                        }
                        mostrarCalendario = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = selector, showModeToggle = false)
        }
    }
}

@Composable
private fun PasoNegocio(
    estado: OnboardingUiState,
    onNombre: (String) -> Unit,
    onDescripcion: (String) -> Unit,
    onDireccion: (String) -> Unit,
    onFechaClick: () -> Unit,
    onPuntoVenta: () -> Unit
) {
    Text(
        "Datos de tu negocio",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = AzulTexto
    )
    Spacer(Modifier.height(4.dp))
    Text(
        "El nombre es obligatorio; los demás campos son opcionales.",
        style = MaterialTheme.typography.bodySmall,
        color = TextoSecundario
    )
    Spacer(Modifier.height(12.dp))

    Campo(
        etiqueta = "Nombre del negocio",
        valor = estado.nombre,
        error = estado.errorNombre,
        onValorChange = onNombre
    )
    Spacer(Modifier.height(10.dp))
    Campo(
        etiqueta = "Descripción (opcional)",
        valor = estado.descripcion,
        error = null,
        onValorChange = onDescripcion
    )
    Text(
        "Si la dejas vacía se usará \"Mi pequeño emprendimiento!\".",
        style = MaterialTheme.typography.bodySmall,
        color = TextoSecundario
    )
    Spacer(Modifier.height(10.dp))
    Campo(
        etiqueta = "Dirección (opcional)",
        valor = estado.direccion,
        error = null,
        onValorChange = onDireccion
    )
    Spacer(Modifier.height(10.dp))
    Campo(
        etiqueta = "Fecha de creación (opcional)",
        valor = estado.fechaCreacion,
        error = estado.errorFecha,
        onValorChange = {},
        readOnly = true,
        trailing = {
            Text(
                "Elegir",
                color = AzulBotones,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        onClick = onFechaClick
    )
    Spacer(Modifier.height(10.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPuntoVenta),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = estado.puntoVenta, onCheckedChange = { onPuntoVenta() })
        Text("¿Tienes punto de venta?", color = TextoPrincipal)
    }
}

@Composable
private fun PasoPregunta(
    numero: Int,
    total: Int,
    pregunta: PreguntaOnboarding,
    seleccion: Int,
    onSeleccionar: (Int) -> Unit
) {
    Text(
        "Pregunta $numero de $total",
        style = MaterialTheme.typography.labelMedium,
        color = TextoSecundario
    )
    Spacer(Modifier.height(6.dp))
    Text(
        pregunta.texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = AzulTexto
    )
    Spacer(Modifier.height(14.dp))

    pregunta.opciones.forEach { opcion ->
        val activa = seleccion == opcion.puntos
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (activa) AzulEtiqueta else Color.White,
            border = BorderStroke(
                if (activa) 2.dp else 1.dp,
                if (activa) AzulBotones else BordeCampo
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSeleccionar(opcion.puntos) }
        ) {
            Text(
                opcion.texto,
                style = MaterialTheme.typography.bodyMedium,
                color = if (activa) AzulTexto else TextoPrincipal,
                modifier = Modifier.padding(12.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PasoResultado(estado: OnboardingUiState) {
    Text(
        "Tu perfil es ${nombrePerfil(estado.clasificacion)}",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = AzulTexto
    )
    Text(
        descripcionPerfil(estado.clasificacion),
        style = MaterialTheme.typography.bodyMedium,
        color = TextoSecundario
    )
    Spacer(Modifier.height(12.dp))
    Surface(
        color = AzulEtiqueta,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "Puntaje: ${estado.puntaje} de ${PREGUNTAS_ONBOARDING.size * 3}",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario
            )
            Text(
                "Guardaremos tu negocio y tu clasificación para personalizar tu experiencia.",
                style = MaterialTheme.typography.bodySmall,
                color = TextoPrincipal
            )
        }
    }
}
