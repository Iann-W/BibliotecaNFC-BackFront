package mx.edu.utez.bibliotecanfc.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mx.edu.utez.bibliotecanfc.model.Usuario
import mx.edu.utez.bibliotecanfc.viewmodel.BibliotecaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: BibliotecaViewModel,
    onLogout: () -> Unit
) {
    var usuarioAEliminar by remember { mutableStateOf<Usuario?>(null) }
    var busquedaMatricula by remember { mutableStateOf("") }

    val usuariosFiltrados = remember(viewModel.listaUsuariosAdmin, busquedaMatricula) {
        if (busquedaMatricula.isBlank()) {
            viewModel.listaUsuariosAdmin
        } else {
            viewModel.listaUsuariosAdmin.filter {
                it.matricula.contains(busquedaMatricula.trim(), ignoreCase = true)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.cargarUsuariosAdmin()
    }

    viewModel.usuarioHistorialSeleccionado?.let { cuenta ->
        HistorialCuentaDialog(
            cuenta = cuenta,
            historial = viewModel.historialSeleccionado,
            cargando = viewModel.cargandoHistorial,
            onDismiss = { viewModel.cerrarHistorialModal() }
        )
    }

    usuarioAEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { usuarioAEliminar = null },
            title = { Text("Confirmar baja de cuenta") },
            text = { Text("¿Seguro que deseas dar de baja a ${usuario.nombre} (${usuario.matricula})?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.darDeBajaUsuario(usuario.matricula)
                        usuarioAEliminar = null
                    }
                ) {
                    Text("Dar de baja", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { usuarioAEliminar = null }) {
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
                            text = "Panel de Administración",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Admin: ${viewModel.usuarioActual?.matricula ?: "UTEZ001"}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargarUsuariosAdmin() }) {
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

            item {
                Text(
                    text = "Cuentas Registradas (${usuariosFiltrados.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Toca una tarjeta para ver su historial de libros.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = busquedaMatricula,
                    onValueChange = { busquedaMatricula = it },
                    label = { Text("Buscar por matrícula...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (busquedaMatricula.isNotEmpty()) {
                            IconButton(onClick = { busquedaMatricula = "" }) {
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
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (busquedaMatricula.isBlank())
                                "No hay usuarios ni trabajadores registrados todavía."
                            else
                                "No se encontró ninguna cuenta con la matrícula '$busquedaMatricula'.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(usuariosFiltrados, key = { it.matricula }) { user ->
                    val esTrabajador = user.rol == "EMPLEADO"
                    Card(
                        onClick = { viewModel.abrirHistorialDeCuenta(user) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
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
                                    label = {
                                        Text(if (esTrabajador) "Trabajador" else "Usuario")
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = if (esTrabajador)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.secondaryContainer
                                    )
                                )
                            }

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = user.activo,
                                        onCheckedChange = { nuevoEstado ->
                                            viewModel.cambiarEstadoUsuario(user.matricula, nuevoEstado)
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (user.activo) "Activa" else "Inactiva",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val rolDestino = if (esTrabajador) "ALUMNO" else "EMPLEADO"
                                            viewModel.cambiarRolUsuario(user.matricula, rolDestino)
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.SwapHoriz,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (esTrabajador) "A Usuario" else "A Trabajador",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }

                                    IconButton(onClick = { usuarioAEliminar = user }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Dar de baja",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}