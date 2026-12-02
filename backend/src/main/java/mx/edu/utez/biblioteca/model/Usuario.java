package mx.edu.utez.biblioteca.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    private String matricula;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String rol; // "ADMIN", "EMPLEADO", "ALUMNO"

    @Column(nullable = false)
    private boolean activo = true;

    public Usuario() {}

    public Usuario(String matricula, String nombre, String password, String rol, boolean activo) {
        this.matricula = matricula;
        this.nombre = nombre;
        this.password = password;
        this.rol = rol;
        this.activo = activo;
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}