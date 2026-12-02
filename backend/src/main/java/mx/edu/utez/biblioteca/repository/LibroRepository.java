//Son las interfaces que extienden de JpaRepository para conectarnos con la base de datos sin
// escribir SQL manual. Gracias a Spring Data JPA, solo declarando métodos como
// findByNfcTagIdIgnoreCase o findFirstByLibroIdAndActivoTrue, el framework genera las consultas
// por debajo.

package mx.edu.utez.biblioteca.repository;

import mx.edu.utez.biblioteca.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    Optional<Libro> findByNfcTagIdIgnoreCase(String nfcTagId);
    List<Libro> findByPrestadoAMatricula(String matricula);
}