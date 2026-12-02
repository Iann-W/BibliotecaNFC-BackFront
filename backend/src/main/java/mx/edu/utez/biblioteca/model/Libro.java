//Es la tabla libros. Guarda los datos del ejemplar, su estado (DISPONIBLE o PRESTADO),
// el identificador único de su chip NFC (nfcTagId con restricción única para no repetir chips)
// y una llave foránea (prestadoA) que apunta al alumno que lo tiene en ese momento.

package mx.edu.utez.biblioteca.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String nfcTagId; // UID hexadecimal del chip NFC (ej. "04A2B3C4")

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String autor;

    private String categoria;

    @Column(nullable = false)
    private String estado; // "DISPONIBLE" o "PRESTADO"

    @ManyToOne
    @JoinColumn(name = "prestado_a_matricula")
    private Usuario prestadoA; // Null si está DISPONIBLE

    public Libro() {}

    public Libro(String nfcTagId, String titulo, String autor, String categoria) {
        this.nfcTagId = nfcTagId;
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
        this.estado = "DISPONIBLE";
        this.prestadoA = null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNfcTagId() { return nfcTagId; }
    public void setNfcTagId(String nfcTagId) { this.nfcTagId = nfcTagId; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Usuario getPrestadoA() { return prestadoA; }
    public void setPrestadoA(Usuario prestadoA) { this.prestadoA = prestadoA; }
}