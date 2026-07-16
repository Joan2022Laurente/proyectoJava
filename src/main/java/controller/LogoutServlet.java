package controller;

import util.LoggerUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * PRINCIPIO: MVC — Controller
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona el cierre de sesión.
 *
 * Invalida la sesión activa y redirige al login.
 */
@WebServlet(name = "LogoutServlet", urlPatterns = {"/logout"})
public class LogoutServlet extends HttpServlet {

    @Override
    public void init() throws ServletException {
        LoggerUtil.info("LogoutServlet inicializado");
    }

    /** GET y POST: cierra la sesión y redirige a login */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        procesarLogout(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        procesarLogout(req, resp);
    }

    private void procesarLogout(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            String correo = (String) sesion.getAttribute("usuarioCorreo");
            // LOG INFO: logout exitoso
            LoggerUtil.logoutExitoso(correo != null ? correo : "desconocido");
            sesion.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login?mensaje=sesion-cerrada");
    }
}
