package dao;

import model.Usuario;
import util.LoggerUtil;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.time.LocalDate;

/**
 * PRINCIPIO: MVC — DAO (Data Access Object)
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona operaciones CRUD de usuarios.
 * PRINCIPIO: D (Dependency Inversion) — Recibe ConexionDB como dependencia externa.
 *
 * Toda la lógica SQL de usuarios está centralizada aquí.
 * Los Servlets nunca ejecutan SQL directamente.
 */
public class UsuarioDAO {

    // PRINCIPIO: D — instancia de ConexionDB inyectada, no creada con new aquí
    // (los Servlets inicializan este DAO en su método init())

    // -------------------------------------------------------
    // Hashing SHA-256
    // -------------------------------------------------------

    /**
     * Convierte una contraseña en texto plano a su hash SHA-256 hexadecimal.
     * PRINCIPIO: S — el hashing es responsabilidad del DAO de usuarios,
     *            no del Servlet ni del JSP.
     */
    public static String hashSHA256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(texto.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            LoggerUtil.error("SHA-256 no disponible en este JRE", e);
            throw new RuntimeException("Algoritmo SHA-256 no disponible", e);
        }
    }

    // -------------------------------------------------------
    // REGISTRAR nuevo usuario + paciente
    // -------------------------------------------------------

    /**
     * Registra un nuevo usuario con rol PACIENTE.
     * Hashea la contraseña antes de guardarla.
     * Retorna el id generado del nuevo usuario, o -1 si falla.
     *
     * PRINCIPIO: DAO — SQL solo aquí, nunca en Servlets.
     */
    public int registrar(Usuario usuario) {
        // SQL: nunca hardcodeado en Servlets
        String sql = "INSERT INTO usuario (nombre, apellido, correo, contraseña, rol, estado, fecha_registro) "
                   + "VALUES (?, ?, ?, ?, ?, 'ACTIVO', CURRENT_DATE) RETURNING id_usuario";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, usuario.getNombre());
                ps.setString(2, usuario.getApellido());
                ps.setString(3, usuario.getCorreo().trim().toLowerCase());
                ps.setString(4, hashSHA256(usuario.getContrasena()));
                ps.setString(5, usuario.getRol());

                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int nuevoId = rs.getInt(1);
                    LoggerUtil.info("Usuario registrado — id: " + nuevoId + ", correo: " + usuario.getCorreo());
                    return nuevoId;
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("UsuarioDAO.registrar()", e);
            throw new RuntimeException("Error al registrar usuario: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return -1;
    }

    // -------------------------------------------------------
    // LOGIN
    // -------------------------------------------------------

    /**
     * Verifica credenciales de login.
     * Compara el hash SHA-256 de la contraseña ingresada con el almacenado.
     * Retorna el Usuario si las credenciales son correctas, null si no.
     *
     * LOG INFO: login exitoso (via LoggerUtil en el Servlet).
     * LOG WARN: intento fallido (via LoggerUtil en el Servlet).
     */
    public Usuario login(String correo, String contrasena) {
        String sql = "SELECT id_usuario, nombre, apellido, correo, contraseña, rol, estado, fecha_registro "
                   + "FROM usuario "
                   + "WHERE correo = ? AND contraseña = ? AND estado = 'ACTIVO'";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, correo.trim().toLowerCase());
                ps.setString(2, hashSHA256(contrasena));

                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("UsuarioDAO.login()", e);
            throw new RuntimeException("Error al verificar credenciales: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return null; // credenciales incorrectas o usuario inactivo
    }

    // -------------------------------------------------------
    // VALIDAR duplicados
    // -------------------------------------------------------

    /**
     * Verifica si ya existe un usuario con el correo indicado.
     * Previene registros duplicados.
     */
    public boolean existeCorreo(String correo) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE correo = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, correo.trim().toLowerCase());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("UsuarioDAO.existeCorreo()", e);
            throw new RuntimeException("Error al verificar correo: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return false;
    }

    // -------------------------------------------------------
    // BUSCAR por ID
    // -------------------------------------------------------

    /**
     * Busca un usuario por su ID.
     * Retorna null si no existe.
     */
    public Usuario buscarPorId(int id) {
        String sql = "SELECT id_usuario, nombre, apellido, correo, contraseña, rol, estado, fecha_registro "
                   + "FROM usuario WHERE id_usuario = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("UsuarioDAO.buscarPorId()", e);
            throw new RuntimeException("Error al buscar usuario por id: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return null;
    }

    // -------------------------------------------------------
    // Mapeado de ResultSet → Usuario
    // -------------------------------------------------------

    /** Mapea una fila de ResultSet a un objeto Usuario */
    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id_usuario"));
        u.setNombre(rs.getString("nombre"));
        u.setApellido(rs.getString("apellido"));
        u.setCorreo(rs.getString("correo"));
        u.setContrasena(rs.getString("contraseña"));
        u.setRol(rs.getString("rol"));
        u.setEstado(rs.getString("estado"));
        Date fechaReg = rs.getDate("fecha_registro");
        if (fechaReg != null) {
            u.setFechaRegistro(fechaReg.toLocalDate());
        }
        return u;
    }
}
