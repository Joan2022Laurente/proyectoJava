package dao;

import model.Servicio;
import util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PRINCIPIO: MVC — DAO
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona operaciones CRUD de servicios (especialidades).
 * PRINCIPIO: DAO — SQL solo aquí, nunca en Servlets.
 */
public class ServicioDAO {

    /**
     * Retorna todos los servicios activos (especialidades) ordenados por nombre.
     */
    public List<Servicio> listarActivos() {
        String sql = "SELECT id_servicio, nombre, descripcion FROM servicio ORDER BY nombre";

        List<Servicio> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Servicio s = new Servicio();
                    s.setId(rs.getInt("id_servicio"));
                    s.setNombre(rs.getString("nombre"));
                    s.setDescripcion(rs.getString("descripcion"));
                    lista.add(s);
                }
            }
            LoggerUtil.debug("ServicioDAO.listarActivos() — registros: " + lista.size());
        } catch (SQLException e) {
            LoggerUtil.errorBD("ServicioDAO.listarActivos()", e);
            throw new RuntimeException("Error al listar servicios: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return lista;
    }

    /**
     * Retorna los nombres de los servicios activos (para llenar selects).
     */
    public List<String> listarNombres() {
        List<String> nombres = new ArrayList<>();
        for (Servicio s : listarActivos()) {
            nombres.add(s.getNombre());
        }
        return nombres;
    }

    /**
     * Busca un servicio por su ID.
     */
    public Servicio buscarPorId(int id) {
        String sql = "SELECT id_servicio, nombre, descripcion FROM servicio WHERE id_servicio = ?";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    Servicio s = new Servicio();
                    s.setId(rs.getInt("id_servicio"));
                    s.setNombre(rs.getString("nombre"));
                    s.setDescripcion(rs.getString("descripcion"));
                    return s;
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("ServicioDAO.buscarPorId()", e);
            throw new RuntimeException("Error al buscar servicio: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return null;
    }
}
