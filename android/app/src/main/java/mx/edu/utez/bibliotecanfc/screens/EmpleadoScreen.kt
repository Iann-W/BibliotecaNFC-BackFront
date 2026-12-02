package mx.edu.utez.bibliotecanfc.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mx.edu.utez.bibliotecanfc.model.Libro
import mx.edu.utez.bibliotecanfc.nfc.NfcScanEffect
import mx.edu.utez.bibliotecanfc.viewmodel.BibliotecaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmpleadoScreen(
    viewModel: BibliotecaViewModel,
    onLogout: () -> Unit
) {
    var modoSeleccionado by remember { mutableIntStateOf(0) }

    var tituloNuevo by remember { mutableStateOf("") }
    var autorNuevo by remember { mutableStateOf("") }
    var categoriaNuevo by remember { mutableStateOf("") }

    var busquedaLibro by remember { mutableStateOf("") }
    var busquedaUsuario by remember { mutableStateOf("") }
    var libroAEliminar by remember { mutableStateOf<Libro?>(null) }

    val inventarioFiltrado = remember(viewModel.catalogoLibros, busquedaLibro) {
        if (busquedaLibro.isBlank()) {
            viewModel.catalogoLibros
        } else {
            viewModel.catalogoLibros.filter {
                it.titulo.contains(busquedaLibro.trim(), ignoreCase = true)
            }
        }
    }

    val usuariosFiltrados = remember(viewModel.listaUsuariosAdmin, busquedaUsuario) {
        if (busquedaUsuario.isBlank()) {
            viewModel.listaUsuariosAdmin
        } else {
            viewModel.listaUsuariosAdmin.filter {
                it.matricula.contains(busquedaUsuario.trim(), ignoreCase = true) ||
                        it.nombre.contains(busquedaUsuario.trim(), ignoreCase = true)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.cargarDatosEmpleado()
    }

    NfcScanEffect(enabled = !viewModel.isLoading && modoSeleccionado != 2) { uidHex ->
        if (modoSeleccionado == 0) {
            viewModel.procesarDevolucionEmpleado(uidHex)
        } else if (modoSeleccionado == 1) {
            viewModel.registrarTagDetectado(uidHex)
        }
    }

    viewModel.usuarioHistorialSeleccionado?.let { cuenta ->
        HistorialCuentaDialog(
            cuenta = cuenta,
            historial = viewModel.historialSeleccionado,
            cargando = viewModel.cargandoHistorial,
            onDismiss = { viewModel.cerrarHistorialModal() }
        )
    }

    libroAEliminar?.let { libro ->
        AlertDialog(
            onDismissRequest = { libroAEliminar = null },
            title = { Text("Eliminar libro") },
            text = {
                Text("¿Seguro que deseas eliminar '${libro.titulo}'? Su etiqueta NFC (${libro.nfcTagId}) quedará libre para vincularla a otro libro.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarLibro(libro)
                        libroAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { libroAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = viewModel.usuarioActual?.nombre ?: "Trabajador",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Panel Trabajador (${viewModel.usuarioActual?.matricula ?: ""})",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargarDatosEmpleado() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                    IconButton(onClick = {
                        viewModel.cerrarSesion()
                        onLogout()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Salir")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = modoSeleccionado) {
                Tab(
                    selected = modoSeleccionado == 0,
                    onClick = {
                        modoSeleccionado = 0
                        viewModel.limpiarMensaje()
                    },
                    text = { Text("Devolución") }
                )
                Tab(
                    selected = modoSeleccionado == 1,
                    onClick = {
                        modoSeleccionado = 1
                        viewModel.limpiarMensaje()
                    },
                    text = { Text("Registrar NFC") }
                )
                Tab(
                    selected = modoSeleccionado == 2,
                    onClick = {
                        modoSeleccionado = 2
                        viewModel.limpiarMensaje()
                    },
                    text = { Text("Usuarios") }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }

                viewModel.mensajeEstado?.let { msg ->
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (viewModel.esError)
                                    MaterialTheme.colorScheme.errorContainer
                                else
                                    MaterialTheme.colorScheme.tertiaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = msg,
                                modifier = Modifier.padding(12.dp),
                                color = if (viewModel.esError)
                                    MaterialTheme.colorScheme.onErrorContainer
                                else
                                    MaterialTheme.colorScheme.onTertiaryContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                when (modoSeleccionado) {
                    0 -> {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Contactless,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Modo Devolución Activo",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "Acerca el libro devuelto por el usuario para liberarlo al instante.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Préstamos Activos en Circulación (${viewModel.prestamosActivos.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (viewModel.prestamosActivos.isEmpty()) {
                            item {
                                Text(
                                    text = "Todos los libros están en estantería. No hay préstamos pendientes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            items(viewModel.prestamosActivos, key = { "act_${it.id}" }) { prestamo ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = prestamo.libro.titulo,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            text = "Usuario: ${prestamo.alumno.nombre} (${prestamo.alumno.matricula})",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = "Tag NFC: ${prestamo.libro.nfcTagId}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AddCircleOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Alta de Nuevo Libro con Sticker NFC",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OutlinedTextField(
                                        value = viewModel.ultimoTagEscaneado,
                                        onValueChange = { viewModel.registrarTagDetectado(it) },
                                        label = { Text("UID Etiqueta NFC (Acerca el sticker)") },
                                        placeholder = { Text("Ej. 04:A1:B2:C3") },
                                        trailingIcon = {
                                            Icon(
                                                Icons.Default.Contactless,
                                                contentDescription = "Esperando NFC",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = tituloNuevo,
                                        onValueChange = { tituloNuevo = it },
                                        label = { Text("Título del Libro *") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = autorNuevo,
                                        onValueChange = { autorNuevo = it },
                                        label = { Text("Autor *") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = categoriaNuevo,
                                        onValueChange = { categoriaNuevo = it },
                                        label = { Text("Categoría (Ej. Programación, Redes)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Button(
                                        onClick = {
                                            viewModel.vincularNuevoLibro(
                                                nfcTagId = viewModel.ultimoTagEscaneado,
                                                titulo = tituloNuevo,
                                                autor = autorNuevo,
                                                categoria = categoriaNuevo
                                            )
                                            if (!viewModel.esError) {
                                                tituloNuevo = ""
                                                autorNuevo = ""
                                                categoriaNuevo = ""
                                            }
                                        },
                                        enabled = !viewModel.isLoading,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Text("Guardar y Vincular Sticker NFC")
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            Text(
                                text = "Usuarios Registrados (${usuariosFiltrados.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Toca un usuario para ver su historial de libros.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = busquedaUsuario,
                                onValueChange = { busquedaUsuario = it },
                                label = { Text("Buscar por matrícula o nombre...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (busquedaUsuario.isNotEmpty()) {
                                        IconButton(onClick = { busquedaUsuario = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                                        }
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (usuariosFiltrados.isEmpty()) {
                            item {
                                Text(
                                    text = "No se encontraron usuarios.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            items(usuariosFiltrados, key = { "usr_${it.matricula}" }) { user ->
                                Card(
                                    onClick = { viewModel.abrirHistorialDeCuenta(user) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = user.nombre,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                            Text(
                                                text = "Matrícula: ${user.matricula}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        AssistChip(
                                            onClick = { viewModel.abrirHistorialDeCuenta(user) },
                                            label = { Text("Ver historial") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (modoSeleccionado != 2) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Inventario Completo (${inventarioFiltrado.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = busquedaLibro,
                            onValueChange = { busquedaLibro = it },
                            label = { Text("Buscar libro por nombre...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (busquedaLibro.isNotEmpty()) {
                                    IconButton(onClick = { busquedaLibro = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (inventarioFiltrado.isEmpty()) {
                        item {
                            Text(
                                text = "No se encontraron libros con ese nombre.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(inventarioFiltrado, key = { "inv_${it.id}" }) { libro ->
                            LibroItemCard(
                                libro = libro,
                                mostrarUid = true,
                                onEliminar = { libroAEliminar = libro }
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}