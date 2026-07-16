package dao;

import model.Medico;
import model.Paciente;
import model.Usuario;
import util.LoggerUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * PRINCIPIO: MVC — DAO
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona médicos y pacientes en BD.
 * PRINCIPIO: DAO — SQL solo aquí, nunca en Servlets.
 */
public class MedicoDAO {

    // -------------------------------------------------------
    // MÉDICOS
    // -------------------------------------------------------

    /**
     * Retorna todos los médicos del sistema (JOIN con usuario, servicio y colegiatura).
     */
    public List<Medico> getTodosLosMedicos() {
        String sql = "SELECT m.id_medico, m.id_usuario, m.id_servicio, m.id_colegiatura, m.telefono, m.estado, "
                   + "       u.nombre, u.apellido, u.correo, "
                   + "       s.nombre AS nombre_servicio, "
                   + "       c.codigo_colegiatura "
                   + "FROM medico m "
                   + "JOIN usuario u ON u.id_usuario = m.id_usuario "
                   + "JOIN servicio s ON s.id_servicio = m.id_servicio "
                   + "JOIN colegiatura c ON c.id_colegiatura = m.id_colegiatura "
                   + "ORDER BY u.apellido, u.nombre";

        List<Medico> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMedico(rs));
                }
            }
            LoggerUtil.debug("MedicoDAO.getTodosLosMedicos() — registros: " + lista.size());
        } catch (SQLException e) {
            LoggerUtil.errorBD("MedicoDAO.getTodosLosMedicos()", e);
            throw new RuntimeException("Error al obtener lista de médicos: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return lista;
    }

    /**
     * Retorna médicos activos filtrados por nombre de especialidad (servicio).
     */
    public List<Medico> getMedicosPorEspecialidad(String especialidad) {
        String sql = "SELECT m.id_medico, m.id_usuario, m.id_servicio, m.id_colegiatura, m.telefono, m.estado, "
                   + "       u.nombre, u.apellido, u.correo, "
                   + "       s.nombre AS nombre_servicio, "
                   + "       c.codigo_colegiatura "
                   + "FROM medico m "
                   + "JOIN usuario u ON u.id_usuario = m.id_usuario "
                   + "JOIN servicio s ON s.id_servicio = m.id_servicio "
                   + "JOIN colegiatura c ON c.id_colegiatura = m.id_colegiatura "
                   + "WHERE s.nombre = ? AND m.estado = 'ACTIVO' AND u.estado = 'ACTIVO' "
                   + "ORDER BY u.apellido, u.nombre";

        List<Medico> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, especialidad);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    lista.add(mapearMedico(rs));
                }
            }
            LoggerUtil.debug("MedicoDAO.getMedicosPorEspecialidad(" + especialidad + ") — registros: " + lista.size());
        } catch (SQLException e) {
            LoggerUtil.errorBD("MedicoDAO.getMedicosPorEspecialidad()", e);
            throw new RuntimeException("Error al obtener médicos por especialidad: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return lista;
    }

    /**
     * Busca un médico por su ID.
     */
    public Medico getMedicoPorId(int id) {
        String sql = "SELECT m.id_medico, m.id_usuario, m.id_servicio, m.id_colegiatura, m.telefono, m.estado, "
                   + "       u.nombre, u.apellido, u.correo, "
                   + "       s.nombre AS nombre_servicio, "
                   + "       c.codigo_colegiatura "
                   + "FROM medico m "
                   + "JOIN usuario u ON u.id_usuario = m.id_usuario "
                   + "JOIN servicio s ON s.id_servicio = m.id_servicio "
                   + "JOIN colegiatura c ON c.id_colegiatura = m.id_colegiatura "
                   + "WHERE m.id_medico = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return mapearMedico(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("MedicoDAO.getMedicoPorId()", e);
            throw new RuntimeException("Error al buscar médico por id: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return null;
    }

    /**
     * Busca un médico por el usuario_id (para login de médicos).
     */
    public Medico getMedicoPorUsuarioId(int usuarioId) {
        String sql = "SELECT m.id_medico, m.id_usuario, m.id_servicio, m.id_colegiatura, m.telefono, m.estado, "
                   + "       u.nombre, u.apellido, u.correo, "
                   + "       s.nombre AS nombre_servicio, "
                   + "       c.codigo_colegiatura "
                   + "FROM medico m "
                   + "JOIN usuario u ON u.id_usuario = m.id_usuario "
                   + "JOIN servicio s ON s.id_servicio = m.id_servicio "
                   + "JOIN colegiatura c ON c.id_colegiatura = m.id_colegiatura "
                   + "WHERE m.id_usuario = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, usuarioId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return mapearMedico(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("MedicoDAO.getMedicoPorUsuarioId()", e);
            throw new RuntimeException("Error al buscar médico por usuarioId: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return null;
    }

    /**
     * Registra un nuevo médico en el sistema (transacción atómica):
     *   1. INSERT usuario (rol='MEDICO', estado='ACTIVO')
     *   2. INSERT colegiatura (codigo, fecha_emision=hoy, estado='VIGENTE')
     *   3. INSERT medico (id_usuario, id_servicio, id_colegiatura, telefono, estado='ACTIVO')
     * Si cualquier paso falla, se hace rollback para no dejar registros huérfanos.
     */
    public void registrarMedico(Medico medico, String correo, String contrasenaHash,
                                String codigoColegiatura, int servicioId) {
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false); // transacción

            // 1. Crear usuario con rol MEDICO
            String sqlUsuario = "INSERT INTO usuario (nombre, apellido, correo, contraseña, rol, estado, fecha_registro) "
                              + "VALUES (?, ?, ?, ?, 'MEDICO', 'ACTIVO', CURRENT_DATE) RETURNING id_usuario";
            int nuevoUsuarioId;
            try (PreparedStatement ps = conn.prepareStatement(sqlUsuario)) {
                ps.setString(1, medico.getNombre());
                ps.setString(2, medico.getApellido());
                ps.setString(3, correo.trim().toLowerCase());
                ps.setString(4, contrasenaHash);
                ResultSet rs = ps.executeQuery();
                rs.next();
                nuevoUsuarioId = rs.getInt(1);
            }

            // 2. Crear colegiatura
            String sqlColegiatura = "INSERT INTO colegiatura (codigo_colegiatura, fecha_emision, estado) "
                                  + "VALUES (?, CURRENT_DATE, 'VIGENTE') RETURNING id_colegiatura";
            int nuevaColegiaturaId;
            try (PreparedStatement ps = conn.prepareStatement(sqlColegiatura)) {
                ps.setString(1, codigoColegiatura.trim());
                ResultSet rs = ps.executeQuery();
                rs.next();
                nuevaColegiaturaId = rs.getInt(1);
            }

            // 3. Crear registro en tabla medico
            String sqlMedico = "INSERT INTO medico (id_usuario, id_servicio, id_colegiatura, telefono, estado) "
                             + "VALUES (?, ?, ?, ?, 'ACTIVO')";
            try (PreparedStatement ps = conn.prepareStatement(sqlMedico)) {
                ps.setInt(1, nuevoUsuarioId);
                ps.setInt(2, servicioId);
                ps.setInt(3, nuevaColegiaturaId);
                ps.setString(4, medico.getTelefono());
                ps.executeUpdate();
            }

            conn.commit();
            LoggerUtil.info("MedicoDAO.registrarMedico() — médico registrado: " + medico.getNombre() + " " + medico.getApellido());
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { LoggerUtil.errorBD("rollback registrarMedico", ex); }
            }
            LoggerUtil.errorBD("MedicoDAO.registrarMedico()", e);
            throw new RuntimeException("Error al registrar médico: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { /* ignorar */ }
            }
            ConexionDB.cerrarConexion(conn);
        }
    }

    /**
     * Actualiza el estado (ACTIVO/INACTIVO) de un médico.
     */
    public void actualizarEstado(int medicoId, String estado) {
        String sql = "UPDATE medico SET estado = ? WHERE id_medico = ?";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, estado);
                ps.setInt(2, medicoId);
                ps.executeUpdate();
            }
            LoggerUtil.info("MedicoDAO.actualizarEstado() — medicoId: " + medicoId + ", estado: " + estado);
        } catch (SQLException e) {
            LoggerUtil.errorBD("MedicoDAO.actualizarEstado()", e);
            throw new RuntimeException("Error al actualizar estado del médico: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
    }

    // -------------------------------------------------------
    // PACIENTES
    // -------------------------------------------------------

    /**
     * Registra un nuevo paciente vinculado a un usuario existente.
     * Maneja nulos en telefono, sexo y fecha_nacimiento con valores por defecto.
     */
    public void registrarPaciente(Paciente paciente) {
        String sql = "INSERT INTO paciente (id_usuario, dni, telefono, direccion, fecha_nacimiento, sexo) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, paciente.getUsuarioId());
                ps.setString(2, paciente.getDni());
                // telefono NOT NULL en BD: usar cadena vacía como fallback
                ps.setString(3, paciente.getTelefono() != null && !paciente.getTelefono().isBlank()
                        ? paciente.getTelefono() : "");
                ps.setString(4, paciente.getDireccion()); // nullable
                if (paciente.getFechaNacimiento() != null) {
                    ps.setDate(5, Date.valueOf(paciente.getFechaNacimiento()));
                } else {
                    ps.setNull(5, Types.DATE);
                }
                // sexo NOT NULL en BD: usar NO_ESPECIFICADO como fallback
                ps.setString(6, paciente.getSexo() != null && !paciente.getSexo().isBlank()
                        ? paciente.getSexo() : "NO_ESPECIFICADO");
                ps.executeUpdate();
            }
            LoggerUtil.info("MedicoDAO.registrarPaciente() — paciente registrado: " + paciente.getDni());
        } catch (SQLException e) {
            LoggerUtil.errorBD("MedicoDAO.registrarPaciente()", e);
            throw new RuntimeException("Error al registrar paciente: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
    }

    /**
     * Registra usuario + paciente en una sola transacción atómica.
     * Si cualquier paso falla, se hace rollback completo para no dejar
     * un usuario sin paciente asociado ni viceversa.
     *
     * @param usuario  Usuario con nombre, apellido, correo y contraseña (texto plano — se hashea aquí)
     * @param paciente Paciente con dni, telefono, fechaNacimiento y sexo
     * @return id_usuario del nuevo usuario creado
     */
    public int registrarUsuarioYPaciente(Usuario usuario, Paciente paciente) {
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false); // transacción

            // 1. Crear registro en tabla usuario (rol PACIENTE)
            String sqlUsuario = "INSERT INTO usuario (nombre, apellido, correo, contraseña, rol, estado, fecha_registro) "
                              + "VALUES (?, ?, ?, ?, 'PACIENTE', 'ACTIVO', CURRENT_DATE) RETURNING id_usuario";
            int nuevoUsuarioId;
            try (PreparedStatement ps = conn.prepareStatement(sqlUsuario)) {
                ps.setString(1, usuario.getNombre());
                ps.setString(2, usuario.getApellido());
                ps.setString(3, usuario.getCorreo().trim().toLowerCase());
                ps.setString(4, UsuarioDAO.hashSHA256(usuario.getContrasena()));
                ResultSet rs = ps.executeQuery();
                rs.next();
                nuevoUsuarioId = rs.getInt(1);
            }

            // 2. Crear registro en tabla paciente vinculado al usuario recién creado
            String sqlPaciente = "INSERT INTO paciente (id_usuario, dni, telefono, direccion, fecha_nacimiento, sexo) "
                               + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlPaciente)) {
                ps.setInt(1, nuevoUsuarioId);
                ps.setString(2, paciente.getDni());
                ps.setString(3, paciente.getTelefono() != null ? paciente.getTelefono() : "");
                ps.setString(4, paciente.getDireccion()); // nullable
                if (paciente.getFechaNacimiento() != null) {
                    ps.setDate(5, Date.valueOf(paciente.getFechaNacimiento()));
                } else {
                    ps.setNull(5, Types.DATE);
                }
                ps.setString(6, paciente.getSexo() != null ? paciente.getSexo() : "NO_ESPECIFICADO");
                ps.executeUpdate();
            }

            conn.commit();
            LoggerUtil.info("MedicoDAO.registrarUsuarioYPaciente() — correo: "
                    + usuario.getCorreo() + ", DNI: " + paciente.getDni());
            return nuevoUsuarioId;

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {
                    LoggerUtil.errorBD("rollback registrarUsuarioYPaciente", ex);
                }
            }
            LoggerUtil.errorBD("MedicoDAO.registrarUsuarioYPaciente()", e);
            throw new RuntimeException("Error al registrar paciente: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { /* ignorar */ }
            }
            ConexionDB.cerrarConexion(conn);
        }
    }

    /**
     * Busca un paciente por usuario_id (para login de pacientes).
     */
    public Paciente getPacientePorUsuarioId(int usuarioId) {
        String sql = "SELECT p.id_paciente, p.id_usuario, p.dni, p.telefono, p.direccion, "
                   + "       p.fecha_nacimiento, p.sexo, u.nombre, u.apellido, u.correo, u.estado "
                   + "FROM paciente p "
                   + "JOIN usuario u ON u.id_usuario = p.id_usuario "
                   + "WHERE p.id_usuario = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, usuarioId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return mapearPaciente(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("MedicoDAO.getPacientePorUsuarioId()", e);
            throw new RuntimeException("Error al buscar paciente: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return null;
    }

    /**
     * Verifica si ya existe un paciente con el DNI indicado.
     */
    public boolean existeDni(String dni) {
        String sql = "SELECT COUNT(*) FROM paciente WHERE dni = ?";
        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, dni);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LoggerUtil.errorBD("MedicoDAO.existeDni()", e);
            throw new RuntimeException("Error al verificar DNI: " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrarConexion(conn);
        }
        return false;
    }

    // -------------------------------------------------------
    // Mapeadores privados
    // -------------------------------------------------------

    private Medico mapearMedico(ResultSet rs) throws SQLException {
        Medico m = new Medico();
        m.setId(rs.getInt("id_medico"));
        m.setUsuarioId(rs.getInt("id_usuario"));
        m.setServicioId(rs.getInt("id_servicio"));
        m.setColegiaturaId(rs.getInt("id_colegiatura"));
        m.setTelefono(rs.getString("telefono"));
        m.setEstado(rs.getString("estado"));
        // Datos enriquecidos (JOIN)
        m.setNombre(rs.getString("nombre"));
        m.setApellido(rs.getString("apellido"));
        m.setEspecialidad(rs.getString("nombre_servicio"));
        m.setCodigoColegiatura(rs.getString("codigo_colegiatura"));
        m.setCorreo(rs.getString("correo"));
        return m;
    }

    private Paciente mapearPaciente(ResultSet rs) throws SQLException {
        Paciente p = new Paciente();
        p.setId(rs.getInt("id_paciente"));
        p.setUsuarioId(rs.getInt("id_usuario"));
        p.setNombre(rs.getString("nombre"));
        p.setApellido(rs.getString("apellido"));
        p.setDni(rs.getString("dni"));
        p.setTelefono(rs.getString("telefono"));
        p.setDireccion(rs.getString("direccion"));
        Date fn = rs.getDate("fecha_nacimiento");
        if (fn != null) p.setFechaNacimiento(fn.toLocalDate());
        p.setSexo(rs.getString("sexo"));
        p.setCorreo(rs.getString("correo"));
        p.setEstado(rs.getString("estado"));
        return p;
    }
}
