package controller;

import dao.MedicoDAO;
import dao.UsuarioDAO;
import model.Medico;
import model.Paciente;
import model.Usuario;
import util.LoggerUtil;
import util.ValidadorUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * PRINCIPIO: MVC — Controller PRINCIPIO: S (Single Responsibility) — Solo
 * gestiona el proceso de login. PRINCIPIO: D (Dependency Inversion) — Los DAOs
 * se inicializan en init(), no con new en doPost.
 *
 * Maneja GET → mostrar login.jsp POST → validar credenciales y redirigir según
 * rol
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    // PRINCIPIO: D — DAOs como atributos de instancia, inicializados en init()
    private UsuarioDAO usuarioDAO;
    private MedicoDAO medicoDAO;

    @Override
    public void init() throws ServletException {
        usuarioDAO = new UsuarioDAO();
        medicoDAO = new MedicoDAO();
        LoggerUtil.info("LoginServlet inicializado");
    }

    /**
     * GET: muestra la página de login
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Si ya hay sesión activa, redirigir al dashboard correspondiente
        HttpSession sesion = req.getSession(false);
        if (sesion != null && sesion.getAttribute("usuarioRol") != null) {
            redirigirPorRol((String) sesion.getAttribute("usuarioRol"), req.getContextPath(), resp);
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    /**
     * POST: procesa el formulario de login
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String correo = req.getParameter("correo");
        String contrasena = req.getParameter("contrasena");

        // Validación básica de entrada (nunca SQL en el Servlet)
        if (!ValidadorUtil.esCorreoValido(correo) || !ValidadorUtil.noEstaVacio(contrasena)) {
            LoggerUtil.loginFallido(correo != null ? correo : "(vacío)");
            resp.sendRedirect(req.getContextPath() + "/login?error=credenciales");
            return;
        }

        try {
            // PRINCIPIO: DAO — toda la lógica SQL está en UsuarioDAO, no aquí
            Usuario usuario = usuarioDAO.login(correo, contrasena);

            if (usuario == null) {
                // LOG WARN: intento fallido
                LoggerUtil.loginFallido(correo);
                resp.sendRedirect(req.getContextPath() + "/login?error=credenciales");
                return;
            }

            // LOG INFO: login exitoso
            LoggerUtil.loginExitoso(usuario.getCorreo(), usuario.getRol());

            // Crear sesión con datos del usuario
            HttpSession sesion = req.getSession(true);
            sesion.setAttribute("usuarioId", usuario.getId());
            sesion.setAttribute("usuarioCorreo", usuario.getCorreo());
            sesion.setAttribute("usuarioRol", usuario.getRol());
            sesion.setMaxInactiveInterval(30 * 60); // 30 minutos

            // Cargar datos adicionales según rol
            if ("PACIENTE".equals(usuario.getRol())) {
                Paciente paciente = medicoDAO.getPacientePorUsuarioId(usuario.getId());
                if (paciente != null) {
                    sesion.setAttribute("pacienteId", paciente.getId());
                    sesion.setAttribute("pacienteNombre", paciente.getNombreCompleto());
                }
            } else if ("MEDICO".equals(usuario.getRol())) {
                Medico medico = medicoDAO.getMedicoPorUsuarioId(usuario.getId());
                if (medico != null) {
                    sesion.setAttribute("medicoId", medico.getId());
                    sesion.setAttribute("medicoNombre", medico.getNombreCompleto());
                    sesion.setAttribute("medicoEspecialidad", medico.getEspecialidad());
                }
            }

            // Redirigir al dashboard correspondiente
            redirigirPorRol(usuario.getRol(), req.getContextPath(), resp);

        } catch (Exception e) {
            LoggerUtil.error("Error inesperado en LoginServlet", e);
            resp.sendRedirect(req.getContextPath() + "/login?error=servidor");
        }
    }

    /**
     * Redirige al Servlet controlador de cada rol usando contextPath absoluto.
     * CORRECCIÓN: apunta a Servlets (no a JSPs directamente) para que el
     * ciclo de vida MVC sea correcto: Servlet carga datos → forward al JSP.
     *
     * ADMIN   → /admin  (MedicoServlet, carga citas y hace forward)
     * MEDICO  → /citas?accion=agenda-medico  (CitaServlet, carga agenda)
     * PACIENTE→ /dashboard-paciente  (DashboardPacienteServlet)
     */
    private void redirigirPorRol(String rol, String contextPath, HttpServletResponse resp)
            throws IOException {
        switch (rol) {
            case "ADMIN"    -> resp.sendRedirect(contextPath + "/admin?accion=citas");
            case "MEDICO"   -> resp.sendRedirect(contextPath + "/citas?accion=agenda-medico");
            case "PACIENTE" -> resp.sendRedirect(contextPath + "/dashboard-paciente");
            default         -> resp.sendRedirect(contextPath + "/login?error=rol");
        }
    }
}
