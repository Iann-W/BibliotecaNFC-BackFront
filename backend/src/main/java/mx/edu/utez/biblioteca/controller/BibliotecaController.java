package mx.edu.utez.biblioteca.controller;

import mx.edu.utez.biblioteca.model.Libro;
import mx.edu.utez.biblioteca.model.Prestamo;
import mx.edu.utez.biblioteca.model.Usuario;
import mx.edu.utez.biblioteca.repository.LibroRepository;
import mx.edu.utez.biblioteca.repository.PrestamoRepository;
import mx.edu.utez.biblioteca.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class BibliotecaController {

    private final UsuarioRepository usuarioRepo;
    private final LibroRepository libroRepo;
    private final PrestamoRepository prestamoRepo;

    public BibliotecaController(
            UsuarioRepository usuarioRepo,
            LibroRepository libroRepo,
            PrestamoRepository prestamoRepo
    ) {
        this.usuarioRepo = usuarioRepo;
        this.libroRepo = libroRepo;
        this.prestamoRepo = prestamoRepo;
    }

    // ==================== 1. AUTENTICACIÓN Y REGISTRO ====================

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String matricula = body.getOrDefault("matricula", "").trim();
        String password = body.getOrDefault("password", "").trim();

        Optional<Usuario> opt = usuarioRepo.findById(matricula);
        if (opt.isEmpty() || !opt.get().getPassword().equals(password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Matrícula o contraseña incorrecta"));
        }

        Usuario user = opt.get();
        if (!user.isActivo()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Tu cuenta está desactivada. Contacta al administrador."));
        }

        return ResponseEntity.ok(user);
    }

    @PostMapping("/auth/registro")
    public ResponseEntity<?> registrarUsuario(@RequestBody Map<String, String> body) {
        String matricula = body.getOrDefault("matricula", "").trim();
        String nombre = body.getOrDefault("nombre", "").trim();
        String password = body.getOrDefault("password", "").trim();

        if (matricula.isEmpty() || nombre.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Todos los campos son obligatorios"));
        }
        if (usuarioRepo.existsById(matricula)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "La matrícula ya se encuentra registrada"));
        }

        Usuario nuevo = new Usuario(matricula, nombre, password, "ALUMNO", true);
        usuarioRepo.save(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    // ==================== 2. ADMINISTRACIÓN DE CUENTAS ====================

    @GetMapping("/admin/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        List<Usuario> lista = usuarioRepo.findAll().stream()
                .filter(u -> !"ADMIN".equalsIgnoreCase(u.getRol()))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping("/admin/usuarios/{matricula}/rol")
    public ResponseEntity<?> cambiarRol(@PathVariable String matricula, @RequestBody Map<String, String> body) {
        Optional<Usuario> opt = usuarioRepo.findById(matricula);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        Usuario u = opt.get();
        if ("ADMIN".equalsIgnoreCase(u.getRol())) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se puede modificar el administrador"));
        }

        String nuevoRol = body.getOrDefault("rol", "ALUMNO").toUpperCase();
        if (!nuevoRol.equals("ALUMNO") && !nuevoRol.equals("EMPLEADO")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Rol inválido"));
        }

        u.setRol(nuevoRol);
        return ResponseEntity.ok(usuarioRepo.save(u));
    }

    @PutMapping("/admin/usuarios/{matricula}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable String matricula, @RequestBody Map<String, Boolean> body) {
        Optional<Usuario> opt = usuarioRepo.findById(matricula);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        Usuario u = opt.get();
        if ("ADMIN".equalsIgnoreCase(u.getRol())) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se puede desactivar al administrador"));
        }

        boolean activo = body.getOrDefault("activo", true);
        u.setActivo(activo);
        return ResponseEntity.ok(usuarioRepo.save(u));
    }

    @DeleteMapping("/admin/usuarios/{matricula}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable String matricula) {
        Optional<Usuario> opt = usuarioRepo.findById(matricula);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        Usuario u = opt.get();
        if ("ADMIN".equalsIgnoreCase(u.getRol())) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se puede eliminar al administrador"));
        }

        try {
            usuarioRepo.delete(u);
            return ResponseEntity.ok(Map.of("mensaje", "Usuario dado de baja correctamente"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Tiene préstamos en el historial. Desactiva su cuenta en lugar de borrarla."));
        }
    }

    // ==================== 3. CATÁLOGO Y ALTA DE LIBROS NFC ====================

    @GetMapping("/libros")
    public ResponseEntity<List<Libro>> listarLibros() {
        return ResponseEntity.ok(libroRepo.findAll());
    }

    @GetMapping("/libros/alumno/{matricula}")
    public ResponseEntity<List<Libro>> listarLibrosPorAlumno(@PathVariable String matricula) {
        List<Libro> prestados = libroRepo.findAll().stream()
                .filter(l -> "PRESTADO".equalsIgnoreCase(l.getEstado())
                        && l.getPrestadoA() != null
                        && matricula.equals(l.getPrestadoA().getMatricula()))
                .toList();
        return ResponseEntity.ok(prestados);
    }

    @PostMapping("/libros/vincular")
    public ResponseEntity<?> vincularNuevoLibro(@RequestBody Map<String, String> body) {
        String nfcTagId = body.getOrDefault("nfcTagId", "").trim();
        String titulo = body.getOrDefault("titulo", "").trim();
        String autor = body.getOrDefault("autor", "").trim();
        String categoria = body.getOrDefault("categoria", "General").trim();

        if (nfcTagId.isEmpty() || titulo.isEmpty() || autor.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El UID NFC, título y autor son obligatorios"));
        }

        boolean yaExiste = libroRepo.findAll().stream()
                .anyMatch(l -> nfcTagId.equalsIgnoreCase(l.getNfcTagId()));
        if (yaExiste) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Esta etiqueta NFC ya está vinculada a otro libro"));
        }

        Libro nuevo = new Libro();
        nuevo.setNfcTagId(nfcTagId);
        nuevo.setTitulo(titulo);
        nuevo.setAutor(autor);
        nuevo.setCategoria(categoria.isEmpty() ? "General" : categoria);
        nuevo.setEstado("DISPONIBLE");

        return ResponseEntity.status(HttpStatus.CREATED).body(libroRepo.save(nuevo));
    }

    // ==================== 4. PRÉSTAMOS Y DEVOLUCIONES NFC ====================

    @GetMapping("/prestamos/activos")
    public ResponseEntity<List<Prestamo>> listarPrestamosActivos() {
        List<Prestamo> activos = prestamoRepo.findAll().stream()
                .filter(Prestamo::isActivo)
                .toList();
        return ResponseEntity.ok(activos);
    }

    @PostMapping("/nfc/prestar")
    public ResponseEntity<?> prestarPorNfc(@RequestBody Map<String, String> body) {
        String nfcTagId = body.getOrDefault("nfcTagId", "").trim();
        String matricula = body.getOrDefault("matricula", "").trim();

        Optional<Libro> optLibro = libroRepo.findAll().stream()
                .filter(l -> nfcTagId.equalsIgnoreCase(l.getNfcTagId()))
                .findFirst();
        if (optLibro.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Etiqueta NFC no registrada en la biblioteca"));
        }

        Libro libro = optLibro.get();
        if (!"DISPONIBLE".equalsIgnoreCase(libro.getEstado())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "El libro '" + libro.getTitulo() + "' ya se encuentra prestado"));
        }

        Optional<Usuario> optAlumno = usuarioRepo.findById(matricula);
        if (optAlumno.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Alumno no encontrado"));
        }

        Usuario alumno = optAlumno.get();
        libro.setEstado("PRESTADO");
        libro.setPrestadoA(alumno);
        libroRepo.save(libro);

        Prestamo prestamo = new Prestamo();
        prestamo.setLibro(libro);
        prestamo.setAlumno(alumno);
        prestamo.setFechaPrestamo(LocalDateTime.now());
        prestamo.setActivo(true);
        prestamoRepo.save(prestamo);

        return ResponseEntity.ok(Map.of(
                "mensaje", "Préstamo registrado: " + libro.getTitulo(),
                "libro", libro
        ));
    }

    @PostMapping("/nfc/devolver")
    public ResponseEntity<?> devolverPorNfc(@RequestBody Map<String, String> body) {
        String nfcTagId = body.getOrDefault("nfcTagId", "").trim();
        String matriculaEmpleado = body.getOrDefault("matricula", "").trim();

        Optional<Libro> optLibro = libroRepo.findAll().stream()
                .filter(l -> nfcTagId.equalsIgnoreCase(l.getNfcTagId()))
                .findFirst();
        if (optLibro.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Etiqueta NFC no registrada en la biblioteca"));
        }

        Libro libro = optLibro.get();
        if ("DISPONIBLE".equalsIgnoreCase(libro.getEstado())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "El libro '" + libro.getTitulo() + "' ya está disponible en estantería"));
        }

        String nombreAlumnoAnterior = libro.getPrestadoA() != null
                ? libro.getPrestadoA().getNombre()
                : "Desconocido";

        Usuario empleado = usuarioRepo.findById(matriculaEmpleado).orElse(null);

        prestamoRepo.findAll().stream()
                .filter(p -> p.isActivo() && p.getLibro().getId().equals(libro.getId()))
                .findFirst()
                .ifPresent(p -> {
                    p.setActivo(false);
                    p.setFechaDevolucion(LocalDateTime.now());
                    p.setEmpleadoRecepcion(empleado);
                    prestamoRepo.save(p);
                });

        libro.setEstado("DISPONIBLE");
        libro.setPrestadoA(null);
        libroRepo.save(libro);

        return ResponseEntity.ok(Map.of(
                "mensaje", "Devolución exitosa: " + libro.getTitulo(),
                "alumnoAnterior", nombreAlumnoAnterior,
                "libro", libro
        ));
    }

    @DeleteMapping("/libros/{id}")
    public ResponseEntity<?> eliminarLibro(@PathVariable Long id) {
        Optional<Libro> opt = libroRepo.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Libro no encontrado"));
        }

        Libro libro = opt.get();
        if ("PRESTADO".equalsIgnoreCase(libro.getEstado())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "No puedes eliminar un libro prestado. Recibe primero su devolución."));
        }

        // Limpiar historial cerrado de este libro para evitar error de llave foránea y liberar el tag NFC
        List<Prestamo> historial = prestamoRepo.findAll().stream()
                .filter(p -> p.getLibro() != null && p.getLibro().getId().equals(id))
                .toList();
        prestamoRepo.deleteAll(historial);

        libroRepo.delete(libro);
        return ResponseEntity.ok(Map.of("mensaje", "Libro eliminado y sticker NFC liberado"));
    }

    // ==================== 5. HISTORIALES DE PRÉSTAMOS Y RECEPCIONES ====================

    // Historial completo de un Usuario (libros activos y devueltos)
    @GetMapping("/prestamos/historial/usuario/{matricula}")
    public ResponseEntity<List<Prestamo>> historialPorUsuario(@PathVariable String matricula) {
        List<Prestamo> lista = prestamoRepo.findAll().stream()
                .filter(p -> p.getAlumno() != null
                        && matricula.equalsIgnoreCase(p.getAlumno().getMatricula()))
                .sorted((a, b) -> Long.compare(b.getId(), a.getId()))
                .toList();
        return ResponseEntity.ok(lista);
    }

    // Historial de libros recibidos por un Trabajador
    @GetMapping("/prestamos/historial/trabajador/{matricula}")
    public ResponseEntity<List<Prestamo>> historialPorTrabajador(@PathVariable String matricula) {
        List<Prestamo> lista = prestamoRepo.findAll().stream()
                .filter(p -> p.getEmpleadoRecepcion() != null
                        && matricula.equalsIgnoreCase(p.getEmpleadoRecepcion().getMatricula()))
                .sorted((a, b) -> Long.compare(b.getId(), a.getId()))
                .toList();
        return ResponseEntity.ok(lista);
    }
}