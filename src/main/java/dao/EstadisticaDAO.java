package dao;

import util.LoggerUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PRINCIPIO: MVC — DAO
 * PRINCIPIO: S (Single Responsibility) — Solo consulta datos estadísticos (GROUP BY).
 *
 * Todas las consultas son simples agrupaciones sobre la tabla cita y sus vistas.
 * El SQL vive únicamente aquí, nunca en los Servlets ni en las vistas.
 */
public class EstadisticaDAO {

    /** Citas agrupadas por estado (CONFIRMADA, CANCELADA, ATENDIDA, REPROGRAMADA). */
    public Map<String, Integer> citasPorEstado() {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        String sql = "SELECT estado, COUNT(*) AS total FROM cita GROUP BY estado ORDER BY total DESC";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.put(rs.getString("estado"), rs.getInt("total"));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("EstadisticaDAO.citasPorEstado()", e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return resultado;
    }

    /** Citas agrupadas por servicio/especialidad (para gráfico de barras). */
    public Map<String, Integer> citasPorServicio() {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        String sql = "SELECT s.nombre AS servicio, COUNT(c.id_cita) AS total "
                   + "FROM cita c "
                   + "JOIN medico m ON c.id_medico = m.id_medico "
                   + "JOIN servicio s ON m.id_servicio = s.id_servicio "
                   + "GROUP BY s.nombre ORDER BY total DESC";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.put(rs.getString("servicio"), rs.getInt("total"));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("EstadisticaDAO.citasPorServicio()", e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return resultado;
    }

    /** Citas agrupadas por día en los últimos 30 días (para gráfico de líneas). */
    public Map<String, Integer> citasPorDiaUltimos30() {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        String sql = "SELECT TO_CHAR(fecha_registro, 'YYYY-MM-DD') AS dia, COUNT(*) AS total "
                   + "FROM cita "
                   + "WHERE fecha_registro >= CURRENT_DATE - INTERVAL '30 days' "
                   + "GROUP BY dia ORDER BY dia";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.put(rs.getString("dia"), rs.getInt("total"));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("EstadisticaDAO.citasPorDiaUltimos30()", e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return resultado;
    }

    /** Top N médicos por cantidad de citas atendidas. */
    public List<String[]> topMedicosPorCitasAtendidas(int limite) {
        List<String[]> resultado = new ArrayList<>();
        String sql = "SELECT u.nombre, u.apellido, COUNT(c.id_cita) AS total "
                   + "FROM cita c "
                   + "JOIN medico m ON c.id_medico = m.id_medico "
                   + "JOIN usuario u ON u.id_usuario = m.id_usuario "
                   + "WHERE c.estado = 'ATENDIDA' "
                   + "GROUP BY u.nombre, u.apellido "
                   + "ORDER BY total DESC LIMIT ?";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, limite);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        resultado.add(new String[]{
                                rs.getString("nombre") + " " + rs.getString("apellido"),
                                String.valueOf(rs.getInt("total"))
                        });
                    }
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("EstadisticaDAO.topMedicosPorCitasAtendidas()", e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return resultado;
    }
}
