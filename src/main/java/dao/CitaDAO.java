package dao;

import model.Cita;
import util.LoggerUtil;
import dao.HorarioDAO;
import dao.HistorialDAO;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * PRINCIPIO: MVC — DAO
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona operaciones CRUD de citas.
 * PRINCIPIO: DAO — SQL solo aquí, nunca en Servlets.
 *
 * Todos los métodos manejan SQLException, la loguean y la relanzar como RuntimeException.
 */
public class CitaDAO {

    // -------------------------------------------------------
    // AGENDAR cita
    // -------------------------------------------------------

    /**
     * Agrega una nueva cita al sistema.
     * Valida que no exista conflicto de horario (misma fecha+hora+médico CONFIRMADA o REPROGRAMADA).
     * Lanza IllegalStateException si hay conflicto.
     *
     * PRINCIPIO: DAO — validación de regla de negocio (conflicto de horario) en el DAO,
     *            no en el Servlet.
     */
    public int agendar(Cita cita) {
        // Verificar si el paciente ya tiene una cita de la misma especialidad el mismo día
        if (existeCitaMismaEspecialidadMismoDia(cita.getPacienteId(), cita.getFecha().toString(), cita.getEspecialidad())) {
            LoggerUtil.horarioOcupado(cita.getMedicoId(), cita.getFecha().toString(), cita.getHora().toString());
            throw new IllegalStateException("ESPECIALIDAD_DUPLICADA");
        }

        // Verificar si el paciente ya tiene otra cita (cualquier especialidad) a la misma hora exacta
        if (existeCitaMismoPacienteMismaHora(cita.getPacienteId(), cita.getFecha().toString(), cita.getHora().toString())) {
            LoggerUtil.horarioOcupado(cita.getMedicoId(), cita.getFecha().toString(), cita.getHora().toString());
            throw new IllegalStateException("HORA_DUPLICADA");
        }


        // Verificar conflicto primero (el mismo slot de horario ya ocupado)
        if (existeConflicto(cita.getHorarioId())) {
            LoggerUtil.horarioOcupado(cita.getMedicoId(),
                    cita.getFecha().toString(), cita.getHora().toString());
            throw new IllegalStateException("El médico ya tiene una cita confirmada en ese horario.");
        }

        String sql = "INSERT INTO cita (id_paciente, id_medico, id_horario, modalidad, estado, motivo, fecha_registro) "
                   + "VALUES (?, ?, ?, ?, 'CONFIRMADA', ?, CURRENT_TIMESTAMP) RETURNING id_cita";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false); // transacción atómica

