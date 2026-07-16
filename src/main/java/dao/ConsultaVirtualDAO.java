package dao;

import util.LoggerUtil;

import java.sql.*;
import java.util.UUID;

/**
 * DAO para gestionar la tabla consulta_virtual.
 * Genera enlaces Jitsi Meet simulados (sin API externa).
 *
 * PRINCIPIO: S — responsabilidad única: manejo de consultas virtuales.
 */
public class ConsultaVirtualDAO {

    /**
     * Genera un código al estilo Google Meet (xxx-xxxx-xxx) y lo guarda
     * en la tabla consulta_virtual vinculada a la cita.
     *
     * @param idCita ID de la cita VIRTUAL ya registrada
     * @return URL completa de Jitsi Meet, ej: https://meet.jit.si/PostaMedica-AbCd1234
     */
    public String generarYGuardar(int idCita) {
        // Generar código único estilo Meet: posta-xxxx-xxxx-xxxx
        String uid   = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        String codigo = uid.substring(0, 4) + "-" + uid.substring(4, 8) + "-" + uid.substring(8, 12);
        String enlace = "https://meet.jit.si/PostaMedica-" + codigo;

        String sql = "INSERT INTO consulta_virtual (id_cita, enlace_meet, plataforma, estado) "
                   + "VALUES (?, ?, 'Jitsi Meet', 'ACTIVA') "
                   + "ON CONFLICT (id_cita) DO UPDATE SET enlace_meet = EXCLUDED.enlace_meet";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idCita);
                ps.setString(2, enlace);
                ps.executeUpdate();
            }
            LoggerUtil.info("ConsultaVirtualDAO: enlace generado para cita #" + idCita + " → " + enlace);
            return enlace;
        } catch (SQLException e) {
            LoggerUtil.errorBD("ConsultaVirtualDAO.generarYGuardar()", e);
            throw new RuntimeException("Error al guardar enlace virtual: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
    }

    /**
     * Obtiene el enlace Meet de una cita virtual.
     * @return URL o null si no existe
     */
    public String getEnlace(int idCita) {
        String sql = "SELECT enlace_meet FROM consulta_virtual WHERE id_cita = ?";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idCita);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getString(1);
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("ConsultaVirtualDAO.getEnlace()", e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return null;
    }
}
