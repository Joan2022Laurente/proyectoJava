package controller;

import dao.CitaDAO;
import model.Cita;
import util.LoggerUtil;
import util.ReporteExcelUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * PRINCIPIO: MVC — Controller
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona la descarga del reporte Excel.
 *            No genera HTML ni accede directamente a la BD.
 * PRINCIPIO: D (Dependency Inversion) — CitaDAO inicializado en init().
 *
 * Solo accesible con rol ADMIN.
 * Genera y descarga el reporte Excel de todas las citas usando Apache POI.
 * URL: /reporte
 */
@WebServlet(name = "ReporteServlet", urlPatterns = {"/reporte"})
public class ReporteServlet extends HttpServlet {

    // PRINCIPIO: D — DAO como atributo de instancia inicializado en init()
    private CitaDAO citaDAO;

    @Override
    public void init() throws ServletException {
        citaDAO = new CitaDAO();
        LoggerUtil.info("ReporteServlet inicializado");
    }

    /** GET: verifica rol ADMIN, genera Excel y lo envía como descarga */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // -------------------------------------------------------
        // PRINCIPIO: Seguridad — verificar sesión y rol ADMIN
        // -------------------------------------------------------
        HttpSession sesion = req.getSession(false);
        if (sesion == null || sesion.getAttribute("usuarioRol") == null) {
            // LOG WARN: acceso sin sesión
            LoggerUtil.accesoSinSesion("/reporte");
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }

        String rol = (String) sesion.getAttribute("usuarioRol");
        if (!"ADMIN".equals(rol)) {
            // LOG WARN: acceso no autorizado
            LoggerUtil.accesoNoAutorizado(
                    (String) sesion.getAttribute("usuarioCorreo"), "ADMIN");
            resp.sendRedirect(req.getContextPath() + "/login?error=acceso");
            return;
        }

        try {
            // PRINCIPIO: DAO — consulta de citas delegada al CitaDAO
            List<Cita> citas = citaDAO.todasLasCitas();

            // PRINCIPIO: S — la generación del Excel está en ReporteExcelUtil, no aquí
            byte[] excelBytes = ReporteExcelUtil.generarReporteCitas(citas);

            // LOG INFO: reporte descargado (Logback)
            String adminCorreo = (String) sesion.getAttribute("usuarioCorreo");
            LoggerUtil.reporteDescargado(adminCorreo, citas.size());

            // -------------------------------------------------------
            // Headers de respuesta para descarga como archivo adjunto
            // -------------------------------------------------------
            resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            resp.setHeader("Content-Disposition", "attachment; filename=\"reporte-citas.xlsx\"");
            resp.setContentLength(excelBytes.length);
            resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            resp.setHeader("Pragma", "no-cache");
            resp.setDateHeader("Expires", 0);

            // Escribir bytes al stream de respuesta
            try (OutputStream out = resp.getOutputStream()) {
                out.write(excelBytes);
                out.flush();
            }

        } catch (Exception e) {
            // LOG ERROR: error generando el reporte
            LoggerUtil.error("Error al generar reporte Excel en ReporteServlet", e);
            resp.sendRedirect(req.getContextPath() + "/admin?accion=citas&error=reporte-fallido");
        }
    }

    /** POST: redirige a GET (misma lógica) */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}
