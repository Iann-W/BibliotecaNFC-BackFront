package mx.edu.utez.bibliotecanfc.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.edu.utez.bibliotecanfc.model.*
import mx.edu.utez.bibliotecanfc.network.RetrofitClient
import org.json.JSONObject

class BibliotecaViewModel : ViewModel() {

    var usuarioActual by mutableStateOf<Usuario?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var mensajeEstado by mutableStateOf<String?>(null)
        private set

    var esError by mutableStateOf(false)
        private set

    var catalogoLibros by mutableStateOf<List<Libro>>(emptyList())
        private set

    var misLibrosPrestados by mutableStateOf<List<Libro>>(emptyList())
        private set

    var prestamosActivos by mutableStateOf<List<Prestamo>>(emptyList())
        private set

    var listaUsuariosAdmin by mutableStateOf<List<Usuario>>(emptyList())
        private set

    var ultimoTagEscaneado by mutableStateOf("")
        private set

    // --- ESTADOS DE HISTORIAL ---
    var miHistorialAlumno by mutableStateOf<List<Prestamo>>(emptyList())
        private set

    var historialSeleccionado by mutableStateOf<List<Prestamo>>(emptyList())
        private set

    var usuarioHistorialSeleccionado by mutableStateOf<Usuario?>(null)
        private set

    var cargandoHistorial by mutableStateOf(false)
        private set

    fun cerrarHistorialModal() {
        usuarioHistorialSeleccionado = null
        historialSeleccionado = emptyList()
    }

    fun abrirHistorialDeCuenta(cuenta: Usuario) {
        usuarioHistorialSeleccionado = cuenta
        historialSeleccionado = emptyList()
        viewModelScope.launch {
            cargandoHistorial = true
            try {
                val res = if (cuenta.rol == "EMPLEADO") {
                    RetrofitClient.api.getHistorialTrabajador(cuenta.matricula)
                } else {
                    RetrofitClient.api.getHistorialUsuario(cuenta.matricula)
                }
                if (res.isSuccessful) {
                    historialSeleccionado = res.body() ?: emptyList()
                }
            } catch (_: Exception) {
                historialSeleccionado = emptyList()
            } finally {
                cargandoHistorial = false
            }
        }
    }

    fun limpiarMensaje() {
        mensajeEstado = null
        esError = false
    }

    fun registrarTagDetectado(uid: String) {
        ultimoTagEscaneado = uid
    }

