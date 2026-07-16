package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * PRINCIPIO: MVC — Model
 * Representa un slot de disponibilidad (horario) de un médico.
 * PRINCIPIO: S (Single Responsibility) — Solo representa datos del horario.
 */
public class Horario implements Serializable {

    private static final long serialVersionUID = 1L;

    private int     id;
    private int     medicoId;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String  disponibilidad;   // "LIBRE", "OCUPADO"

    // -------------------------------------------------------
    // Constructores
    // -------------------------------------------------------

    public Horario() {}

    public Horario(int id, int medicoId, LocalDate fecha, LocalTime horaInicio,
                   LocalTime horaFin, String disponibilidad) {
        this.id            = id;
        this.medicoId      = medicoId;
        this.fecha         = fecha;
        this.horaInicio    = horaInicio;
        this.horaFin       = horaFin;
        this.disponibilidad = disponibilidad;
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

    public int getMedicoId() {
        return medicoId;
    }

    public void setMedicoId(int medicoId) {
        this.medicoId = medicoId;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public String getDisponibilidad() {
        return disponibilidad;
    }

    public void setDisponibilidad(String disponibilidad) {
        this.disponibilidad = disponibilidad;
    }

    /** Indica si el slot está disponible para ser reservado */
    public boolean estaLibre() {
        return "LIBRE".equals(disponibilidad);
    }
}
