package mx.edu.utez.bibliotecanfc.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import mx.edu.utez.bibliotecanfc.model.Usuario
import mx.edu.utez.bibliotecanfc.viewmodel.BibliotecaViewModel

@Composable
fun LoginScreen(
    viewModel: BibliotecaViewModel,
    onLoginSuccess: (Usuario) -> Unit
) {
    var modoRegistro by remember { mutableStateOf(false) }
    var matricula by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.MenuBook,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Biblioteca NFC",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (modoRegistro) "Registro de Nuevo Usuario" else "Control de Préstamos por Proximidad",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(
            value = matricula,
            onValueChange = {
                matricula = it
                viewModel.limpiarMensaje()
            },
            label = { Text("Matrícula o Nómina") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (modoRegistro) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    viewModel.limpiarMensaje()
                },
                label = { Text("Nombre Completo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                viewModel.limpiarMensaje()
            },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        viewModel.mensajeEstado?.let { msg ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = msg,
                color = if (viewModel.esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (modoRegistro) {
                    viewModel.registrarNuevoAlumno(matricula, nombre, password) {
                        nombre = ""
                        password = ""
                        modoRegistro = false
                    }
                } else {
                    viewModel.login(matricula, password, onLoginSuccess)
                }
            },
            enabled = !viewModel.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(if (modoRegistro) "Registrarse como Usuario" else "Iniciar Sesión")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = {
                modoRegistro = !modoRegistro
                viewModel.limpiarMensaje()
            }
        ) {
            Text(
                text = if (modoRegistro)
                    "¿Ya tienes cuenta? Inicia sesión aquí"
                else
                    "¿No tienes cuenta? Regístrate aquí"
            )
        }
    }
}