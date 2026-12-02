**MATRICULAS DEL EQUIPO:**
20233tn184   -> Copado Vargas Jorge Martin
20233tn162   -> Rios Peña Abraham
20253ds017   -> Tellez Flores Ian Waldo
20253ds024   -> Modesto Cruz Bastian Azael

**Descripción del proyecto:**
BibliotecaNFC es una aplicación móvil nativa para Android 
(mx.edu.utez.bibliotecanfc) desarrollada en Kotlin con 
Jetpack Compose y Retrofit, orientada a gestionar el préstamo y 
devolución de libros de una biblioteca mediante etiquetas NFC 
(lector de UID en formato hexadecimal) y consumo de una API REST 
(Spring Boot).

El sistema opera con tres roles de usuario:
* **Alumno (ALUMNO):** Consulta el catálogo de libros, 
visualiza sus préstamos activos e historial, y solicita 
préstamos escaneando la etiqueta NFC del libro.

*  **Empleado / Trabajador (EMPLEADO):** Registra devoluciones 
escaneando tags NFC, vincula nuevas etiquetas NFC a libros 
en el catálogo, elimina ejemplares y consulta préstamos activos 
e historiales.

* **Administrador (ADMIN):** Gestiona las cuentas del sistema 
(cambio de rol, activación/desactivación y bajas) y consulta el 
historial de movimientos


**Instrucciones básicas de ejecución:**

**1. Requisitos previos:**

* Android Studio con soporte para Kotlin y Gradle 
(proyecto configurado con minSdk = 26 y targetSdk = 37).

* Dispositivo físico Android con hardware NFC 
(android.hardware.nfc es obligatorio en el manifiesto) para 
probar el escaneo de etiquetas.

* Servidor Backend (Spring Boot) corriendo y accesible en el puerto 8080.

**2. Configuración de red:**
* Por defecto, RetrofitClient.kt apunta a http://localhost:8080/
* Si ejecutas la app en un teléfono físico, actualiza BASE_URL en app/src/main/java/mx/edu/utez/bibliotecanfc/network/RetrofitClient.kt
con la IP local de tu servidor (ej. [http://192.168.1.](http://192.168.1.)X:8080/) 
o redirige el puerto por USB usando adb reverse tcp:8080 tcp:8080 (la app ya tiene habilitado usesCleartextTraffic="true" para tráfico HTTP).

**3. Compilación y despliegue:**
* Abre la carpeta interna BibliotecaNFC-App-main en Android Studio, 
sincroniza Gradle y ejecuta el módulo app en tu dispositivo físico (
también se incluye un APK de depuración precompilado en app/build/intermediates/apk/debug/app-debug.apk).

**== Endpoints consumidos por la aplicación ==**

### Autenticación
* **POST** `/api/auth/login` - Inicia sesión con `matricula` y `password`.
* **POST** `/api/auth/registro` - Registra una nueva cuenta de alumno.

### Administración
* **GET** `/api/admin/usuarios` - Lista todas las cuentas registradas.
* **PUT** `/api/admin/usuarios/{matricula}/rol` - Cambia el rol de un usuario (`EMPLEADO` / `ALUMNO`).
* **PUT** `/api/admin/usuarios/{matricula}/estado` - Activa o desactiva una cuenta.
* **DELETE** `/api/admin/usuarios/{matricula}` - Da de baja/elimina un usuario.

### Libros
* **GET** `/api/libros` - Obtiene el catálogo completo de libros.
* **GET** `/api/libros/alumno/{matricula}` - Lista los libros prestados actualmente a un alumno.
* **POST** `/api/libros/vincular` - Asocia un `nfcTagId` con los datos de un libro nuevo.
* **DELETE** `/api/libros/{id}` - Elimina un libro y libera su etiqueta NFC.

### Operaciones NFC
* **POST** `/api/nfc/prestar` - Registra el préstamo de un libro al escanear su tag (`nfcTagId`, `matricula`).
* **POST** `/api/nfc/devolver` - Registra la devolución de un libro escaneado por un empleado.

### Préstamos e Historial
* **GET** `/api/prestamos/activos` - Consulta todos los préstamos vigentes.
* **GET** `/api/prestamos/historial/usuario/{matricula}` - Obtiene el historial de préstamos de un alumno.
* **GET** `/api/prestamos/historial/trabajador/{matricula}` - Obtiene el historial de recepciones de un empleado.