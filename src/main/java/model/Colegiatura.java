package model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * PRINCIPIO: MVC — Model
 * Representa la colegiatura (número de registro profesional) de un médico.
 * PRINCIPIO: S (Single Responsibility) — Solo representa datos de la colegiatura.
 */
public class Colegiatura implements Serializable {

    private static final long serialVersionUID = 1L;

    private int     id;
    private String  codigoColegiatura;
    private LocalDate fechaEmision;
    private String  estado;   // "VIGENTE", "VENCIDA", "ANULADA"

    // -------------------------------------------------------
    // Constructores
    // -------------------------------------------------------

    public Colegiatura() {}

    public Colegiatura(int id, String codigoColegiatura, LocalDate fechaEmision, String estado) {
        this.id                = id;
        this.codigoColegiatura = codigoColegiatura;
        this.fechaEmision      = fechaEmision;
        this.estado            = estado;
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

    public String getCodigoColegiatura() {
        return codigoColegiatura;
    }

    public void setCodigoColegiatura(String codigoColegiatura) {
        this.codigoColegiatura = codigoColegiatura;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
