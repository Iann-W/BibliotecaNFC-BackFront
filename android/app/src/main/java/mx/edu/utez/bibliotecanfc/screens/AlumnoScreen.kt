package mx.edu.utez.bibliotecanfc.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.Delete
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
fun AlumnoScreen(
    viewModel: BibliotecaViewModel,
    onLogout: () -> Unit
) {
    var busquedaLibro by remember { mutableStateOf("") }

    val catalogoFiltrado = remember(viewModel.catalogoLibros, busquedaLibro) {
        if (busquedaLibro.isBlank()) {
            viewModel.catalogoLibros
        } else {
            viewModel.catalogoLibros.filter {
                it.titulo.contains(busquedaLibro.trim(), ignoreCase = true)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.cargarDatosAlumno()
    }

    NfcScanEffect(enabled = !viewModel.isLoading) { uidHex ->
        viewModel.procesarPrestamoAlumno(uidHex)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = viewModel.usuarioActual?.nombre ?: "Usuario",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Rol: Usuario (${viewModel.usuarioActual?.matricula ?: ""})",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargarDatosAlumno() }) {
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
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
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Escáner NFC Activo",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Acerca la etiqueta NFC de un libro disponible a la parte trasera de tu teléfono para pedirlo prestado.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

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

            item {
                Text(
                    text = "Mis Libros Prestados (${viewModel.misLibrosPrestados.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (viewModel.misLibrosPrestados.isEmpty()) {
                item {
                    Text(
                        text = "No tienes préstamos activos en este momento.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(viewModel.misLibrosPrestados, key = { "prest_${it.id}" }) { libro ->
                    LibroItemCard(libro = libro, mostrarUid = false)
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Mi Historial (${viewModel.miHistorialAlumno.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (viewModel.miHistorialAlumno.isEmpty()) {
                item {
                    Text(
                        text = "Aún no tienes historial de libros pedidos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(viewModel.miHistorialAlumno, key = { "hist_${it.id}" }) { prestamo ->
                    HistorialPrestamoCard(prestamo = prestamo, modoTrabajador = false)
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Catálogo General (${catalogoFiltrado.size})",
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

            if (catalogoFiltrado.isEmpty()) {
                item {
                    Text(
                        text = "No se encontraron libros con ese nombre.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(catalogoFiltrado, key = { "cat_${it.id}" }) { libro ->
                    LibroItemCard(libro = libro, mostrarUid = false)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun LibroItemCard(
    libro: Libro,
    mostrarUid: Boolean,
    onEliminar: (() -> Unit)? = null
) {
    val disponible = libro.estado == "DISPONIBLE"
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = libro.titulo,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "${libro.autor} • ${libro.categoria ?: "General"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (mostrarUid) {
                    Text(
                        text = "NFC UID: ${libro.nfcTagId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            AssistChip(
                onClick = {},
                label = {
                    Text(
                        text = if (disponible) "Disponible" else "Prestado",
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (disponible)
                        MaterialTheme.colorScheme.secondaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer
                )
            )
            if (onEliminar != null) {
                IconButton(onClick = onEliminar) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar libro",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}