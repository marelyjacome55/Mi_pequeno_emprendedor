
package com.example.mi_pequeno_emprendedor.feature.chat.presentation.screens

import com.example.mi_pequeno_emprendedor.core.di.AppContainer
import com.example.mi_pequeno_emprendedor.feature.chat.data.ChatRepository
import com.example.mi_pequeno_emprendedor.feature.inventario.data.repository.InventarioRepository
import com.example.mi_pequeno_emprendedor.feature.inventario.domain.model.Producto
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable
private data class InventarioCompartidoJson(
    val tipo: String = "inventario_compartido",
    val version: Int = 1,
    val productos: List<ProductoCompartidoJson>
)

@Serializable
private data class ProductoCompartidoJson(
    val id: Int,
    val nombre: String,
    val propietario: String,
    val precio: Int,
    val existencias: Int,
    val propietarioId: Long? = null
)

private val ChatAzul = Color(0xFF0057CE)
private val ChatAzulOscuro = Color(0xFF0808AE)
private val ChatAzulClaro = Color(0xFFE5F0FF)
private val ChatTexto = Color(0xFF111B5E)
private val ChatGris = Color(0xFF667092)
private val ChatFondo = Color(0xFFF7F9FD)
private val ChatRojo = Color(0xFFFD0B33)
private val ChatRojoClaro = Color(0xFFFDEBEA)
private val ChatVerde = Color(0xFF0AA14F)
private val ChatVerdeClaro = Color(0xFFE5FBEA)


@Serializable
private data class IntegranteComboJson(
    val usuarioId: Long = 0
)

@Serializable
private data class ComponenteComboJson(
    val productoId: Long = 0,
    val nombre: String = "",
    val propietarioId: Long = 0,
    val propietario: String = "",
    val precio: Int = 0,
    val cantidad: Int = 0
)

@Serializable
private data class PropuestaComboJson(
    val tipo: String = "",
    val estado: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val precioVenta: Int = 0,
    val precioCompra: Int? = null,
    val creadorId: Long? = null,
    val votos: Map<String, String> = emptyMap(),
    val integrantes: List<IntegranteComboJson> = emptyList(),
    val componentes: List<ComponenteComboJson> = emptyList()
)

private val jsonPropuestasCombo = Json {
    ignoreUnknownKeys = true
}

private fun interpretarPropuestaCombo(
    contenido: String
): PropuestaComboJson? {
    return try {
        val propuesta = jsonPropuestasCombo.decodeFromString<PropuestaComboJson>(
            contenido
        )

        propuesta.takeIf {
            it.tipo == "propuesta_combo"
        }
    } catch (_: Exception) {
        null
    }
}
// Datos temporales de los mensajes.
// No se conectan a Supabase.
private data class MensajeVisual(
    val id: Long,
    val contenido: String,
    val remitente: String,
    val hora: String,
    val esMio: Boolean,
    val propuestaCombo: PropuestaComboJson? =
        interpretarPropuestaCombo(contenido)
)

