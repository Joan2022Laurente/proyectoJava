package model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * PRINCIPIO: MVC — Model
 * Representa a un paciente registrado en el sistema.
 * No contiene lógica de negocio; solo datos y sus accesores.
 * PRINCIPIO: S (Single Responsibility) — Solo representa datos del paciente.
 */
public class Paciente implements Serializable {

    private static final long serialVersionUID = 1L;

    private int       id;
    private int       usuarioId;
    private String    nombre;
    private String    apellido;
    private String    dni;
    private String    telefono;
    private String    direccion;
    private LocalDate fechaNacimiento;
    private String    sexo;

    // Datos de usuario asociado (para mostrar en vistas)
    private String correo;
    private String estado;

    // -------------------------------------------------------
    // Constructores
    // -------------------------------------------------------

    public Paciente() {}

    public Paciente(int id, int usuarioId, String nombre, String apellido,
                    String dni, String telefono, String direccion,
                    LocalDate fechaNacimiento, String sexo) {
        this.id              = id;
        this.usuarioId       = usuarioId;
        this.nombre          = nombre;
        this.apellido        = apellido;
        this.dni             = dni;
        this.telefono        = telefono;
        this.direccion       = direccion;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo            = sexo;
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

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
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

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    // -------------------------------------------------------
    // Métodos de utilidad
    // -------------------------------------------------------

    /** Retorna nombre completo: nombre + apellido */
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    @Override
    public String toString() {
        return "Paciente{id=" + id + ", nombre='" + nombre + " " + apellido + "', dni='" + dni + "'}";
    }
}
