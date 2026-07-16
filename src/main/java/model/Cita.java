package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * PRINCIPIO: MVC — Model
 * Representa una cita médica agendada en el sistema.
 * No contiene lógica de negocio; solo datos y sus accesores.
 * PRINCIPIO: S (Single Responsibility) — Solo representa datos de una cita.
 */
public class Cita implements Serializable {

    private static final long serialVersionUID = 1L;

    private int           id;
    private int           pacienteId;
    private int           medicoId;
    private int           horarioId;
    private LocalDate     fecha;
    private LocalTime     hora;
    private String        tipo;           // "PRESENCIAL", "VIRTUAL", "DOMICILIO"
    private String        especialidad;
    private String        estado;         // "CONFIRMADA", "CANCELADA", "ATENDIDA", "REPROGRAMADA"
    private LocalDateTime fechaCreacion;
    private String        observaciones;
    private String        enlaceMeet;

    // Datos enriquecidos (JOIN con pacientes y medicos)
    private String nombrePaciente;
    private String apellidoPaciente;
    private String nombreMedico;
    private String apellidoMedico;

    // -------------------------------------------------------
    // Constructores
    // -------------------------------------------------------

    public Cita() {}

    public Cita(int id, int pacienteId, int medicoId, LocalDate fecha, LocalTime hora,
                String tipo, String especialidad, String estado,
                LocalDateTime fechaCreacion, String observaciones) {
        this.id            = id;
        this.pacienteId    = pacienteId;
        this.medicoId      = medicoId;
        this.fecha         = fecha;
        this.hora          = hora;
        this.tipo          = tipo;
        this.especialidad  = especialidad;
        this.estado        = estado;
        this.fechaCreacion = fechaCreacion;
        this.observaciones = observaciones;
    }

    // -------------------------------------------------------
    // Getters y Setters — campos propios
    // -------------------------------------------------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPacienteId() { return pacienteId; }
    public void setPacienteId(int pacienteId) { this.pacienteId = pacienteId; }

    public int getMedicoId() { return medicoId; }
    public void setMedicoId(int medicoId) { this.medicoId = medicoId; }

    public int getHorarioId() { return horarioId; }
    public void setHorarioId(int horarioId) { this.horarioId = horarioId; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    // -------------------------------------------------------
    // Getters y Setters — datos enriquecidos (JOIN)
    // -------------------------------------------------------

    public String getNombrePaciente() { return nombrePaciente; }
    public void setNombrePaciente(String nombrePaciente) { this.nombrePaciente = nombrePaciente; }

    public String getApellidoPaciente() { return apellidoPaciente; }
    public void setApellidoPaciente(String apellidoPaciente) { this.apellidoPaciente = apellidoPaciente; }

    public String getNombreMedico() { return nombreMedico; }
    public void setNombreMedico(String nombreMedico) { this.nombreMedico = nombreMedico; }

    public String getApellidoMedico() { return apellidoMedico; }
    public void setApellidoMedico(String apellidoMedico) { this.apellidoMedico = apellidoMedico; }

    public String getEnlaceMeet() { return enlaceMeet; }
    public void setEnlaceMeet(String enlaceMeet) { this.enlaceMeet = enlaceMeet; }

    // -------------------------------------------------------
    // Métodos de utilidad
    // -------------------------------------------------------

    /** Nombre completo del paciente */
    public String getNombreCompletoPaciente() {
        return (nombrePaciente != null ? nombrePaciente : "") + " "
             + (apellidoPaciente != null ? apellidoPaciente : "");
    }

    /** Nombre completo del médico con prefijo */
    public String getNombreCompletoMedico() {
        return "Dr. " + (nombreMedico != null ? nombreMedico : "") + " "
                      + (apellidoMedico != null ? apellidoMedico : "");
    }

    /** Verifica si la cita puede ser cancelada (solo CONFIRMADA o REPROGRAMADA) */
    public boolean esCancelable() {
        return "CONFIRMADA".equals(estado) || "REPROGRAMADA".equals(estado);
    }

    /** Verifica si la cita puede ser reprogramada */
    public boolean esReprogramable() {
        return "CONFIRMADA".equals(estado) || 
               ("CANCELADA".equals(estado) && observaciones != null && observaciones.contains("[Cancelada por deshabilitación del médico]"));
    }

    /** Retorna una etiqueta CSS según el estado */
    public String getClaseEstado() {
        return switch (estado) {
            case "CONFIRMADA"   -> "badge-confirmada";
            case "CANCELADA"    -> "badge-cancelada";
            case "ATENDIDA"     -> "badge-atendida";
            case "REPROGRAMADA" -> "badge-reprogramada";
            default             -> "badge-default";
        };
    }

    @Override
    public String toString() {
        return "Cita{id=" + id + ", pacienteId=" + pacienteId + ", medicoId=" + medicoId
                + ", fecha=" + fecha + ", hora=" + hora + ", estado='" + estado + "'}";
    }
}
