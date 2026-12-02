package mx.edu.utez.bibliotecanfc.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mx.edu.utez.bibliotecanfc.model.Prestamo
import mx.edu.utez.bibliotecanfc.model.Usuario

@Composable
fun HistorialCuentaDialog(
    cuenta: Usuario,
    historial: List<Prestamo>,
    cargando: Boolean,
    onDismiss: () -> Unit
) {
    val esTrabajador = cuenta.rol == "EMPLEADO"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = if (esTrabajador) "Libros Recibidos" else "Historial de Libros",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${cuenta.nombre} (${cuenta.matricula})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            if (cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (historial.isEmpty()) {
                Text(
                    text = if (esTrabajador)
                        "Este trabajador aún no ha recibido devoluciones."
                    else
                        "Este usuario aún no tiene movimientos en su historial.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(historial, key = { it.id }) { prestamo ->
                        HistorialPrestamoCard(
                            prestamo = prestamo,
                            modoTrabajador = esTrabajador
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
fun HistorialPrestamoCard(
    prestamo: Prestamo,
    modoTrabajador: Boolean = false
) {
    val fechaSalida = prestamo.fechaPrestamo.take(16).replace("T", " ")
    val fechaEntrada = prestamo.fechaDevolucion?.take(16)?.replace("T", " ")

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = prestamo.libro.titulo,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            text = if (prestamo.activo) "En préstamo" else "Devuelto",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }

            if (modoTrabajador) {
                Text(
                    text = "Entregado por: ${prestamo.alumno.nombre} (${prestamo.alumno.matricula})",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Fecha recepción: ${fechaEntrada ?: "-"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = "Préstamo: $fechaSalida",
                    style = MaterialTheme.typography.labelSmall
                )
                if (fechaEntrada != null) {
                    Text(
                        text = "Devolución: $fechaEntrada",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}