@Composable
fun ChatConversacionScreen(
    chatId: Long,
    nombreChat: String,
    alVolver: () -> Unit = {},
    alSalirGrupo: () -> Unit = {},
    fijado: Boolean = false,
    alCambiarAnclaje: (Boolean) -> Unit = {},
    repositorio: ChatRepository = AppContainer.chatRepository,
    inventarioRepository: InventarioRepository = AppContainer.inventarioRepository
) {
    val scope = rememberCoroutineScope()
    val listaEstado = rememberLazyListState()
    var productosPersonales by remember {
        mutableStateOf<List<Producto>>(emptyList())
    }
    var cargandoInventarioPersonal by remember { mutableStateOf(false) }
    var errorInventarioPersonal by remember { mutableStateOf<String?>(null) }

    var mensajes by remember(chatId) {
        mutableStateOf<List<MensajeVisual>>(emptyList())
    }

    var usuarioActualId by remember(chatId) {
        mutableStateOf<Long?>(null)
    }

    var nombresIntegrantes by remember(chatId) {
        mutableStateOf<Map<Long, String>>(emptyMap())
    }

    var cargando by remember(chatId) {
        mutableStateOf(true)
    }

    var enviando by remember {
        mutableStateOf(false)
    }

    var creandoPropuestaCombo by remember {
        mutableStateOf(false)
    }

    var procesandoComboId by remember {
        mutableStateOf<Long?>(null)
    }

    var errorVotacionCombo by remember {
        mutableStateOf<String?>(null)
    }

    var errorPropuestaCombo by remember {
        mutableStateOf<String?>(null)
    }

    var errorChat by remember {
        mutableStateOf<String?>(null)
    }

    var textoMensaje by rememberSaveable(chatId) {
        mutableStateOf("")
    }

    var nombreActual by rememberSaveable(chatId) {
        mutableStateOf(nombreChat)
    }

    var mostrarMenu by remember { mutableStateOf(false) }
    var mostrarRenombrar by remember { mutableStateOf(false) }
    var mostrarSalir by remember { mutableStateOf(false) }

    var mostrarOpcionesMas by remember { mutableStateOf(false) }
    var mostrarCrearCombo by remember { mutableStateOf(false) }
    var mostrarActualizarInventario by remember { mutableStateOf(false) }

    var nuevoNombre by rememberSaveable(chatId) {
        mutableStateOf(nombreChat)
    }

// Campos visuales para crear un combo.
    var nombreCombo by rememberSaveable { mutableStateOf("") }
    var descripcionCombo by rememberSaveable { mutableStateOf("") }
    var precioVentaCombo by rememberSaveable { mutableStateOf("") }
    var precioCompraCombo by rememberSaveable { mutableStateOf("") }
    var cantidadCombo by rememberSaveable { mutableStateOf("") }
    var stockCombo by rememberSaveable { mutableStateOf("") }

    var mostrarSeleccionProductos by remember { mutableStateOf(false) }
    var productosSeleccionadosCombo by remember {
        mutableStateOf<Map<Int, Int>>(emptyMap())
    }

    var actualizandoInventario by remember {
        mutableStateOf(false)
    }

    data class ProductoStockDemo(
        val id: Int,
        val nombre: String,
        val propietario: String,
        val precio: Int,
        val existencias: Int,
        val propietarioId: Long? = null
    )

// Campos visuales para actualizar inventario.
    var nombreProductoInventario by rememberSaveable { mutableStateOf("") }
    var stockActual by rememberSaveable { mutableStateOf("") }
    var nuevoStock by rememberSaveable { mutableStateOf("") }
    var productoInventarioSeleccionadoId by remember { mutableStateOf<Int?>(null) }

    // Inventarios ficticios para la vista previa.
    var mostrarStockPersonal by remember { mutableStateOf(false) }
    var productoPersonalSeleccionadoId by remember { mutableStateOf<Int?>(null) }
    var cantidadAportarDemo by remember { mutableStateOf(1) }

    var inventarioGrupoDemo by remember {
        mutableStateOf(emptyList<ProductoStockDemo>())
    }

    val productosStockDemo = inventarioGrupoDemo

    suspend fun cargarInventarioCompartido() {
        try {
            val registro = repositorio.obtenerInventarioCompartido(chatId)

            inventarioGrupoDemo = registro?.let { mensaje ->
                val inventario =
                    Json.decodeFromString<InventarioCompartidoJson>(
                        mensaje.contenido
                    )

                inventario.productos.map { producto ->
                    // No asumir propietario si el JSON no contiene su ID.
                    val idPropietario = producto.propietarioId

                    android.util.Log.d(
                        "InventarioCompartido",
                        "Producto=${producto.nombre}, " +
                                "propietarioId=${producto.propietarioId}, " +
                                "usuarioActualId=$usuarioActualId, " +
                                "puedeEditar=${producto.propietarioId != null && producto.propietarioId == usuarioActualId}"
                    )

                    ProductoStockDemo(
                        id = producto.id,
                        nombre = producto.nombre,
                        propietario = idPropietario?.let {
                            nombresIntegrantes[it]
                        } ?: producto.propietario,
                        precio = producto.precio,
                        existencias = producto.existencias,
                        propietarioId = idPropietario
                    )
                }
            } ?: emptyList()
        } catch (e: Exception) {
            errorChat =
                "No se pudo cargar el inventario compartido: ${
                    e.message ?: "Error desconocido"
                }"
        }
    }