            int nuevoId;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, cita.getPacienteId());
                ps.setInt(2, cita.getMedicoId());
                ps.setInt(3, cita.getHorarioId());
                ps.setString(4, cita.getTipo());
                ps.setString(5, cita.getObservaciones());

                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    nuevoId = rs.getInt(1);
                } else {
                    conn.rollback();
                    return -1;
                }
            }

            // Marcar el slot de horario como OCUPADO (dentro de la misma transacción)
            new HorarioDAO().marcarOcupadoConConn(cita.getHorarioId(), conn);

            // Registrar historial de creación (dentro de la misma transacción)
            new HistorialDAO().registrarConConn(nuevoId, cita.getPacienteId(), "", "CONFIRMADA",
                    "Cita agendada por el paciente.", conn);

            conn.commit();
            LoggerUtil.citaAgendada(nuevoId, cita.getPacienteId(),
                    cita.getMedicoId(), cita.getFecha().toString());
            return nuevoId;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { LoggerUtil.errorBD("rollback agendar", ex); }
            }
            LoggerUtil.errorBD("CitaDAO.agendar()", e);
            throw new RuntimeException("Error al agendar cita: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { /* ignorar */ }
            }
            ConexionDB.cerrarConexion(conn);
        }
    }

    // -------------------------------------------------------
    // CANCELAR cita
    // -------------------------------------------------------

    /**
     * Cancela una cita desde el panel ADMIN (sin verificar id_paciente).
     * Libera el slot de horario y registra el historial con la justificación.
     *
     * @param idCita       ID de la cita a cancelar
     * @param idUsuarioAdmin ID del usuario admin (para historial)
     * @param justificacion Motivo enviado por el admin
     * @return true si se canceló, false si la cita no existe o ya está terminada
     */
    public boolean cancelarPorAdmin(int idCita, int idUsuarioAdmin, String justificacion) {
        String sqlSelect = "SELECT id_horario, estado FROM cita WHERE id_cita = ? "
                         + "AND estado IN ('CONFIRMADA', 'REPROGRAMADA')";
        String sqlUpdate = "UPDATE cita SET estado = 'CANCELADA' WHERE id_cita = ? "
                         + "AND estado IN ('CONFIRMADA', 'REPROGRAMADA')";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            int idHorario = -1;
            String estadoAnterior = "";
            try (PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
                ps.setInt(1, idCita);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    idHorario     = rs.getInt("id_horario");
                    estadoAnterior = rs.getString("estado");
                } else {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, idCita);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            if (idHorario > 0) new HorarioDAO().marcarLibreConConn(idHorario, conn);

            String obs = "Cita cancelada por administrador. Justificación: "
                        + (justificacion != null && !justificacion.isBlank() ? justificacion : "Sin justificación.");
            new HistorialDAO().registrarConConn(idCita, idUsuarioAdmin, estadoAnterior, "CANCELADA", obs, conn);

            conn.commit();
            LoggerUtil.info("Admin canceló cita #" + idCita + " — " + obs);
            return true;
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { /* ignorar */ }
            LoggerUtil.errorBD("CitaDAO.cancelarPorAdmin()", e);
            throw new RuntimeException("Error al cancelar cita por admin: " + e.getMessage(), e);
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); } catch (SQLException ex) { /* ignorar */ }
            ConexionDB.cerrarConexion(conn);
        }
    }

    /**
     * Cancela una cita solo si pertenece al paciente indicado.
     * Retorna true si se canceló correctamente, false si no le pertenece.
     *
     * PRINCIPIO: S — la validación de pertenencia es responsabilidad del DAO.
     */
    public boolean cancelar(int idCita, int idPaciente, int idUsuario) {
        // Obtener el slot asociado y el estado actual antes de cancelar
        String sqlSelect = "SELECT id_horario, estado FROM cita WHERE id_cita = ? "
                         + "AND id_paciente = ? AND estado IN ('CONFIRMADA', 'REPROGRAMADA')";
        String sqlUpdate = "UPDATE cita SET estado = 'CANCELADA' "
                         + "WHERE id_cita = ? AND id_paciente = ? AND estado IN ('CONFIRMADA', 'REPROGRAMADA')";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false); // transacción atómica

            int idHorario = -1;
            String estadoAnterior = "";
            try (PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
                ps.setInt(1, idCita);
                ps.setInt(2, idPaciente);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    idHorario = rs.getInt("id_horario");
                    estadoAnterior = rs.getString("estado");
                } else {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, idCita);
                ps.setInt(2, idPaciente);
                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // Liberar el slot de horario (dentro de la misma transacción)
            if (idHorario > 0) new HorarioDAO().marcarLibreConConn(idHorario, conn);

            // Registrar historial de cambio de estado (dentro de la misma transacción)
            new HistorialDAO().registrarConConn(idCita, idUsuario, estadoAnterior, "CANCELADA",
                    "Cita cancelada por el paciente.", conn);

            conn.commit();
            LoggerUtil.citaCancelada(idCita, idPaciente);
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { LoggerUtil.errorBD("rollback cancelar", ex); }
            }
            LoggerUtil.errorBD("CitaDAO.cancelar()", e);
            throw new RuntimeException("Error al cancelar cita: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { /* ignorar */ }
            }
            ConexionDB.cerrarConexion(conn);
        }
    }

    // -------------------------------------------------------
    // REPROGRAMAR cita
    // -------------------------------------------------------

    /**
     * Reprograma una cita: actualiza fecha, hora y estado a REPROGRAMADA.
     * Solo funciona si la cita está CONFIRMADA.
     * Valida conflicto de horario en el nuevo slot.
     */
    public boolean reprogramar(int idCita, int idPaciente, int idUsuario,
                                String nuevaFecha, String nuevaHora) {
        // Obtener cita para saber el médico y el slot actual
        Cita cita = getCitaPorId(idCita);
        if (cita == null || cita.getPacienteId() != idPaciente) {
            return false;
        }
        boolean esCanceladaPorMedico = "CANCELADA".equals(cita.getEstado())
                                    && cita.getObservaciones() != null
                                    && cita.getObservaciones().contains("[Cancelada por deshabilitación del médico]");
        if (!"CONFIRMADA".equals(cita.getEstado()) && !esCanceladaPorMedico) {
            return false;
        }

        // Resolver el nuevo slot LIBRE a partir de médico + nueva fecha + nueva hora
        int nuevoHorarioId = new HorarioDAO().resolverHorarioLibre(
                cita.getMedicoId(), LocalDate.parse(nuevaFecha), LocalTime.parse(nuevaHora));
        if (nuevoHorarioId <= 0) {
            throw new IllegalStateException("El nuevo horario ya está ocupado para ese médico.");
        }

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false); // transacción atómica

            // Liberar el slot anterior (dentro de la misma transacción)
            if (cita.getHorarioId() > 0) new HorarioDAO().marcarLibreConConn(cita.getHorarioId(), conn);

            // Ocupar el nuevo slot (dentro de la misma transacción)
            new HorarioDAO().marcarOcupadoConConn(nuevoHorarioId, conn);

            // Actualizar la cita al nuevo slot y estado REPROGRAMADA
            String sqlUpdate = "UPDATE cita SET id_horario = ?, estado = 'REPROGRAMADA' "
                             + "WHERE id_cita = ? AND id_paciente = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, nuevoHorarioId);
                ps.setInt(2, idCita);
                ps.setInt(3, idPaciente);
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // Registrar historial de cambio de estado (dentro de la misma transacción)
            new HistorialDAO().registrarConConn(idCita, idUsuario, cita.getEstado(), "REPROGRAMADA",
                    "Cita reprogramada a " + nuevaFecha + " " + nuevaHora, conn);

            conn.commit();
            LoggerUtil.citaReprogramada(idCita, nuevaFecha, nuevaHora);
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { LoggerUtil.errorBD("rollback reprogramar", ex); }
            }
            LoggerUtil.errorBD("CitaDAO.reprogramar()", e);
            throw new RuntimeException("Error al reprogramar cita: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { /* ignorar */ }
            }
            ConexionDB.cerrarConexion(conn);
        }
    }

    // -------------------------------------------------------
    // MARCAR COMO ATENDIDA (para médicos)
    // -------------------------------------------------------

    /**
     * Marca una cita como ATENDIDA. Solo el médico asignado puede hacerlo.
     */
    public boolean marcarAtendida(int idCita, int idMedico) {
        String sqlSelect = "SELECT estado FROM cita WHERE id_cita = ? "
                         + "AND id_medico = ? AND estado IN ('CONFIRMADA', 'REPROGRAMADA')";
        String sqlUpdate = "UPDATE cita SET estado = 'ATENDIDA' "
                         + "WHERE id_cita = ? AND id_medico = ? AND estado IN ('CONFIRMADA', 'REPROGRAMADA')";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            String estadoAnterior = "";
            try (PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
                ps.setInt(1, idCita);
                ps.setInt(2, idMedico);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) estadoAnterior = rs.getString("estado");
                else { conn.rollback(); return false; }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, idCita);
                ps.setInt(2, idMedico);
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    return false;
                }
            }

            new HistorialDAO().registrarConConn(idCita, idMedico, estadoAnterior, "ATENDIDA",
                    "Cita marcada como atendida por el médico.", conn);

            conn.commit();
            LoggerUtil.citaAtendida(idCita, idMedico);
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { LoggerUtil.errorBD("rollback marcarAtendida", ex); }
            }
            LoggerUtil.errorBD("CitaDAO.marcarAtendida()", e);
            throw new RuntimeException("Error al marcar cita como atendida: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { /* ignorar */ }
            }
            ConexionDB.cerrarConexion(conn);
        }
    }

    // -------------------------------------------------------
    // CONSULTAS
    // -------------------------------------------------------

    /**
     * Columnas base del SELECT (con JOIN a horario, servicio, paciente y medico).
     * fecha/hora/tipo/especialidad se obtienen de horario y servicio.
     */
    private static final String SELECT_CITAS_BASE =
            "SELECT c.id_cita, c.id_paciente, c.id_medico, c.id_horario, c.modalidad, c.estado, "
          + "       c.motivo, c.fecha_registro, "
          + "       h.fecha AS fecha_cita, h.hora_inicio, h.hora_fin, "
          + "       s.nombre AS nombre_servicio, "
          + "       up.nombre AS nombre_paciente, up.apellido AS apellido_paciente, "
          + "       um.nombre AS nombre_medico, um.apellido AS apellido_medico, "
          + "       cv.enlace_meet "
          + "FROM cita c "
          + "JOIN horario h ON h.id_horario = c.id_horario "
          + "JOIN medico md ON md.id_medico = c.id_medico "
          + "JOIN servicio s ON s.id_servicio = md.id_servicio "
          + "JOIN paciente p ON p.id_paciente = c.id_paciente "
          + "JOIN usuario up ON up.id_usuario = p.id_usuario "
          + "JOIN usuario um ON um.id_usuario = md.id_usuario "
          + "LEFT JOIN consulta_virtual cv ON c.id_cita = cv.id_cita ";

    /**
     * Retorna el historial completo de citas de un paciente, ordenadas por fecha desc.
     */
    public List<Cita> getCitasPorPaciente(int idPaciente) {
        String sql = SELECT_CITAS_BASE
                   + "WHERE c.id_paciente = ? "
                   + "ORDER BY h.fecha DESC, h.hora_inicio DESC";

        List<Cita> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPaciente);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) lista.add(mapearCita(rs));
            }
            LoggerUtil.debug("CitaDAO.getCitasPorPaciente(" + idPaciente + ") — registros: " + lista.size());
        } catch (SQLException e) {
            LoggerUtil.errorBD("CitaDAO.getCitasPorPaciente()", e);
            throw new RuntimeException("Error al obtener citas del paciente: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return lista;
    }

    /**
     * Retorna la agenda del día de un médico, ordenada por hora.
     */
    public List<Cita> getCitasPorMedico(int idMedico, String fecha) {
        String sql = SELECT_CITAS_BASE
                   + "WHERE c.id_medico = ? AND h.fecha = ? "
                   + "ORDER BY h.hora_inicio ASC";

        List<Cita> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idMedico);
                ps.setDate(2, Date.valueOf(fecha));
                ResultSet rs = ps.executeQuery();
                while (rs.next()) lista.add(mapearCita(rs));
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("CitaDAO.getCitasPorMedico()", e);
            throw new RuntimeException("Error al obtener citas del médico: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return lista;
    }

    /**
     * Retorna TODAS las citas del sistema (solo para admin).
     * Permite filtros opcionales por fecha y estado.
     */
    public List<Cita> todasLasCitas(String filtroFecha, String filtroEstado) {
        StringBuilder sql = new StringBuilder(SELECT_CITAS_BASE).append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (filtroFecha != null && !filtroFecha.isBlank()) {
            sql.append("AND h.fecha = ? ");
            params.add(filtroFecha);
        }
        if (filtroEstado != null && !filtroEstado.isBlank()) {
            sql.append("AND c.estado = ? ");
            params.add(filtroEstado);
        }
        sql.append("ORDER BY h.fecha DESC, h.hora_inicio ASC");

        List<Cita> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    Object p = params.get(i);
                    if (p instanceof String s) {
                        // Determinar si es fecha o estado por contenido
                        if (s.matches("\\d{4}-\\d{2}-\\d{2}")) {
                            ps.setDate(i + 1, Date.valueOf(s));
                        } else {
                            ps.setString(i + 1, s);
                        }
                    }
                }
                ResultSet rs = ps.executeQuery();
                while (rs.next()) lista.add(mapearCita(rs));
            }
            LoggerUtil.debug("CitaDAO.todasLasCitas() — registros: " + lista.size());
        } catch (SQLException e) {
            LoggerUtil.errorBD("CitaDAO.todasLasCitas()", e);
            throw new RuntimeException("Error al obtener todas las citas: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return lista;
    }

    /**
     * Retorna todas las citas sin filtro (para reporte Excel).
     */
    public List<Cita> todasLasCitas() {
        return todasLasCitas(null, null);
    }

    /**
     * Retorna la lista de horas ya ocupadas para un médico en una fecha dada.
     * Solo considera citas CONFIRMADAS o REPROGRAMADAS.
     */
    public List<String> getHorariosOcupados(int idMedico, String fecha) {
        // Los horarios ocupados son aquellos con disponibilidad='OCUPADO' para ese médico/fecha.
        String sql = "SELECT hora_inicio FROM horario "
                   + "WHERE id_medico = ? AND fecha = ? AND disponibilidad = 'OCUPADO' "
                   + "ORDER BY hora_inicio";

        List<String> horas = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idMedico);
                ps.setDate(2, Date.valueOf(fecha));
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    // Formato HH:mm para el selector de hora
                    horas.add(rs.getTime("hora_inicio").toString().substring(0, 5));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("CitaDAO.getHorariosOcupados()", e);
            throw new RuntimeException("Error al obtener horarios ocupados: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return horas;
    }

    /**
     * Busca una cita por su ID.
     */
    public Cita getCitaPorId(int id) {
        String sql = SELECT_CITAS_BASE + "WHERE c.id_cita = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return mapearCita(rs);
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("CitaDAO.getCitaPorId()", e);
            throw new RuntimeException("Error al buscar cita por id: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return null;
    }

    // -------------------------------------------------------
    // MÉTODOS PRIVADOS DE APOYO
    // -------------------------------------------------------

    /**
     * Verifica si existe conflicto de horario para un médico en una fecha+hora dada.
     */
    private boolean existeConflicto(int horarioId) {
        // Verifica si ya existe una cita confirmada o reprogramada en el mismo slot.
        // Se excluyen las citas CANCELADAS, de modo que el slot pueda reutilizarse.
        String sql = "SELECT COUNT(*) FROM cita WHERE id_horario = ? AND estado IN ('CONFIRMADA', 'REPROGRAMADA')";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, horarioId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("CitaDAO.existeConflicto()", e);
            throw new RuntimeException("Error al verificar conflicto: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return false;
    }

    /**
     * Verifica si el paciente ya tiene una cita de la misma especialidad en el mismo día.
     */
    public boolean existeCitaMismaEspecialidadMismoDia(int pacienteId, String fecha, String especialidad) {
        String sql = "SELECT COUNT(*) FROM cita c "
                   + "JOIN horario h ON h.id_horario = c.id_horario "
                   + "JOIN medico m ON m.id_medico = c.id_medico "
                   + "JOIN servicio s ON s.id_servicio = m.id_servicio "
                   + "WHERE c.id_paciente = ? AND h.fecha = ? AND s.nombre = ? "
                   + "AND c.estado IN ('CONFIRMADA', 'REPROGRAMADA')";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, pacienteId);
                ps.setDate(2, Date.valueOf(fecha));
                ps.setString(3, especialidad);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("CitaDAO.existeCitaMismaEspecialidadMismoDia()", e);
            throw new RuntimeException("Error al verificar cita misma especialidad: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return false;
    }

    /**
     * Verifica si el paciente ya tiene una cita reservada en la misma fecha y hora exacta (cruce de citas).
     */
    public boolean existeCitaMismoPacienteMismaHora(int pacienteId, String fecha, String horaStr) {
        String sql = "SELECT COUNT(*) FROM cita c "
                   + "JOIN horario h ON h.id_horario = c.id_horario "
                   + "WHERE c.id_paciente = ? AND h.fecha = ? AND h.hora_inicio = ? "
                   + "AND c.estado IN ('CONFIRMADA', 'REPROGRAMADA')";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, pacienteId);
                ps.setDate(2, Date.valueOf(fecha));
                ps.setTime(3, Time.valueOf(LocalTime.parse(horaStr)));
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("CitaDAO.existeCitaMismoPacienteMismaHora()", e);
            throw new RuntimeException("Error al verificar cruce de citas del paciente: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return false;
    }

    /**
     * Devuelve el correo electrónico del paciente (JOIN paciente -> usuario).
     */
    public String getCorreoPaciente(int pacienteId) {
        String sql = "SELECT u.correo FROM paciente p "
                   + "JOIN usuario u ON u.id_usuario = p.id_usuario "
                   + "WHERE p.id_paciente = ?";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, pacienteId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getString("correo");
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("CitaDAO.getCorreoPaciente()", e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return null;
    }

    /**
     * Cancela todas las citas pendientes de un médico y devuelve información para notificar.
     * Retorna lista de arreglos: [correoPaciente, nombrePaciente, fechaCita, horaCita]
     */
    public List<String[]> cancelarYObtenerDatosNotificacion(int medicoId) {
        List<String[]> notificaciones = new ArrayList<>();
        String sqlSelect = "SELECT c.id_cita, h.fecha, h.hora_inicio, up.nombre, up.apellido, uu.correo "
                         + "FROM cita c "
                         + "JOIN horario h ON h.id_horario = c.id_horario "
                         + "JOIN paciente p ON c.id_paciente = p.id_paciente "
                         + "JOIN usuario up ON up.id_usuario = p.id_usuario "
                         + "JOIN usuario uu ON uu.id_usuario = p.id_usuario "
                         + "WHERE c.id_medico = ? AND c.estado IN ('CONFIRMADA', 'REPROGRAMADA')";
        String sqlUpdate = "UPDATE cita SET estado = 'CANCELADA', motivo = CONCAT(COALESCE(motivo,''), ' [Cancelada por deshabilitación del médico]') "
                         + "WHERE id_medico = ? AND estado IN ('CONFIRMADA', 'REPROGRAMADA')";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
                ps.setInt(1, medicoId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    String fecha = rs.getDate("fecha").toString();
                    String hora = rs.getTime("hora_inicio").toString().substring(0, 5);
                    String nombreCompleto = rs.getString("nombre") + " " + rs.getString("apellido");
                    String correo = rs.getString("correo");
                    notificaciones.add(new String[]{correo, nombreCompleto, fecha, hora});
                }
            }
            
            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                psUpdate.setInt(1, medicoId);
                psUpdate.executeUpdate();
            }

            // Liberar los slots de horario de las citas recién canceladas
            String sqlFreeHorarios = "UPDATE horario SET disponibilidad = 'LIBRE' "
                                   + "WHERE id_horario IN ("
                                   + "    SELECT id_horario FROM cita "
                                   + "    WHERE id_medico = ? AND estado = 'CANCELADA' "
                                   + "    AND motivo LIKE '%[Cancelada por deshabilitaci%')";
            try (PreparedStatement psFree = conn.prepareStatement(sqlFreeHorarios)) {
                psFree.setInt(1, medicoId);
                psFree.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { LoggerUtil.errorBD("rollback", ex); }
            }
            LoggerUtil.errorBD("CitaDAO.cancelarYObtenerDatosNotificacion()", e);
            throw new RuntimeException("Error al cancelar citas por deshabilitación: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) {}
            }
            ConexionDB.cerrarConexion(conn);
        }
        return notificaciones;
    }

    /** Mapea una fila de ResultSet (con JOIN) a un objeto Cita */
    private Cita mapearCita(ResultSet rs) throws SQLException {
        Cita c = new Cita();
        c.setId(rs.getInt("id_cita"));
        c.setPacienteId(rs.getInt("id_paciente"));
        c.setMedicoId(rs.getInt("id_medico"));
        c.setHorarioId(rs.getInt("id_horario"));

        Date fecha = rs.getDate("fecha_cita");
        if (fecha != null) c.setFecha(fecha.toLocalDate());

        Time hora = rs.getTime("hora_inicio");
        if (hora != null) c.setHora(hora.toLocalTime());

        c.setTipo(rs.getString("modalidad"));
        c.setEspecialidad(rs.getString("nombre_servicio"));
        c.setEstado(rs.getString("estado"));

        Timestamp ts = rs.getTimestamp("fecha_registro");
        if (ts != null) c.setFechaCreacion(ts.toLocalDateTime());

        c.setObservaciones(rs.getString("motivo"));

        // Datos enriquecidos del JOIN
        c.setNombrePaciente(rs.getString("nombre_paciente"));
        c.setApellidoPaciente(rs.getString("apellido_paciente"));
        c.setNombreMedico(rs.getString("nombre_medico"));
        c.setApellidoMedico(rs.getString("apellido_medico"));
        c.setEnlaceMeet(rs.getString("enlace_meet"));

        return c;
    }
}