    fun login(matricula: String, password: String, onSuccess: (Usuario) -> Unit) {
        if (matricula.isBlank() || password.isBlank()) {
            mostrarError("Ingresa matrícula y contraseña")
            return
        }
        viewModelScope.launch {
            isLoading = true
            limpiarMensaje()
            try {
                val res = RetrofitClient.api.login(LoginRequest(matricula.trim(), password.trim()))
                if (res.isSuccessful && res.body() != null) {
                    val user = res.body()!!
                    usuarioActual = user
                    onSuccess(user)
                } else {
                    mostrarError(extraerError(res.errorBody()?.string(), "Credenciales incorrectas"))
                }
            } catch (e: Exception) {
                mostrarError("Sin conexión con el servidor: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    fun registrarNuevoAlumno(matricula: String, nombre: String, password: String, onRegistroExitoso: () -> Unit) {
        if (matricula.isBlank() || nombre.isBlank() || password.isBlank()) {
            mostrarError("Completa matrícula, nombre y contraseña")
            return
        }
        viewModelScope.launch {
            isLoading = true
            limpiarMensaje()
            try {
                val res = RetrofitClient.api.registrarUsuario(
                    RegistroRequest(matricula.trim(), nombre.trim(), password.trim())
                )
                if (res.isSuccessful && res.body() != null) {
                    esError = false
                    mensajeEstado = "Cuenta registrada como Usuario. Ya puedes iniciar sesión."
                    onRegistroExitoso()
                } else {
                    mostrarError(extraerError(res.errorBody()?.string(), "No se pudo completar el registro"))
                }
            } catch (e: Exception) {
                mostrarError("Error de red al registrar: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    fun cerrarSesion() {
        usuarioActual = null
        catalogoLibros = emptyList()
        misLibrosPrestados = emptyList()
        prestamosActivos = emptyList()
        listaUsuariosAdmin = emptyList()
        ultimoTagEscaneado = ""
        limpiarMensaje()
    }

    // --- FUNCIONES EXCLUSIVAS ADMIN ---
    fun cargarUsuariosAdmin() {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = RetrofitClient.api.getUsuariosAdmin()
                if (res.isSuccessful) {
                    listaUsuariosAdmin = res.body() ?: emptyList()
                } else {
                    mostrarError("No se pudo cargar la lista de cuentas")
                }
            } catch (e: Exception) {
                mostrarError("Error de red: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    fun cambiarRolUsuario(matricula: String, nuevoRol: String) {
        viewModelScope.launch {
            isLoading = true
            limpiarMensaje()
            try {
                val res = RetrofitClient.api.cambiarRolUsuario(matricula, CambiarRolRequest(nuevoRol))
                if (res.isSuccessful) {
                    esError = false
                    val etiqueta = if (nuevoRol == "EMPLEADO") "Trabajador" else "Usuario"
                    mensajeEstado = "Rol de $matricula actualizado a $etiqueta"
                    cargarUsuariosAdmin()
                } else {
                    mostrarError(extraerError(res.errorBody()?.string(), "Error al cambiar rol"))
                }
            } catch (e: Exception) {
                mostrarError("Error de red: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    fun cambiarEstadoUsuario(matricula: String, activo: Boolean) {
        viewModelScope.launch {
            isLoading = true
            limpiarMensaje()
            try {
                val res = RetrofitClient.api.cambiarEstadoUsuario(matricula, CambiarEstadoRequest(activo))
                if (res.isSuccessful) {
                    esError = false
                    mensajeEstado = if (activo) "Cuenta $matricula activada" else "Cuenta $matricula desactivada"
                    cargarUsuariosAdmin()
                } else {
                    mostrarError(extraerError(res.errorBody()?.string(), "Error al cambiar estado"))
                }
            } catch (e: Exception) {
                mostrarError("Error de red: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    fun darDeBajaUsuario(matricula: String) {
        viewModelScope.launch {
            isLoading = true
            limpiarMensaje()
            try {
                val res = RetrofitClient.api.eliminarUsuario(matricula)
                if (res.isSuccessful) {
                    esError = false
                    mensajeEstado = "Usuario $matricula dado de baja"
                    cargarUsuariosAdmin()
                } else {
                    mostrarError(extraerError(res.errorBody()?.string(), "No se pudo dar de baja"))
                }
            } catch (e: Exception) {
                mostrarError("Error de red: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    // --- FUNCIONES ALUMNO ---
    fun cargarDatosAlumno() {
        val matricula = usuarioActual?.matricula ?: return
        viewModelScope.launch {
            isLoading = true
            try {
                val resCat = RetrofitClient.api.getAllLibros()
                if (resCat.isSuccessful) catalogoLibros = resCat.body() ?: emptyList()

                val resMis = RetrofitClient.api.getLibrosPorAlumno(matricula)
                if (resMis.isSuccessful) misLibrosPrestados = resMis.body() ?: emptyList()

                val resHist = RetrofitClient.api.getHistorialUsuario(matricula)
                if (resHist.isSuccessful) miHistorialAlumno = resHist.body() ?: emptyList()
            } catch (e: Exception) {
                mostrarError("Error al cargar libros: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    fun procesarPrestamoAlumno(nfcTagId: String) {
        val matricula = usuarioActual?.matricula ?: return
        if (isLoading) return
        viewModelScope.launch {
            isLoading = true
            limpiarMensaje()
            try {
                val res = RetrofitClient.api.prestarPorNfc(NfcScanRequest(nfcTagId, matricula))
                if (res.isSuccessful && res.body() != null) {
                    esError = false
                    mensajeEstado = res.body()!!.mensaje
                    cargarDatosAlumno()
                } else {
                    mostrarError(extraerError(res.errorBody()?.string(), "No se pudo prestar el libro"))
                }
            } catch (e: Exception) {
                mostrarError("Error de red al escanear: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    // --- FUNCIONES EMPLEADO / TRABAJADOR ---
    fun cargarDatosEmpleado() {
        viewModelScope.launch {
            isLoading = true
            try {
                val resCat = RetrofitClient.api.getAllLibros()
                if (resCat.isSuccessful) catalogoLibros = resCat.body() ?: emptyList()

                val resPrest = RetrofitClient.api.getPrestamosActivos()
                if (resPrest.isSuccessful) prestamosActivos = resPrest.body() ?: emptyList()

                val resUsers = RetrofitClient.api.getUsuariosAdmin()
                if (resUsers.isSuccessful) {
                    listaUsuariosAdmin = (resUsers.body() ?: emptyList())
                        .filter { it.rol == "ALUMNO" }
                }
            } catch (e: Exception) {
                mostrarError("Error al cargar panel: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    fun procesarDevolucionEmpleado(nfcTagId: String) {
        val matricula = usuarioActual?.matricula ?: return
        if (isLoading) return
        viewModelScope.launch {
            isLoading = true
            limpiarMensaje()
            try {
                val res = RetrofitClient.api.devolverPorNfc(NfcScanRequest(nfcTagId, matricula))
                if (res.isSuccessful && res.body() != null) {
                    esError = false
                    val body = res.body()!!
                    val detalleAlumno = body.alumnoAnterior?.let { " (Devuelto por: $it)" } ?: ""
                    mensajeEstado = "${body.mensaje}$detalleAlumno"
                    cargarDatosEmpleado()
                } else {
                    mostrarError(extraerError(res.errorBody()?.string(), "No se pudo registrar la devolución"))
                }
            } catch (e: Exception) {
                mostrarError("Error de red al devolver: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    fun vincularNuevoLibro(nfcTagId: String, titulo: String, autor: String, categoria: String) {
        if (nfcTagId.isBlank() || titulo.isBlank() || autor.isBlank()) {
            mostrarError("Escanea una etiqueta y llena título y autor")
            return
        }
        viewModelScope.launch {
            isLoading = true
            limpiarMensaje()
            try {
                val res = RetrofitClient.api.vincularTagNfc(
                    VincularTagRequest(
                        nfcTagId = nfcTagId.trim(),
                        titulo = titulo.trim(),
                        autor = autor.trim(),
                        categoria = categoria.ifBlank { "General" }.trim()
                    )
                )
                if (res.isSuccessful && res.body() != null) {
                    esError = false
                    mensajeEstado = "Libro '${res.body()!!.titulo}' vinculado al tag $nfcTagId"
                    ultimoTagEscaneado = ""
                    cargarDatosEmpleado()
                } else {
                    mostrarError(extraerError(res.errorBody()?.string(), "Error al vincular etiqueta NFC"))
                }
            } catch (e: Exception) {
                mostrarError("Error de red: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }

    private fun mostrarError(msg: String) {
        esError = true
        mensajeEstado = msg
    }

    private fun extraerError(errorJson: String?, fallback: String): String {
        if (errorJson.isNullOrBlank()) return fallback
        return try {
            val obj = JSONObject(errorJson)
            obj.optString("error", obj.optString("mensaje", fallback))
        } catch (_: Exception) {
            fallback
        }
    }

    fun eliminarLibro(libro: Libro) {
        viewModelScope.launch {
            isLoading = true
            limpiarMensaje()
            try {
                val res = RetrofitClient.api.eliminarLibro(libro.id)
                if (res.isSuccessful) {
                    esError = false
                    mensajeEstado = "Libro '${libro.titulo}' eliminado. Sticker ${libro.nfcTagId} libre."
                    cargarDatosEmpleado()
                } else {
                    mostrarError(extraerError(res.errorBody()?.string(), "No se pudo eliminar el libro"))
                }
            } catch (e: Exception) {
                mostrarError("Error de red al eliminar: ${e.localizedMessage}")
            } finally {
                isLoading = false
            }
        }
    }
}