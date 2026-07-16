package model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * PRINCIPIO: MVC — Model
 * Clase base que representa a un usuario del sistema.
 * No contiene lógica de negocio; solo datos y sus accesores.
 * PRINCIPIO: S (Single Responsibility) — Solo representa datos de usuario.
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private int    id;
    private String nombre;
    private String apellido;
    private String correo;
    private String contrasena;   // siempre almacenada como hash SHA-256
    private String rol;          // "PACIENTE", "MEDICO", "ADMIN"
    private String estado;       // "ACTIVO", "INACTIVO"
    private LocalDate fechaRegistro;

    // -------------------------------------------------------
    // Constructores
    // -------------------------------------------------------

    public Usuario() {}

    public Usuario(int id, String nombre, String apellido, String correo, String contrasena,
                   String rol, String estado, LocalDate fechaRegistro) {
        this.id             = id;
        this.nombre         = nombre;
        this.apellido       = apellido;
        this.correo         = correo;
        this.contrasena     = contrasena;
        this.rol            = rol;
        this.estado         = estado;
        this.fechaRegistro  = fechaRegistro;
    }

    // -------------------------------------------------------
    // Getters y Setters
    // -------------------------------------------------------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    // -------------------------------------------------------
    // Métodos de utilidad
    // -------------------------------------------------------

    public boolean esAdmin() {
        return "ADMIN".equals(this.rol);
    }

    public boolean esMedico() {
        return "MEDICO".equals(this.rol);
    }

    public boolean esPaciente() {
        return "PACIENTE".equals(this.rol);
    }

    public boolean estaActivo() {
        return "ACTIVO".equals(this.estado);
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", correo='" + correo + "', rol='" + rol + "', estado='" + estado + "'}";
    }
}
