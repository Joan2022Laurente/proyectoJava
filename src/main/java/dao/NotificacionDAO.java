package dao;

import util.LoggerUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

/**
 * PRINCIPIO: MVC — DAO
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona el registro de notificaciones.
 *
 * Registra en la tabla `notificacion` cada intento de envío de correo, manteniendo
 * un historial (estado PENDIENTE -> ENVIADO / FALLIDO). Así, aunque falle el SMTP,
 * la cita/registro principal no se ve afectado: el correo es un efecto secundario.
 */
public class NotificacionDAO {

    /**
     * Inserta una notificación en estado PENDIENTE y devuelve su id.
     */
    public int registrarPendiente(int idCita, String tipo, String mensaje) {
        String sql = "INSERT INTO notificacion (id_cita, mensaje, fecha_envio, tipo, estado) "
                   + "VALUES (?, ?, CURRENT_TIMESTAMP, ?, 'PENDIENTE')";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                // idCita <= 0 → NULL (notificación sin cita asociada, ej. bienvenida)
                if (idCita > 0) {
                    ps.setInt(1, idCita);
                } else {
                    ps.setNull(1, java.sql.Types.INTEGER);
                }
                ps.setString(2, mensaje);
                ps.setString(3, tipo);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("NotificacionDAO.registrarPendiente()", e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return -1;
    }

    /**
     * Actualiza el estado de una notificación (ENVIADO o FALLIDO).
     */
    public void actualizarEstado(int idNotificacion, String estado) {
        String sql = "UPDATE notificacion SET estado = ? WHERE id_notificacion = ?";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, estado);
                ps.setInt(2, idNotificacion);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("NotificacionDAO.actualizarEstado()", e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
    }

    /**
     * Registra el intento de envío completo: inserta PENDIENTE, envía y marca ENVIADO/FALLIDO.
     * Devuelve true si el correo se envió correctamente.
     */
    public boolean registrarYEnviar(int idCita, String tipo, String mensaje,
                                    String destino, String asunto, String cuerpoHtml) {
        int idNotif = registrarPendiente(idCita, tipo, mensaje);
        boolean enviado = util.EmailUtil.enviarCorreo(destino, asunto, cuerpoHtml);
        if (idNotif > 0) {
            actualizarEstado(idNotif, enviado ? "ENVIADO" : "FALLIDO");
        }
        return enviado;
    }
}
