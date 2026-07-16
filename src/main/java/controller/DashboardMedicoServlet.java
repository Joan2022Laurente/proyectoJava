package controller;

import util.LoggerUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;

/**
 * PRINCIPIO: MVC — Controller
 * PRINCIPIO: S (Single Responsibility) — Solo sirve el dashboard del médico.
 *
 * Maneja /dashboard-medico: verifica sesión y delega a CitaServlet
 * mediante sendRedirect a /citas?accion=agenda-medico para que
 * el CitaServlet cargue la agenda y haga el forward al JSP.
 *
 * CORRECCIÓN: este Servlet no existía, lo que causaba un 404 cuando el
 * LoginServlet redirigía a "dashboard-medico" para usuarios con rol MEDICO.
 */
@WebServlet(name = "DashboardMedicoServlet", urlPatterns = {"/dashboard-medico"})
public class DashboardMedicoServlet extends HttpServlet {

    @Override
    public void init() throws ServletException {
        LoggerUtil.info("DashboardMedicoServlet inicializado");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // PRINCIPIO: Seguridad — verificar sesión con rol MEDICO
        HttpSession sesion = req.getSession(false);
        if (sesion == null || !"MEDICO".equals(sesion.getAttribute("usuarioRol"))) {
            LoggerUtil.accesoSinSesion("/dashboard-medico");
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }
        // Delegar al CitaServlet para cargar la agenda y hacer forward al JSP.
        // Usamos forward (no redirect) para no crear un ciclo ni perder el request.
        String fecha = req.getParameter("fecha");
        String destino = "/citas?accion=agenda-medico"
                + (fecha != null && !fecha.isBlank() ? "&fecha=" + fecha : "");
        resp.sendRedirect(req.getContextPath() + destino);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}
