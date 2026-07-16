package dao;

import model.Horario;
import util.LoggerUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * PRINCIPIO: MVC — DAO
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona slots de disponibilidad (horario).
 * PRINCIPIO: DAO — SQL solo aquí, nunca en Servlets.
 */
public class HorarioDAO {

    /**
     * Genera slots de 30 minutos entre horaInicio y horaFin para un médico en una fecha.
     * Cada slot se inserta con disponibilidad='LIBRE'.
     * Se ejecuta en una transacción para insertar todos los slots de forma atómica.
     */
    public void generarSlots(int medicoId, LocalDate fecha, LocalTime horaInicio,
                             LocalTime horaFin) {
        String sql = "INSERT INTO horario (id_medico, fecha, hora_inicio, hora_fin, disponibilidad) "
                   + "VALUES (?, ?, ?, ?, 'LIBRE')";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            LocalTime actual = horaInicio;
            while (actual.isBefore(horaFin)) {
                LocalTime siguiente = actual.plusMinutes(30);
                if (siguiente.isAfter(horaFin)) break;

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, medicoId);
                    ps.setDate(2, Date.valueOf(fecha));
                    ps.setTime(3, Time.valueOf(actual));
                    ps.setTime(4, Time.valueOf(siguiente));
                    ps.executeUpdate();
                }
                actual = siguiente;
            }

            conn.commit();
            LoggerUtil.info("HorarioDAO.generarSlots() — médico: " + medicoId
                    + ", fecha: " + fecha + ", rango: " + horaInicio + "-" + horaFin);
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { LoggerUtil.errorBD("rollback generarSlots", ex); }
            }
            LoggerUtil.errorBD("HorarioDAO.generarSlots()", e);
            throw new RuntimeException("Error al generar slots: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { /* ignorar */ }
            }
            ConexionDB.cerrarConexion(conn);
        }
    }

    /**
     * Retorna los slots LIBRES de un médico en una fecha (para el paciente).
     */
    public List<Horario> listarLibres(int medicoId, LocalDate fecha) {
        String sql = "SELECT id_horario, id_medico, fecha, hora_inicio, hora_fin, disponibilidad "
                   + "FROM horario "
                   + "WHERE id_medico = ? AND fecha = ? AND disponibilidad = 'LIBRE' "
                   + "ORDER BY hora_inicio";

        List<Horario> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, medicoId);
                ps.setDate(2, Date.valueOf(fecha));
                ResultSet rs = ps.executeQuery();
                while (rs.next()) lista.add(mapearHorario(rs));
            }
            LoggerUtil.debug("HorarioDAO.listarLibres() — registros: " + lista.size());
        } catch (SQLException e) {
            LoggerUtil.errorBD("HorarioDAO.listarLibres()", e);
            throw new RuntimeException("Error al listar horarios: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return lista;
    }

    /**
     * Resuelve el id_horario LIBRE para un médico en una fecha y hora de inicio dadas.
     * Retorna -1 si no existe o no está libre.
     */
    public int resolverHorarioLibre(int medicoId, LocalDate fecha, LocalTime horaInicio) {
        String sql = "SELECT id_horario FROM horario "
                   + "WHERE id_medico = ? AND fecha = ? AND hora_inicio = ? AND disponibilidad = 'LIBRE'";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, medicoId);
                ps.setDate(2, Date.valueOf(fecha));
                ps.setTime(3, Time.valueOf(horaInicio));
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("HorarioDAO.resolverHorarioLibre()", e);
            throw new RuntimeException("Error al resolver horario: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return -1;
    }

    /**
     * Genera la agenda de una semana (lunes a sábado) para un médico,
     * con slots de 30 minutos entre horaInicio y horaFin cada día.
     * Omite domingos. Se ejecuta en una transacción.
     */
    public void generarSemana(int medicoId, LocalDate fechaInicio, LocalTime horaInicio,
                              LocalTime horaFin) {
        String sql = "INSERT INTO horario (id_medico, fecha, hora_inicio, hora_fin, disponibilidad) "
                   + "VALUES (?, ?, ?, ?, 'LIBRE')";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            LocalDate dia = fechaInicio;
            for (int i = 0; i < 7; i++) {
                // Omitir domingo (valor 7 en java.time.DayOfWeek)
                if (dia.getDayOfWeek().getValue() != 7) {
                    LocalTime actual = horaInicio;
                    while (actual.isBefore(horaFin)) {
                        LocalTime siguiente = actual.plusMinutes(30);
                        if (siguiente.isAfter(horaFin)) break;
                        try (PreparedStatement ps = conn.prepareStatement(sql)) {
                            ps.setInt(1, medicoId);
                            ps.setDate(2, Date.valueOf(dia));
                            ps.setTime(3, Time.valueOf(actual));
                            ps.setTime(4, Time.valueOf(siguiente));
                            ps.executeUpdate();
                        }
                        actual = siguiente;
                    }
                }
                dia = dia.plusDays(1);
            }

            conn.commit();
            LoggerUtil.info("HorarioDAO.generarSemana() — médico: " + medicoId
                    + ", inicio: " + fechaInicio + ", rango: " + horaInicio + "-" + horaFin);
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { LoggerUtil.errorBD("rollback generarSemana", ex); }
            }
            LoggerUtil.errorBD("HorarioDAO.generarSemana()", e);
            throw new RuntimeException("Error al generar agenda semanal: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { /* ignorar */ }
            }
            ConexionDB.cerrarConexion(conn);
        }
    }

    /**
     * Genera automáticamente los horarios (Mañana: 8-13, Tarde: 14-17) para todos los médicos
     * activos, para los próximos 30 días a partir de la fecha de inicio.
     * Omite domingos y evita crear duplicados si ya existen.
     */
    public void generarMesMasivo(LocalDate fechaInicio) {
        String sqlSelectMedicos = "SELECT id_medico FROM medico WHERE estado = 'ACTIVO'";
        String sqlInsert = "INSERT INTO horario (id_medico, fecha, hora_inicio, hora_fin, disponibilidad) "
                         + "SELECT ?, ?, ?, ?, 'LIBRE' WHERE NOT EXISTS ("
                         + "  SELECT 1 FROM horario WHERE id_medico = ? AND fecha = ? AND hora_inicio = ?"
                         + ")";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            List<Integer> medicos = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlSelectMedicos)) {
                ResultSet rs = ps.executeQuery();
                while (rs.next()) medicos.add(rs.getInt(1));
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                int batchSize = 0;
                for (Integer medicoId : medicos) {
                    LocalDate dia = fechaInicio;
                    for (int i = 0; i < 30; i++) {
                        if (dia.getDayOfWeek().getValue() != 7) { // No domingos
                            // Mañana: 08:00 a 13:00
                            batchSize += prepararBloqueHorario(ps, medicoId, dia, LocalTime.of(8, 0), LocalTime.of(13, 0));
                            // Tarde: 14:00 a 17:00
                            batchSize += prepararBloqueHorario(ps, medicoId, dia, LocalTime.of(14, 0), LocalTime.of(17, 0));
                        }
                        dia = dia.plusDays(1);
                        
                        // Ejecutar por lotes de 1000 para no saturar memoria
                        if (batchSize >= 1000) {
                            ps.executeBatch();
                            batchSize = 0;
                        }
                    }
                }
                // Ejecutar cualquier remanente
                if (batchSize > 0) {
                    ps.executeBatch();
                }
            }

            conn.commit();
            LoggerUtil.info("HorarioDAO.generarMesMasivo() — Horarios generados masivamente a partir de: " + fechaInicio);
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { }
            }
            LoggerUtil.errorBD("HorarioDAO.generarMesMasivo()", e);
            throw new RuntimeException("Error al generar horarios masivos: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { }
            }
            ConexionDB.cerrarConexion(conn);
        }
    }

    private int prepararBloqueHorario(PreparedStatement ps, int medicoId, LocalDate dia, LocalTime inicio, LocalTime fin) throws SQLException {
        int count = 0;
        LocalTime actual = inicio;
        while (actual.isBefore(fin)) {
            LocalTime siguiente = actual.plusMinutes(30);
            if (siguiente.isAfter(fin)) break;
            
            ps.setInt(1, medicoId);
            ps.setDate(2, Date.valueOf(dia));
            ps.setTime(3, Time.valueOf(actual));
            ps.setTime(4, Time.valueOf(siguiente));
            ps.setInt(5, medicoId);
            ps.setDate(6, Date.valueOf(dia));
            ps.setTime(7, Time.valueOf(actual));
            ps.addBatch();
            
            count++;
            actual = siguiente;
        }
        return count;
    }

    /**
     * Retorna las horas de inicio (HH:mm) de los slots LIBRES de un médico en una fecha.
     * Usado por el AJAX del formulario de agendamiento.
     */
    public List<String> listarHorasLibres(int medicoId, LocalDate fecha) {
        List<String> horas = new ArrayList<>();
        for (Horario h : listarLibres(medicoId, fecha)) {
            horas.add(h.getHoraInicio().toString()); // HH:mm:ss -> se recorta en el JSP
        }
        return horas;
    }

    /**
     * Retorna TODOS los slots (LIBRE y OCUPADO) de un médico en una fecha.
     * Usado por el dashboard del médico para mostrar el estado de su horario.
     */
    public List<Horario> listarTodosSlotsDia(int medicoId, LocalDate fecha) {
        String sql = "SELECT id_horario, id_medico, fecha, hora_inicio, hora_fin, disponibilidad "
                   + "FROM horario "
                   + "WHERE id_medico = ? AND fecha = ? "
                   + "ORDER BY hora_inicio";

        List<Horario> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, medicoId);
                ps.setDate(2, Date.valueOf(fecha));
                ResultSet rs = ps.executeQuery();
                while (rs.next()) lista.add(mapearHorario(rs));
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("HorarioDAO.listarTodosSlotsDia()", e);
            throw new RuntimeException("Error al listar todos los slots: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return lista;
    }

    /**
     * Marca un slot como OCUPADO (al reservar una cita).
     */
    public void marcarOcupado(int idHorario) {
        String sql = "UPDATE horario SET disponibilidad = 'OCUPADO' WHERE id_horario = ?";
        ejecutarUpdate(sql, idHorario, "marcarOcupado");
    }

    /**
     * Marca un slot como LIBRE (al cancelar una cita).
     */
    public void marcarLibre(int idHorario) {
        String sql = "UPDATE horario SET disponibilidad = 'LIBRE' WHERE id_horario = ?";
        ejecutarUpdate(sql, idHorario, "marcarLibre");
    }

    private void ejecutarUpdate(String sql, int idHorario, String metodo) {
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idHorario);
                ps.executeUpdate();
            }
            LoggerUtil.debug("HorarioDAO." + metodo + "() — idHorario: " + idHorario);
        } catch (SQLException e) {
            LoggerUtil.errorBD("HorarioDAO." + metodo + "()", e);
            throw new RuntimeException("Error al actualizar horario: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
    }

    // -------------------------------------------------------
    // Versiones que usan una conexión compartida (transacciones en CitaDAO)
    // No abren ni cierran la conexión; el llamante es responsable del commit/rollback.
    // -------------------------------------------------------

    /**
     * Marca OCUPADO usando una Connection externa (para transacciones compartidas).
     * No cierra la conexión; el llamante gestiona el ciclo de vida.
     */
    void marcarOcupadoConConn(int idHorario, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE horario SET disponibilidad = 'OCUPADO' WHERE id_horario = ?")) {
            ps.setInt(1, idHorario);
            ps.executeUpdate();
        }
        LoggerUtil.debug("HorarioDAO.marcarOcupadoConConn() — idHorario: " + idHorario);
    }

    /**
     * Marca LIBRE usando una Connection externa (para transacciones compartidas).
     * No cierra la conexión; el llamante gestiona el ciclo de vida.
     */
    void marcarLibreConConn(int idHorario, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE horario SET disponibilidad = 'LIBRE' WHERE id_horario = ?")) {
            ps.setInt(1, idHorario);
            ps.executeUpdate();
        }
        LoggerUtil.debug("HorarioDAO.marcarLibreConConn() — idHorario: " + idHorario);
    }

    private Horario mapearHorario(ResultSet rs) throws SQLException {
        Horario h = new Horario();
        h.setId(rs.getInt("id_horario"));
        h.setMedicoId(rs.getInt("id_medico"));
        Date f = rs.getDate("fecha");
        if (f != null) h.setFecha(f.toLocalDate());
        Time hi = rs.getTime("hora_inicio");
        if (hi != null) h.setHoraInicio(hi.toLocalTime());
        Time hf = rs.getTime("hora_fin");
        if (hf != null) h.setHoraFin(hf.toLocalTime());
        h.setDisponibilidad(rs.getString("disponibilidad"));
        return h;
    }
}
