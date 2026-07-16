package dao;

import model.Colegiatura;
import util.LoggerUtil;

import java.sql.*;
import java.time.LocalDate;

/**
 * PRINCIPIO: MVC — DAO
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona colegiaturas (números de registro profesional).
 * PRINCIPIO: DAO — SQL solo aquí, nunca en Servlets.
 */
public class ColegiaturaDAO {

    /**
     * Inserta una nueva colegiatura y retorna su ID generado.
     */
    public int insertar(Colegiatura colegiatura) {
        String sql = "INSERT INTO colegiatura (codigo_colegiatura, fecha_emision, estado) "
                   + "VALUES (?, ?, ?) RETURNING id_colegiatura";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, colegiatura.getCodigoColegiatura().trim());
                if (colegiatura.getFechaEmision() != null) {
                    ps.setDate(2, Date.valueOf(colegiatura.getFechaEmision()));
                } else {
                    ps.setDate(2, Date.valueOf(LocalDate.now()));
                }
                ps.setString(3, colegiatura.getEstado());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int nuevoId = rs.getInt(1);
                    LoggerUtil.info("ColegiaturaDAO.insertar() — id: " + nuevoId
                            + ", código: " + colegiatura.getCodigoColegiatura());
                    return nuevoId;
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("ColegiaturaDAO.insertar()", e);
            throw new RuntimeException("Error al insertar colegiatura: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return -1;
    }

    /**
     * Verifica si ya existe una colegiatura con el código indicado.
     */
    public boolean existeCodigo(String codigo) {
        String sql = "SELECT COUNT(*) FROM colegiatura WHERE codigo_colegiatura = ?";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigo.trim());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("ColegiaturaDAO.existeCodigo()", e);
            throw new RuntimeException("Error al verificar colegiatura: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return false;
    }
}
