package mx.edu.utez.bibliotecanfc.model

data class Usuario(
    val matricula: String,
    val nombre: String,
    val password: String? = null,
    val rol: String, // "ADMIN", "EMPLEADO" o "ALUMNO"
    val activo: Boolean = true
)

data class Libro(
    val id: Long,
    val nfcTagId: String,
    val titulo: String,
    val autor: String,
    val categoria: String?,
    val estado: String,
    val prestadoA: Usuario?
)

data class Prestamo(
    val id: Long,
    val libro: Libro,
    val alumno: Usuario,
    val empleadoRecepcion: Usuario?,
    val fechaPrestamo: String,
    val fechaDevolucion: String?,
    val activo: Boolean
)

data class LoginRequest(val matricula: String, val password: String)
data class RegistroRequest(val matricula: String, val nombre: String, val password: String)
data class CambiarRolRequest(val rol: String)
data class CambiarEstadoRequest(val activo: Boolean)
data class NfcScanRequest(val nfcTagId: String, val matricula: String)
data class VincularTagRequest(
    val nfcTagId: String,
    val titulo: String,
    val autor: String,
    val categoria: String
)

data class NfcOperacionResponse(
    val mensaje: String,
    val alumnoAnterior: String? = null,
    val libro: Libro? = null
)