package model;

import java.io.Serializable;

/**
 * PRINCIPIO: MVC — Model
 * Representa a un médico registrado en el sistema.
 * No contiene lógica de negocio; solo datos y sus accesores.
 * PRINCIPIO: S (Single Responsibility) — Solo representa datos del médico.
 */
public class Medico implements Serializable {

    private static final long serialVersionUID = 1L;

    private int     id;
    private int     usuarioId;
    private int     servicioId;
    private int     colegiaturaId;
    private String  telefono;
    private String  estado;          // "ACTIVO", "INACTIVO"

    // Datos enriquecidos (JOIN con usuario, servicio y colegiatura) para las vistas
    private String  nombre;
    private String  apellido;
    private String  especialidad;    // nombre del servicio
    private String  codigoColegiatura;
    private String  correo;

    // -------------------------------------------------------
    // Constructores
    // -------------------------------------------------------

    public Medico() {}

    public Medico(int id, int usuarioId, int servicioId, int colegiaturaId,
                  String telefono, String estado) {
        this.id            = id;
        this.usuarioId     = usuarioId;
        this.servicioId    = servicioId;
        this.colegiaturaId = colegiaturaId;
        this.telefono      = telefono;
        this.estado        = estado;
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

    public int getServicioId() {
        return servicioId;
    }

    public void setServicioId(int servicioId) {
        this.servicioId = servicioId;
    }

    public int getColegiaturaId() {
        return colegiaturaId;
    }

    public void setColegiaturaId(int colegiaturaId) {
        this.colegiaturaId = colegiaturaId;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    // --- Campos enriquecidos (JOIN) ---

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

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getCodigoColegiatura() {
        return codigoColegiatura;
    }

    public void setCodigoColegiatura(String codigoColegiatura) {
        this.codigoColegiatura = codigoColegiatura;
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

    /** Retorna nombre completo con prefijo "Dr./Dra." */
    public String getNombreCompleto() {
        return "Dr. " + nombre + " " + apellido;
    }

    /** Retorna nombre sin prefijo */
    public String getNombreSinPrefijo() {
        return nombre + " " + apellido;
    }

    @Override
    public String toString() {
        return "Medico{id=" + id + ", nombre='Dr. " + nombre + " " + apellido
                + "', especialidad='" + especialidad + "', estado='" + estado + "'}";
    }
}
