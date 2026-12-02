package mx.edu.utez.bibliotecanfc.network

import mx.edu.utez.bibliotecanfc.model.*
import retrofit2.Response
import retrofit2.http.*

interface BibliotecaApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<Usuario>

    @POST("api/auth/registro")
    suspend fun registrarUsuario(@Body request: RegistroRequest): Response<Usuario>

    @GET("api/admin/usuarios")
    suspend fun getUsuariosAdmin(): Response<List<Usuario>>

    @PUT("api/admin/usuarios/{matricula}/rol")
    suspend fun cambiarRolUsuario(
        @Path("matricula") matricula: String,
        @Body request: CambiarRolRequest
    ): Response<Usuario>

    @PUT("api/admin/usuarios/{matricula}/estado")
    suspend fun cambiarEstadoUsuario(
        @Path("matricula") matricula: String,
        @Body request: CambiarEstadoRequest
    ): Response<Usuario>

    @DELETE("api/admin/usuarios/{matricula}")
    suspend fun eliminarUsuario(@Path("matricula") matricula: String): Response<Unit>

    @GET("api/libros")
    suspend fun getAllLibros(): Response<List<Libro>>

    @GET("api/libros/alumno/{matricula}")
    suspend fun getLibrosPorAlumno(@Path("matricula") matricula: String): Response<List<Libro>>

    @GET("api/prestamos/activos")
    suspend fun getPrestamosActivos(): Response<List<Prestamo>>

    @POST("api/nfc/prestar")
    suspend fun prestarPorNfc(@Body request: NfcScanRequest): Response<NfcOperacionResponse>

    @POST("api/nfc/devolver")
    suspend fun devolverPorNfc(@Body request: NfcScanRequest): Response<NfcOperacionResponse>

    @POST("api/libros/vincular")
    suspend fun vincularTagNfc(@Body request: VincularTagRequest): Response<Libro>

    @DELETE("api/libros/{id}")
    suspend fun eliminarLibro(@Path("id") id: Long): Response<Unit>

    @GET("api/prestamos/historial/usuario/{matricula}")
    suspend fun getHistorialUsuario(@Path("matricula") matricula: String): Response<List<Prestamo>>

    @GET("api/prestamos/historial/trabajador/{matricula}")
    suspend fun getHistorialTrabajador(@Path("matricula") matricula: String): Response<List<Prestamo>>
}