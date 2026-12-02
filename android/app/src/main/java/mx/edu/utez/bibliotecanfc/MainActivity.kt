package mx.edu.utez.bibliotecanfc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import mx.edu.utez.bibliotecanfc.screens.AdminScreen
import mx.edu.utez.bibliotecanfc.screens.AlumnoScreen
import mx.edu.utez.bibliotecanfc.screens.EmpleadoScreen
import mx.edu.utez.bibliotecanfc.screens.LoginScreen
import mx.edu.utez.bibliotecanfc.viewmodel.BibliotecaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val navController = rememberNavController()
                    val viewModel: BibliotecaViewModel = viewModel()

                    NavHost(
                        navController = navController,
                        startDestination = "login"
                    ) {
                        composable("login") {
                            LoginScreen(
                                viewModel = viewModel,
                                onLoginSuccess = { usuario ->
                                    val destino = when (usuario.rol.uppercase()) {
                                        "ADMIN" -> "admin"
                                        "EMPLEADO" -> "empleado"
                                        else -> "alumno"
                                    }
                                    navController.navigate(destino) {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("admin") {
                            AdminScreen(
                                viewModel = viewModel,
                                onLogout = {
                                    navController.navigate("login") {
                                        popUpTo("admin") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("alumno") {
                            AlumnoScreen(
                                viewModel = viewModel,
                                onLogout = {
                                    navController.navigate("login") {
                                        popUpTo("alumno") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("empleado") {
                            EmpleadoScreen(
                                viewModel = viewModel,
                                onLogout = {
                                    navController.navigate("login") {
                                        popUpTo("empleado") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}