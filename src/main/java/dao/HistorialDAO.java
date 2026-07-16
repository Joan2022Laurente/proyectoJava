package dao;

import util.LoggerUtil;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * PRINCIPIO: MVC — DAO
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona el historial de cambios de estado de cita.
 * PRINCIPIO: DAO — SQL solo aquí, nunca en Servlets.
 *
 * Cada vez que cambia el estado de una cita se registra una fila en
 * historial_estado_cita (auditoría de estados).
 */
public class HistorialDAO {

    /**
     * Registra un cambio de estado de una cita.
     *
     * @param idCita        cita afectada
     * @param idUsuario     usuario que realizó el cambio
     * @param estadoAnterior estado previo (puede ser "" si es la creación)
     * @param estadoNuevo    estado resultante
     * @param observacion    nota opcional
     */
    public void registrar(int idCita, int idUsuario, String estadoAnterior,
                           String estadoNuevo, String observacion) {
        String sql = "INSERT INTO historial_estado_cita "
                   + "(id_cita, id_usuario, estado_anterior, estado_nuevo, fecha_cambio, observacion) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idCita);
                ps.setInt(2, idUsuario);
                ps.setString(3, estadoAnterior != null ? estadoAnterior : "");
                ps.setString(4, estadoNuevo);
                ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(6, observacion != null ? observacion : "");
                ps.executeUpdate();
            }
            LoggerUtil.debug("HistorialDAO.registrar() — cita: " + idCita
                    + ", " + estadoAnterior + " -> " + estadoNuevo);
        } catch (SQLException e) {
            LoggerUtil.errorBD("HistorialDAO.registrar()", e);
            throw new RuntimeException("Error al registrar historial: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
    }

    /**
     * Registra un cambio de estado usando una Connection externa (transacciones compartidas).
     * No abre ni cierra la conexión; el llamante gestiona el ciclo de vida.
     * Lanza SQLException para que el bloque catch del llamante haga rollback.
     */
    void registrarConConn(int idCita, int idUsuario, String estadoAnterior,
                           String estadoNuevo, String observacion, Connection conn) throws SQLException {
        String sql = "INSERT INTO historial_estado_cita "
                   + "(id_cita, id_usuario, estado_anterior, estado_nuevo, fecha_cambio, observacion) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.setInt(2, idUsuario);
            ps.setString(3, estadoAnterior != null ? estadoAnterior : "");
            ps.setString(4, estadoNuevo);
            ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(6, observacion != null ? observacion : "");
            ps.executeUpdate();
        }
        LoggerUtil.debug("HistorialDAO.registrarConConn() — cita: " + idCita
                + ", " + estadoAnterior + " -> " + estadoNuevo);
    }
}
