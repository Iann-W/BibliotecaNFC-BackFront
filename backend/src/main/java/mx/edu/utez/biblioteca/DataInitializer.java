package mx.edu.utez.biblioteca;

import mx.edu.utez.biblioteca.model.Libro;
import mx.edu.utez.biblioteca.model.Usuario;
import mx.edu.utez.biblioteca.repository.LibroRepository;
import mx.edu.utez.biblioteca.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UsuarioRepository usuarioRepo, LibroRepository libroRepo) {
        return args -> {
            if (!usuarioRepo.existsById("UTEZ001")) {
                usuarioRepo.save(new Usuario("UTEZ001", "Administrador General", "admin", "ADMIN", true));
            }

            if (libroRepo.count() == 0) {
                libroRepo.save(new Libro("04:A1:B2:C3", "Clean Code", "Robert C. Martin", "Ingeniería de Software"));
                libroRepo.save(new Libro("04:D4:E5:F6", "Redes de Computadoras", "Andrew S. Tanenbaum", "Redes"));
                libroRepo.save(new Libro("04:11:22:33", "Sistemas Operativos Modernos", "Andrew S. Tanenbaum", "Sistemas"));
                libroRepo.save(new Libro("04:44:55:66", "Fundamentos de Bases de Datos", "Abraham Silberschatz", "Bases de Datos"));
                libroRepo.save(new Libro("04:77:88:99", "Kotlin en Acción", "Dmitry Jemerov", "Programación Móvil"));
            }
        };
    }
}