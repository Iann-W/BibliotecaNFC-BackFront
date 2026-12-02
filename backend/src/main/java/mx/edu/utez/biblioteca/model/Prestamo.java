//Funciona como nuestra bitácora o historial de movimientos. Cada vez que se presta un libro
// se crea un registro activo con la fecha y hora de salida; cuando el recepcionista escanea el
// chip de regreso, ese registro se marca como inactivo, guarda la fecha de entrega y registra
// qué empleado lo recibió.

package mx.edu.utez.biblioteca.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "prestamos")
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "libro_id")
    private Libro libro;

    @ManyToOne(optional = false)
    @JoinColumn(name = "alumno_matricula")
    private Usuario alumno;

    @ManyToOne
    @JoinColumn(name = "empleado_recepcion_matricula")
    private Usuario empleadoRecepcion; // Empleado que escaneó la devolución

    @Column(nullable = false)
    private LocalDateTime fechaPrestamo;

    private LocalDateTime fechaDevolucion;

    @Column(nullable = false)
    private boolean activo; // true = en préstamo, false = devuelto

    public Prestamo() {}

    public Prestamo(Libro libro, Usuario alumno) {
        this.libro = libro;
        this.alumno = alumno;
        this.fechaPrestamo = LocalDateTime.now();
        this.activo = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Libro getLibro() { return libro; }
    public void setLibro(Libro libro) { this.libro = libro; }

    public Usuario getAlumno() { return alumno; }
    public void setAlumno(Usuario alumno) { this.alumno = alumno; }

    public Usuario getEmpleadoRecepcion() { return empleadoRecepcion; }
    public void setEmpleadoRecepcion(Usuario empleadoRecepcion) { this.empleadoRecepcion = empleadoRecepcion; }

    public LocalDateTime getFechaPrestamo() { return fechaPrestamo; }
    public void setFechaPrestamo(LocalDateTime fechaPrestamo) { this.fechaPrestamo = fechaPrestamo; }

    public LocalDateTime getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDateTime fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}