suspend fun modificarExistenciasCompartidas(
        producto: ProductoStockDemo,
        cantidadNueva: Int
    ) {
        actualizandoInventario = true
        errorChat = null

        try {
            repositorio.actualizarExistenciasProductoCompartido(
                chatId = chatId,
                productoId = producto.id,
                cantidadNueva = cantidadNueva
            )
            cargarInventarioCompartido()
        } catch (e: Exception) {
            errorChat = e.message
                ?: "No se pudieron actualizar las existencias compartidas."
        } finally {
            actualizandoInventario = false
        }
    }

    suspend fun cargarMensajes() {
        val usuarios = repositorio.obtenerUsuariosDelGrupo(chatId)

        val nombresUsuarios = usuarios.associate { usuario ->
            usuario.usuarioId to (
                    usuario.nickName?.takeIf { it.isNotBlank() }
                        ?: usuario.nombre
                    )
        }

        nombresIntegrantes = nombresUsuarios

        val mensajesBD = repositorio.obtenerMensajes(chatId)

        mensajes = mensajesBD
            .filterNot { it.esProducto }
            .map { mensaje ->
                MensajeVisual(
                    id = mensaje.mensajeId,
                    contenido = mensaje.contenido,
                    remitente = nombresUsuarios[mensaje.usuarioId]
                        ?: "Usuario",
                    hora = mensaje.fecha
                        ?.replace("T", " ")
                        ?.substringAfter(" ")
                        ?.take(5)
                        ?: "",
                    esMio = mensaje.usuarioId == usuarioActualId
                )
            }
    }

    suspend fun procesarVotoCombo(
        mensajeId: Long,
        acepta: Boolean
    ) {
        if (procesandoComboId != null) return

        procesandoComboId = mensajeId
        errorVotacionCombo = null

        try {
            val estado = repositorio.votarPropuestaCombo(
                mensajeId = mensajeId,
                acepta = acepta
            )

            if (estado == "aprobada_pendiente_creacion") {
                repositorio.aprobarPropuestaCombo(mensajeId)
            }

            cargarMensajes()

        } catch (e: Exception) {
            errorVotacionCombo = e.message
                ?: "No se pudo procesar la votación."

            // La votación pudo guardarse aunque fallara la creación.
            // Recargamos para mostrar el estado real de Supabase.
            try {
                cargarMensajes()
            } catch (_: Exception) {
                // Conservamos el error original.
            }
        } finally {
            procesandoComboId = null
        }
    }

    suspend fun reintentarAprobacionCombo(mensajeId: Long) {
        if (procesandoComboId != null) return

        procesandoComboId = mensajeId
        errorVotacionCombo = null

        try {
            repositorio.aprobarPropuestaCombo(mensajeId)
            cargarMensajes()
        } catch (e: Exception) {
            errorVotacionCombo = e.message
                ?: "No se pudo completar la creación del combo."

            try {
                cargarMensajes()
            } catch (_: Exception) {
                // Conservamos el error original.
            }
        } finally {
            procesandoComboId = null
        }
    }

    // Cargar los mensajes de Supabase.
    // Cargar los mensajes de Supabase.
    LaunchedEffect(chatId) {
        cargando = true
        errorChat = null

        try {
            usuarioActualId = repositorio.obtenerUsuarioActualId()

            cargarMensajes()
            cargarInventarioCompartido()
        } catch (e: Exception) {
            errorChat = e.message
                ?: "No se pudieron cargar los mensajes."
        } finally {
            cargando = false
        }
    }

    LaunchedEffect(mensajes.size) {
        if (mensajes.isNotEmpty()) {
            listaEstado.animateScrollToItem(mensajes.size)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatFondo)
            .navigationBarsPadding()
            .imePadding()
    ) {

        // ENCABEZADO
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ChatAzul)
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(84.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = alVolver) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.White
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Groups,
                    contentDescription = null,
                    tint = ChatAzul,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    nombreActual,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    "Grupo de colaboración",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            }

            // MENÚ DE LOS TRES PUNTITOS
            Box {
                IconButton(onClick = { mostrarMenu = true }) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Más opciones",
                        tint = Color.White
                    )
                }

                DropdownMenu(
                    expanded = mostrarMenu,
                    onDismissRequest = { mostrarMenu = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (fijado) "Desanclar chat" else "Anclar chat",
                                color = ChatAzulOscuro
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.PushPin,
                                contentDescription = null,
                                tint = ChatAzul
                            )
                        },
                        onClick = {
                            mostrarMenu = false
                            alCambiarAnclaje(!fijado)
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Cambiar nombre", color = ChatTexto)
                        },
                        onClick = {
                            mostrarMenu = false
                            nuevoNombre = nombreActual
                            mostrarRenombrar = true
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Salir del grupo", color = ChatRojo)
                        },
                        onClick = {
                            mostrarMenu = false
                            mostrarSalir = true
                        }
                    )
                }
            }
        }

        // MENSAJES
        LazyColumn(
            state = listaEstado,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    "MENSAJES",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    textAlign = TextAlign.Center,
                    color = ChatGris,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (cargando) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ChatAzul)
                    }
                }
            }

            if (errorChat != null) {
                item {
                    Text(
                        text = errorChat!!,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        color = ChatRojo,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (!cargando && errorChat == null && mensajes.isEmpty()) {
                item {
                    Text(
                        "Todavía no hay mensajes. ¡Inicia la conversación!",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        textAlign = TextAlign.Center,
                        color = ChatGris
                    )
                }
            }

            items(mensajes, key = { it.id }) { mensaje ->
                BurbujaMensajeVisual(
                    mensaje = mensaje,
                    usuarioActualId = usuarioActualId,
                    procesando = procesandoComboId == mensaje.id,
                    alVotar = { mensajeId, acepta ->
                        scope.launch {
                            procesarVotoCombo(mensajeId, acepta)
                        }
                    },
                    alReintentarAprobacion = { mensajeId ->
                        scope.launch {
                            reintentarAprobacionCombo(mensajeId)
                        }
                    }
                )
            }
        }

        // ENTRADA DE MENSAJES
        EntradaMensajeReal(
            texto = textoMensaje,
            alCambiarTexto = { textoMensaje = it },
            enviando = enviando,
            alAbrirOpciones = { mostrarOpcionesMas = true },
            alEnviar = {
                val contenido = textoMensaje.trim()

                if (contenido.isNotEmpty() && !enviando) {
                    scope.launch {
                        enviando = true
                        errorChat = null

                        try {
                            repositorio.enviarMensaje(
                                chatId = chatId,
                                contenido = contenido
                            )

                            textoMensaje = ""

                            val usuarios = repositorio.obtenerUsuariosDelGrupo(chatId)

                            val nombresUsuarios = usuarios.associate { usuario ->
                                usuario.usuarioId to (
                                        usuario.nickName?.takeIf { it.isNotBlank() }
                                            ?: usuario.nombre
                                        )
                            }

                            val mensajesBD = repositorio.obtenerMensajes(chatId)

                            mensajes = mensajesBD.filterNot { it.esProducto }.map { mensaje ->
                                MensajeVisual(
                                    id = mensaje.mensajeId,
                                    contenido = mensaje.contenido,
                                    remitente = nombresUsuarios[mensaje.usuarioId]
                                        ?: "Usuario",
                                    hora = mensaje.fecha
                                        ?.replace("T", " ")
                                        ?.substringAfter(" ")
                                        ?.take(5)
                                        ?: "",
                                    esMio = mensaje.usuarioId == usuarioActualId
                                )
                            }
                        } catch (e: Exception) {
                            errorChat = e.message
                                ?: "No se pudo enviar el mensaje."
                        } finally {
                            enviando = false
                        }
                    }
                }
            }
        )
    }

    // MENÚ DEL BOTÓN +
    if (mostrarOpcionesMas) {
        AlertDialog(
            onDismissRequest = { mostrarOpcionesMas = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Opciones del grupo",
                    color = ChatTexto,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OpcionAccionChat(
                        titulo = "Crear combo",
                        descripcion = "Diseña un combo para compartir con el grupo.",
                        color = ChatAzulClaro,
                        alClick = {
                            mostrarOpcionesMas = false
                            mostrarCrearCombo = true
                        }
                    )

                    OpcionAccionChat(
                        titulo = "Actualizar inventario de grupo",
                        descripcion = "Registra una actualización de existencias.",
                        color = ChatVerdeClaro,
                        alClick = {
                            mostrarOpcionesMas = false
                            mostrarActualizarInventario = true
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { mostrarOpcionesMas = false }
                ) {
                    Text("Cerrar", color = ChatAzul)
                }
            }
        )
    }

    // FORMULARIO VISUAL: CREAR COMBO
    if (mostrarCrearCombo) {
        val productosElegidos = productosStockDemo.filter {
            productosSeleccionadosCombo.containsKey(it.id)
        }

        val valorReferenciaCombo = productosElegidos.sumOf { producto ->
            producto.precio * (productosSeleccionadosCombo[producto.id] ?: 0)
        }

        val maxCombosDisponibles = productosElegidos.minOfOrNull { producto ->
            val cantidadPorCombo = productosSeleccionadosCombo[producto.id] ?: 0
            if (cantidadPorCombo > 0) producto.existencias / cantidadPorCombo else 0
        } ?: 0

        val precioVentaNumero = precioVentaCombo.toDoubleOrNull()
        val gananciaReferencia = precioVentaNumero?.minus(valorReferenciaCombo)

        AlertDialog(
            onDismissRequest = { mostrarCrearCombo = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Crear combo",
                    color = ChatTexto,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 430.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Dale un nombre a tu combo y selecciona los productos del grupo.",
                        color = ChatGris,
                        fontSize = 13.sp
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            CampoChat(
                                nombreCombo,
                                { nombreCombo = it },
                                "Nombre del combo"
                            )
                        }

                        item {
                            CampoChat(
                                descripcionCombo,
                                { descripcionCombo = it },
                                "Descripción del combo",
                                unaLinea = false
                            )
                        }

                        item {
                            OutlinedButton(
                                onClick = {
                                    mostrarCrearCombo = false
                                    mostrarSeleccionProductos = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    if (productosElegidos.isEmpty()) {
                                        "Seleccionar productos"
                                    } else {
                                        "Modificar productos seleccionados"
                                    },
                                    color = ChatAzul
                                )
                            }
                        }

                        item {
                            Text(
                                "Productos del combo",
                                color = ChatTexto,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (productosElegidos.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = ChatFondo,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        "Todavía no has seleccionado productos.",
                                        modifier = Modifier.padding(14.dp),
                                        color = ChatGris,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        } else {
                            items(productosElegidos, key = { it.id }) { producto ->
                                val cantidad =
                                    productosSeleccionadosCombo[producto.id] ?: 0

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = ChatAzulClaro,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            producto.nombre,
                                            color = ChatTexto,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            "$cantidad × $${producto.precio}  ·  Aporta ${producto.propietario}",
                                            color = ChatGris,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = ChatFondo,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text(
                                        "Valor de referencia: \$${valorReferenciaCombo}",
                                        color = ChatTexto,
                                        fontWeight = FontWeight.Medium
                                    )

                                    Text(
                                        "Máximo de combos según stock compartido: $maxCombosDisponibles",
                                        color = ChatAzul,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )

                                    Text(
                                        "El valor de referencia usa precios de venta compartidos; no representa todavía el costo real.",
                                        color = ChatGris,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        item {
                            CampoChat(
                                precioVentaCombo,
                                { precioVentaCombo = it },
                                "Precio de venta del combo"
                            )
                        }

                        item {
                            if (gananciaReferencia != null) {
                                Text(
                                    "Diferencia estimada: \$${"%.2f".format(gananciaReferencia)}",
                                    color = if (gananciaReferencia >= 0) ChatVerde else ChatRojo,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Text(
                        "Al enviar, el grupo recibirá una propuesta para votar. No se descuentan existencias todavía.",
                        color = ChatGris,
                        fontSize = 11.sp
                    )

                    if (errorPropuestaCombo != null) {
                        Text(
                            errorPropuestaCombo!!,
                            color = ChatRojo,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                val precioVentaEntero = precioVentaCombo.toIntOrNull()

                TextButton(
                    enabled = !creandoPropuestaCombo &&
                            nombreCombo.isNotBlank() &&
                            productosSeleccionadosCombo.isNotEmpty() &&
                            precioVentaEntero != null &&
                            precioVentaEntero > 0 &&
                            maxCombosDisponibles > 0,
                    onClick = {
                        if (!creandoPropuestaCombo) {
                            if (precioVentaEntero == null || precioVentaEntero <= 0) {
                                errorPropuestaCombo =
                                    "El precio debe ser un número entero mayor que cero."
                            } else if (precioVentaEntero < valorReferenciaCombo) {
                                errorPropuestaCombo =
                                    "El precio no puede ser menor a la suma de los componentes (\$$valorReferenciaCombo)."
                            } else {
                                scope.launch {
                                    creandoPropuestaCombo = true
                                    errorPropuestaCombo = null

                                    try {
                                        val componentes = productosSeleccionadosCombo
                                            .filterValues { it > 0 }

                                        val mensajeId = repositorio.crearPropuestaCombo(
                                            chatId = chatId,
                                            nombre = nombreCombo.trim(),
                                            descripcion = descripcionCombo.trim(),
                                            precioVenta = precioVentaEntero,
                                            componentes = componentes
                                        )

                                        // Supabase confirmó que la propuesta fue creada.
                                        mostrarCrearCombo = false

                                        nombreCombo = ""
                                        descripcionCombo = ""
                                        precioVentaCombo = ""
                                        productosSeleccionadosCombo = emptyMap()

                                        try {
                                            cargarMensajes()
                                        } catch (e: Exception) {
                                            errorChat =
                                                "La propuesta #$mensajeId se guardó, " +
                                                        "pero no se pudo actualizar el chat: " +
                                                        (e.message ?: "Error desconocido")
                                        }

                                    } catch (e: Exception) {
                                        errorPropuestaCombo =
                                            e.message ?: "No se pudo crear la propuesta."
                                    } finally {
                                        creandoPropuestaCombo = false
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        if (creandoPropuestaCombo) "Enviando..." else "Enviar propuesta",
                        color = ChatAzul
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCrearCombo = false }) {
                    Text("Cancelar", color = ChatGris)
                }
            }
        )
    }

    // SELECTOR VISUAL: STOCK COMPARTIDO
    if (mostrarSeleccionProductos) {
        AlertDialog(
            onDismissRequest = {
                mostrarSeleccionProductos = false
                mostrarCrearCombo = true
            },
            containerColor = Color.White,
            title = {
                Text(
                    "Stock compartido",
                    color = ChatTexto,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 490.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        "Toca los productos que quieres agregar al combo.",
                        color = ChatGris,
                        fontSize = 13.sp
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 350.dp),
                        contentPadding = PaddingValues(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        gridItems(productosStockDemo, key = { it.id }) { producto ->
                            val seleccionado =
                                productosSeleccionadosCombo.containsKey(producto.id)
                            val cantidad =
                                productosSeleccionadosCombo[producto.id] ?: 0

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (seleccionado) ChatAzulClaro else Color.White,
                                border = BorderStroke(
                                    if (seleccionado) 2.dp else 1.dp,
                                    if (seleccionado) ChatAzul else Color(0xFFD3DEEF)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        productosSeleccionadosCombo =
                                            if (seleccionado) {
                                                productosSeleccionadosCombo - producto.id
                                            } else {
                                                productosSeleccionadosCombo + (producto.id to 1)
                                            }
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        horizontal = 7.dp,
                                        vertical = 12.dp
                                    ),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .background(ChatAzulClaro, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            producto.nombre.take(1).uppercase(),
                                            color = ChatAzulOscuro,
                                            fontSize = 25.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        producto.nombre,
                                        color = ChatTexto,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        minLines = 2
                                    )

                                    Text(
                                        "$${producto.precio}",
                                        color = ChatAzul,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        "De ${producto.propietario}",
                                        color = ChatGris,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center
                                    )

                                    Text(
                                        "${producto.existencias} disponibles",
                                        color = ChatGris,
                                        fontSize = 10.sp
                                    )

                                    if (seleccionado) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            TextButton(
                                                onClick = {
                                                    if (cantidad > 1) {
                                                        productosSeleccionadosCombo =
                                                            productosSeleccionadosCombo +
                                                                (producto.id to cantidad - 1)
                                                    }
                                                },
                                                contentPadding = PaddingValues(2.dp)
                                            ) {
                                                Text("−", color = ChatAzul, fontSize = 18.sp)
                                            }

                                            Text(
                                                "$cantidad",
                                                color = ChatTexto,
                                                fontWeight = FontWeight.Bold
                                            )

                                            TextButton(
                                                onClick = {
                                                    if (cantidad < producto.existencias) {
                                                        productosSeleccionadosCombo =
                                                            productosSeleccionadosCombo +
                                                                (producto.id to cantidad + 1)
                                                    }
                                                },
                                                contentPadding = PaddingValues(2.dp)
                                            ) {
                                                Text("+", color = ChatAzul, fontSize = 18.sp)
                                            }
                                        }
                                    } else {
                                        Text(
                                            "Tocar para elegir",
                                            color = ChatGris,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        "${productosSeleccionadosCombo.size} productos seleccionados",
                        color = ChatAzul,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = productosSeleccionadosCombo.isNotEmpty(),
                    onClick = {
                        mostrarSeleccionProductos = false
                        mostrarCrearCombo = true
                    }
                ) {
                    Text("Confirmar selección", color = ChatAzul)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarSeleccionProductos = false
                        mostrarCrearCombo = true
                    }
                ) {
                    Text("Volver", color = ChatGris)
                }
            }
        )
    }

    // INVENTARIO DEL GRUPO Y STOCK PERSONAL
    if (mostrarActualizarInventario) {
        if (!mostrarStockPersonal) {
            AlertDialog(
                onDismissRequest = { mostrarActualizarInventario = false },
                containerColor = Color.White,
                title = {
                    Text(
                        "Inventario del grupo",
                        color = ChatTexto,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 490.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Productos que actualmente comparten los integrantes del grupo.",
                            color = ChatGris,
                            fontSize = 13.sp
                        )

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 170.dp, max = 310.dp),
                            contentPadding = PaddingValues(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            gridItems(inventarioGrupoDemo, key = { "${it.propietarioId}_${it.id}" }) { producto ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFD3DEEF)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(
                                            horizontal = 7.dp,
                                            vertical = 12.dp
                                        ),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(62.dp)
                                                .background(ChatAzulClaro, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                producto.nombre.take(1).uppercase(),
                                                color = ChatAzulOscuro,
                                                fontSize = 25.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Text(
                                            producto.nombre,
                                            color = ChatTexto,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            minLines = 2
                                        )

                                        Text(
                                            "$${producto.precio}",
                                            color = ChatAzul,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            "${producto.existencias} unidades",
                                            color = ChatGris,
                                            fontSize = 11.sp
                                        )

                                        if (
                                            usuarioActualId != null &&
                                            producto.propietarioId == usuarioActualId
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TextButton(
                                                    enabled = producto.existencias > 0 && !actualizandoInventario,
                                                    onClick = {
                                                        scope.launch {
                                                            modificarExistenciasCompartidas(
                                                                producto,
                                                                (producto.existencias - 1).coerceAtLeast(0)
                                                            )
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(2.dp)
                                                ) {
                                                    Text("−", color = ChatAzul, fontSize = 18.sp)
                                                }

                                                Text(
                                                    "${producto.existencias}",
                                                    color = ChatTexto,
                                                    fontWeight = FontWeight.Bold
                                                )

                                                TextButton(
                                                    onClick = {
                                                        scope.launch {
                                                            modificarExistenciasCompartidas(
                                                                producto,
                                                                producto.existencias + 1
                                                            )
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(2.dp)
                                                ) {
                                                    Text("+", color = ChatAzul, fontSize = 18.sp)
                                                }
                                            }
                                        } else {
                                            Text(
                                                "Solo el propietario puede modificar existencias",
                                                color = ChatGris,
                                                fontSize = 9.sp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                productoPersonalSeleccionadoId = null
                                cantidadAportarDemo = 1
                                mostrarStockPersonal = true
                                cargandoInventarioPersonal = true
                                errorInventarioPersonal = null
                                scope.launch {
                                    try {
                                        productosPersonales = inventarioRepository.obtenerProductos()
                                    } catch (e: Exception) {
                                        errorInventarioPersonal = e.message
                                            ?: "No se pudo cargar tu inventario."
                                    } finally {
                                        cargandoInventarioPersonal = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("+ Agregar producto o unidades", color = ChatAzul)
                        }

                        Text(
                            "Vista previa: los cambios no afectan las existencias reales.",
                            color = ChatGris,
                            fontSize = 11.sp
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { mostrarActualizarInventario = false }
                    ) {
                        Text("Cerrar", color = ChatAzul)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { mostrarActualizarInventario = false }
                    ) {
                        Text("Cerrar", color = ChatGris)
                    }
                }
            )
        } else {
            val productoPersonalSeleccionado =
                productosPersonales.find {
                    it.id == productoPersonalSeleccionadoId
                }

            AlertDialog(
                onDismissRequest = { mostrarStockPersonal = false },
                containerColor = Color.White,
                title = {
                    Text(
                        "Añadir productos y modificar unidades",
                        color = ChatTexto,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 490.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Text(
                            "Tu inventario personal. Elige qué producto quieres compartir con el grupo y modifica las cantidades.",
                            color = ChatGris,
                            fontSize = 13.sp
                        )

                        if (cargandoInventarioPersonal) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = ChatAzul)
                            }
                        } else if (errorInventarioPersonal != null) {
                            Text(
                                "No se pudo cargar tu inventario: ${errorInventarioPersonal}",
                                color = ChatRojo,
                                fontSize = 12.sp
                            )
                        } else if (productosPersonales.none { it.existencias > 0 }) {
                            Text(
                                "No tienes productos con existencias disponibles.",
                                color = ChatGris,
                                fontSize = 13.sp
                            )
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 170.dp, max = 300.dp),
                            contentPadding = PaddingValues(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            gridItems(
                                productosPersonales.filter { it.existencias > 0 },
                                key = { it.id }
                            ) { producto ->
                                val seleccionado =
                                    productoPersonalSeleccionadoId == producto.id

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (seleccionado) ChatAzulClaro else Color.White,
                                    border = BorderStroke(
                                        if (seleccionado) 2.dp else 1.dp,
                                        if (seleccionado) ChatAzul else Color(0xFFD3DEEF)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            productoPersonalSeleccionadoId = producto.id
                                            cantidadAportarDemo = 1
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(
                                            horizontal = 7.dp,
                                            vertical = 12.dp
                                        ),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(62.dp)
                                                .background(ChatAzulClaro, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                producto.nombre.take(1).uppercase(),
                                                color = ChatAzulOscuro,
                                                fontSize = 25.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Text(
                                            producto.nombre,
                                            color = ChatTexto,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            minLines = 2
                                        )

                                        Text(
                                            "$${producto.precioVenta.toInt()}",
                                            color = ChatAzul,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            "${producto.existencias} disponibles",
                                            color = ChatGris,
                                            fontSize = 10.sp
                                        )

                                        Text(
                                            if (seleccionado) "Seleccionado" else "Tocar para elegir",
                                            color = ChatAzul,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }

                        }

                        if (productoPersonalSeleccionado != null) {
                            Text(
                                "¿Cuántas unidades deseas aportar?",
                                color = ChatTexto,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    enabled = cantidadAportarDemo > 1,
                                    onClick = {
                                        cantidadAportarDemo =
                                            (cantidadAportarDemo - 1).coerceAtLeast(1)
                                    }
                                ) {
                                    Text("−", color = ChatAzul, fontSize = 20.sp)
                                }

                                Text(
                                    "$cantidadAportarDemo",
                                    color = ChatTexto,
                                    fontWeight = FontWeight.Bold
                                )

                                TextButton(
                                    enabled = cantidadAportarDemo <
                                            productoPersonalSeleccionado.existencias,
                                    onClick = {
                                        cantidadAportarDemo =
                                            (cantidadAportarDemo + 1).coerceAtMost(
                                                productoPersonalSeleccionado.existencias
                                            )
                                    }
                                ) {
                                    Text("+", color = ChatAzul, fontSize = 20.sp)
                                }
                            }
                        }

                        Text(
                            "Vista previa: no se descuenta de tu inventario personal.",
                            color = ChatGris,
                            fontSize = 11.sp
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = productoPersonalSeleccionado != null &&
                            cantidadAportarDemo > 0 &&
                            !actualizandoInventario,
                        onClick = {
                            val producto = productoPersonalSeleccionado

                            if (producto != null && !actualizandoInventario) {
                                scope.launch {
                                    actualizandoInventario = true
                                    errorChat = null

                                    try {
                                        repositorio.agregarProductoInventarioCompartido(
                                            chatId = chatId,
                                            productoId = producto.id,
                                            cantidad = cantidadAportarDemo
                                        )

                                        cargarInventarioCompartido()
                                        mostrarStockPersonal = false
                                        productoPersonalSeleccionadoId = null
                                    } catch (e: Exception) {
                                        errorChat = e.message
                                            ?: "No se pudo agregar el producto al inventario compartido."
                                    } finally {
                                        actualizandoInventario = false
                                    }
                                }
                            } else if (producto == null) {
                                errorChat = "Selecciona un producto de tu inventario."
                            }
                        }
                    ) {
                        Text("Añadir al grupo", color = ChatAzul)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { mostrarStockPersonal = false }
                    ) {
                        Text("Volver", color = ChatGris)
                    }
                }
            )
        }
    }

    // CAMBIAR NOMBRE: SOLO LOCAL
    if (mostrarRenombrar) {
        AlertDialog(
            onDismissRequest = { mostrarRenombrar = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Cambiar nombre del grupo",
                    color = ChatTexto,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                CampoChat(
                    nuevoNombre,
                    { nuevoNombre = it },
                    "Nuevo nombre"
                )
            },
            confirmButton = {
                TextButton(
                    enabled = nuevoNombre.isNotBlank(),
                    onClick = {
                        nombreActual = nuevoNombre.trim()
                        mostrarRenombrar = false
                    }
                ) {
                    Text("Guardar", color = ChatAzul)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarRenombrar = false }) {
                    Text("Cancelar", color = ChatGris)
                }
            }
        )
    }

    // SALIR DEL GRUPO: CONFIRMACIÓN VISUAL
    if (mostrarSalir) {
        AlertDialog(
            onDismissRequest = { mostrarSalir = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Salir del grupo",
                    color = ChatTexto,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas salir de \"$nombreActual\"? " +
                            "Ya no aparecerá en tus grupos.",
                    color = ChatGris
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarSalir = false
                        alSalirGrupo()
                    }
                ) {
                    Text("Salir", color = ChatRojo)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSalir = false }) {
                    Text("Cancelar", color = ChatGris)
                }
            }
        )
    }
}

@Composable
private fun OpcionAccionChat(
    titulo: String,
    descripcion: String,
    color: Color,
    alClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color)
            .clickable(onClick = alClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                titulo,
                color = ChatTexto,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                descripcion,
                color = ChatGris,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun CampoChat(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    unaLinea: Boolean = true
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = {
            Text(etiqueta, color = ChatGris)
        },
        singleLine = unaLinea,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = ChatTexto,
            unfocusedTextColor = ChatTexto,
            focusedBorderColor = ChatAzul,
            unfocusedBorderColor = Color(0xFFD5DCEB),
            focusedLabelColor = ChatAzul,
            unfocusedLabelColor = ChatGris,
            cursorColor = ChatAzul,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}


    @Composable
    private fun BurbujaMensajeVisual(
        mensaje: MensajeVisual,
        usuarioActualId: Long?,
        procesando: Boolean,
        alVotar: (Long, Boolean) -> Unit,
        alReintentarAprobacion: (Long) -> Unit
    ) {
    val propuesta = mensaje.propuestaCombo

    if (propuesta != null) {
        val votosAceptados = propuesta.votos.values.count {
            it == "aceptar"
        }
        val totalIntegrantes = propuesta.integrantes.size

        val votoActual = usuarioActualId?.let {
            propuesta.votos[it.toString()]
        }

        val puedeVotar = propuesta.estado == "pendiente" &&
                usuarioActualId != null &&
                propuesta.integrantes.any {
                    it.usuarioId == usuarioActualId
                } &&
                votoActual == "pendiente"

        val puedeReintentar = propuesta.estado ==
                "aprobada_pendiente_creacion" &&
                usuarioActualId != null &&
                propuesta.integrantes.any {
                    it.usuarioId == usuarioActualId
                }

        val (estadoTexto, estadoColor) = when (propuesta.estado) {
            "pendiente" -> "Pendiente de votación" to ChatAzul
            "aprobada_pendiente_creacion" ->
                "Todos aceptaron · Pendiente de creación" to Color(0xFFB7791F)
            "creado" -> "Combo aprobado y creado" to Color(0xFF218838)
            "rechazado" -> "Propuesta rechazada" to Color(0xFFD14343)
            else -> propuesta.estado to ChatGris
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (mensaje.esMio) {
                Alignment.End
            } else {
                Alignment.Start
            }
        ) {
            if (!mensaje.esMio) {
                Text(
                    mensaje.remitente,
                    color = ChatAzul,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(0.92f),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        "PROPUESTA DE COMBO",
                        color = ChatAzul,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        propuesta.nombre,
                        color = ChatTexto,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (propuesta.descripcion.isNotBlank()) {
                        Text(
                            propuesta.descripcion,
                            color = ChatGris,
                            fontSize = 13.sp
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE8ECF3))

                    Text(
                        "Componentes",
                        color = ChatTexto,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )

                    propuesta.componentes.forEach { componente ->
                        Text(
                            "• ${componente.cantidad} × ${componente.nombre}",
                            color = ChatTexto,
                            fontSize = 13.sp
                        )
                        Text(
                            "  Aportado por ${componente.propietario}",
                            color = ChatGris,
                            fontSize = 11.sp
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE8ECF3))

                    Text(
                        "Precio de venta: $${propuesta.precioVenta}",
                        color = ChatAzul,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Text(
                        "Votos: $votosAceptados de $totalIntegrantes aceptaron",
                        color = ChatTexto,
                        fontSize = 12.sp
                    )

                    Text(
                        estadoTexto,
                        color = estadoColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )

                    if (puedeVotar) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                enabled = !procesando,
                                onClick = {
                                    alVotar(mensaje.id, true)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    if (procesando) "Procesando..." else "Aceptar",
                                    color = ChatVerde
                                )
                            }

                            TextButton(
                                enabled = !procesando,
                                onClick = {
                                    alVotar(mensaje.id, false)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "Rechazar",
                                    color = ChatRojo
                                )
                            }
                        }
                    }

                    if (puedeReintentar) {
                        TextButton(
                            enabled = !procesando,
                            onClick = {
                                alReintentarAprobacion(mensaje.id)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (procesando) {
                                    "Creando combo..."
                                } else {
                                    "Reintentar creación del combo"
                                },
                                color = ChatAzul
                            )
                        }
                    }

                    Text(
                        mensaje.hora,
                        modifier = Modifier.align(Alignment.End),
                        color = ChatGris,
                        fontSize = 10.sp
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (mensaje.esMio) {
                Alignment.End
            } else {
                Alignment.Start
            }
        ) {
            if (!mensaje.esMio) {
                Text(
                    mensaje.remitente,
                    color = ChatAzul,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .clip(
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (mensaje.esMio) 18.dp else 4.dp,
                            bottomEnd = if (mensaje.esMio) 4.dp else 18.dp
                        )
                    )
                    .background(if (mensaje.esMio) ChatAzul else Color.White)
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Text(
                    mensaje.contenido,
                    color = if (mensaje.esMio) Color.White else ChatTexto,
                    fontSize = 15.sp,
                    lineHeight = 21.sp
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    mensaje.hora,
                    modifier = Modifier.align(Alignment.End),
                    color = if (mensaje.esMio) {
                        Color.White.copy(alpha = 0.8f)
                    } else {
                        ChatGris
                    },
                    fontSize = 10.sp
                )
            }
        }
    }
}


@Composable
private fun EntradaMensajeReal(
    texto: String,
    alCambiarTexto: (String) -> Unit,
    enviando: Boolean,
    alAbrirOpciones: () -> Unit,
    alEnviar: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = alAbrirOpciones,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ChatAzulClaro)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Crear combo o actualizar inventario",
                    tint = ChatAzul,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(Modifier.width(7.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(ChatFondo)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = texto,
                    onValueChange = alCambiarTexto,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = ChatTexto,
                        fontSize = 15.sp
                    ),
                    decorationBox = { contenido ->
                        Box {
                            if (texto.isEmpty()) {
                                Text(
                                    "Escribe un mensaje...",
                                    color = ChatGris,
                                    fontSize = 14.sp
                                )
                            }
                            contenido()
                        }
                    }
                )
            }

            Spacer(Modifier.width(8.dp))

            IconButton(
                onClick = alEnviar,
                enabled = texto.isNotBlank() && !enviando,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(ChatAzul)
            ) {
                if (enviando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Enviar mensaje",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

