package model;

import java.io.Serializable;

/**
 * PRINCIPIO: MVC — Model
 * Representa un servicio (especialidad médica) del sistema.
 * PRINCIPIO: S (Single Responsibility) — Solo representa datos del servicio.
 */
public class Servicio implements Serializable {

    private static final long serialVersionUID = 1L;

    private int    id;
    private String nombre;
    private String descripcion;

    // -------------------------------------------------------
    // Constructores
    // -------------------------------------------------------

    public Servicio() {}

    public Servicio(int id, String nombre, String descripcion) {
        this.id          = id;
        this.nombre      = nombre;
        this.descripcion = descripcion;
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
