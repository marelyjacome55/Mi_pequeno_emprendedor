package com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.components.*
import com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.state.MojarraUiState
import com.example.mi_pequeno_emprendedor.feature.estadisticas.presentation.viewmodel.EstadisticasViewModel
import com.example.mi_pequeno_emprendedor.ui.components.NavegacionInferior
import kotlinx.coroutines.launch

@Composable
fun EstadisticasScreen(
    alCambiarSeccion: (String) -> Unit,
    viewModel: EstadisticasViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarEstadisticasMojarra()
    }

    val niveles = listOf("Mojarra", "Beluga", "Tiburón")
    // Controla la página actual (0 = Mojarra, 1 = Beluga, 2 = Tiburón)
    val pagerState = rememberPagerState(pageCount = { niveles.size })
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPantalla)
    ) {
        // Cabecera azul fija
        EstadisticasHeader()

        // Indicador sincronizado (permite tocar O deslizar abajo)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            niveles.forEachIndexed { index, titulo ->
                val seleccionado = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (seleccionado) AzulBarraFuerte else Color(0xFFE2E8F0))
                        .clickable {
                            // Anima el deslizamiento al tocar la pestaña
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = titulo,
                        color = if (seleccionado) Color.White else Color.DarkGray,
                        fontSize = 13.sp,
                        fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Contenedor deslizable horizontalmente
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                // Evita que el gesto "Atrás" de Android intercepte el deslizamiento lateral en esta área
                .systemGestureExclusion()
        ) { pagina ->
            when (pagina) {
                0 -> VistaEstadisticasMojarra(
                    uiState = uiState,
                    onReintentar = { viewModel.cargarEstadisticasMojarra() }
                )
                1 -> VistaEstadisticasProximamente(
                    nivel = "Beluga",
                    descripcion = "Aquí verás el análisis de rentabilidad por combos, comparación de ventas por integrante y alertas de margen."
                )
                2 -> VistaEstadisticasProximamente(
                    nivel = "Tiburón",
                    descripcion = "Aquí verás reportes avanzados de rotación de inventario, punto de equilibrio y exportación en PDF."
                )
            }
        }

        NavegacionInferior(
            seccionSeleccionada = "Estadísticas",
            alCambiarSeccion = alCambiarSeccion
        )
    }
}

@Composable
private fun VistaEstadisticasMojarra(
    uiState: MojarraUiState,
    onReintentar: () -> Unit
) {
    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = AzulBarraFuerte)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Calculando tus estadísticas...",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }

        uiState.error != null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = uiState.error,
                        fontSize = 14.sp,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onReintentar,
                        colors = ButtonDefaults.buttonColors(containerColor = AzulBarraFuerte)
                    ) {
                        Text("Reintentar", color = Color.White)
                    }
                }
            }
        }

        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 16.dp,
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 84.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { FilaKpisSuperiores(uiState) }
                item { TarjetaDineroSemana(uiState) }
                item { FilaProductosYPagos(uiState) }
                item { FilaHorariosYClientes(uiState) }
                item {
                    BannerConsejoPerfil(
                        perfilTitulo = "Consejo Mojarra:",
                        mensaje = uiState.consejoMensaje
                    )
                }
            }
        }
    }
}

@Composable
private fun VistaEstadisticasProximamente(
    nivel: String,
    descripcion: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Estadísticas Nivel $nivel",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AzulBarraFuerte
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = descripcion,
                fontSize = 14.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center
            )
        }
    }
}