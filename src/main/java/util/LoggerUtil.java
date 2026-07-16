package util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PRINCIPIO: S (Single Responsibility) — Solo encapsula el acceso al logger.
 * PRINCIPIO: MVC — Utilidad transversal; no pertenece a ninguna capa específica.
 *
 * Wrapper de Logback para uso estandarizado en toda la aplicación.
 * Centraliza los niveles de log y los mensajes estándar del sistema.
 */
public class LoggerUtil {

    // -------------------------------------------------------
    // Loggers por módulo
    // -------------------------------------------------------
    private static final Logger LOG_AUTH    = LoggerFactory.getLogger("controller.auth");
    private static final Logger LOG_CITA    = LoggerFactory.getLogger("controller.cita");
    private static final Logger LOG_REPORTE = LoggerFactory.getLogger("controller.reporte");
    private static final Logger LOG_DB      = LoggerFactory.getLogger("dao");
    private static final Logger LOG_SISTEMA = LoggerFactory.getLogger("util");

    // Constructor privado: clase de utilidad estática
    private LoggerUtil() {}

    // -------------------------------------------------------
    // Logs de AUTENTICACIÓN
    // -------------------------------------------------------

    /** LOG INFO: Login exitoso */
    public static void loginExitoso(String correo, String rol) {
        LOG_AUTH.info("[AUTH] Login exitoso — correo: {}, rol: {}", correo, rol);
    }

    /** LOG WARN: Intento de login fallido */
    public static void loginFallido(String correo) {
        LOG_AUTH.warn("[AUTH] Intento de login fallido — correo: {}", correo);
    }

    /** LOG WARN: Acceso sin sesión activa */
    public static void accesoSinSesion(String ruta) {
        LOG_AUTH.warn("[AUTH] Acceso sin sesión — ruta solicitada: {}", ruta);
    }

    /** LOG WARN: Acceso sin permisos suficientes */
    public static void accesoNoAutorizado(String correo, String rolRequerido) {
        LOG_AUTH.warn("[AUTH] Acceso no autorizado — usuario: {}, rol requerido: {}", correo, rolRequerido);
    }

    /** LOG INFO: Cierre de sesión */
    public static void logoutExitoso(String correo) {
        LOG_AUTH.info("[AUTH] Logout exitoso — correo: {}", correo);
    }

    // -------------------------------------------------------
    // Logs de CITAS
    // -------------------------------------------------------

    /** LOG INFO: Cita agendada exitosamente */
    public static void citaAgendada(int idCita, int pacienteId, int medicoId, String fecha) {
        LOG_CITA.info("[CITA] Cita agendada — id: {}, paciente: {}, médico: {}, fecha: {}",
                idCita, pacienteId, medicoId, fecha);
    }

    /** LOG INFO: Cita cancelada */
    public static void citaCancelada(int idCita, int pacienteId) {
        LOG_CITA.info("[CITA] Cita cancelada — id: {}, paciente: {}", idCita, pacienteId);
    }

    /** LOG INFO: Cita reprogramada */
    public static void citaReprogramada(int idCita, String nuevaFecha, String nuevaHora) {
        LOG_CITA.info("[CITA] Cita reprogramada — id: {}, nueva fecha: {}, nueva hora: {}",
                idCita, nuevaFecha, nuevaHora);
    }

    /** LOG INFO: Cita marcada como atendida */
    public static void citaAtendida(int idCita, int medicoId) {
        LOG_CITA.info("[CITA] Cita marcada como ATENDIDA — id: {}, médico: {}", idCita, medicoId);
    }

    /** LOG WARN: Horario ocupado al intentar agendar */
    public static void horarioOcupado(int medicoId, String fecha, String hora) {
        LOG_CITA.warn("[CITA] Horario ocupado — médico: {}, fecha: {}, hora: {}", medicoId, fecha, hora);
    }

    // -------------------------------------------------------
    // Logs de REPORTE
    // -------------------------------------------------------

    /** LOG INFO: Reporte Excel descargado */
    public static void reporteDescargado(String adminCorreo, int totalRegistros) {
        LOG_REPORTE.info("[REPORTE] Excel descargado — admin: {}, registros: {}", adminCorreo, totalRegistros);
    }

    // -------------------------------------------------------
    // Logs de BASE DE DATOS
    // -------------------------------------------------------

    /** LOG INFO: Conexión a BD exitosa */
    public static void conexionExitosa(String host, String dbName) {
        LOG_DB.info("[DB] Conexión exitosa — host: {}, bd: {}", host, dbName);
    }

    /** LOG ERROR: Error de base de datos */
    public static void errorBD(String operacion, Exception ex) {
        LOG_DB.error("[DB] Error en operación '{}': {}", operacion, ex.getMessage(), ex);
    }

    // -------------------------------------------------------
    // Logs GENERALES
    // -------------------------------------------------------

    /** LOG INFO: Mensaje informativo general */
    public static void info(String mensaje) {
        LOG_SISTEMA.info("[SISTEMA] {}", mensaje);
    }

    /** LOG WARN: Advertencia general */
    public static void warn(String mensaje) {
        LOG_SISTEMA.warn("[SISTEMA] {}", mensaje);
    }

    /** LOG ERROR: Error general con excepción */
    public static void error(String mensaje, Exception ex) {
        LOG_SISTEMA.error("[SISTEMA] {}: {}", mensaje, ex.getMessage(), ex);
    }

    /** LOG ERROR: Error general sin excepción */
    public static void error(String mensaje) {
        LOG_SISTEMA.error("[SISTEMA] {}", mensaje);
    }

    /** LOG DEBUG: Debug general */
    public static void debug(String mensaje) {
        LOG_SISTEMA.debug("[SISTEMA] {}", mensaje);
    }
}
