package controller;

import util.LoggerUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import dao.CitaDAO;
import model.Cita;

/**
 * PRINCIPIO: MVC — Controller
 * PRINCIPIO: S (Single Responsibility) — Solo sirve el dashboard del paciente.
 *
 * Maneja /dashboard-paciente: verifica sesión y redirige al JSP.
 */
@WebServlet(name = "DashboardPacienteServlet", urlPatterns = {"/dashboard-paciente"})
public class DashboardPacienteServlet extends HttpServlet {

    private CitaDAO citaDAO;

    @Override
    public void init() throws ServletException {
        citaDAO = new CitaDAO();
        LoggerUtil.info("DashboardPacienteServlet inicializado");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion == null || !"PACIENTE".equals(sesion.getAttribute("usuarioRol"))) {
            LoggerUtil.accesoSinSesion("/dashboard-paciente");
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }
        
        Integer pacienteId = (Integer) sesion.getAttribute("pacienteId");
        if (pacienteId != null) {
            List<Cita> citas = citaDAO.getCitasPorPaciente(pacienteId);
            boolean tieneCanceladasPorMedico = citas.stream()
                .anyMatch(c -> "CANCELADA".equals(c.getEstado()) 
                            && c.getObservaciones() != null 
                            && c.getObservaciones().contains("[Cancelada por deshabilitación del médico]"));
            req.setAttribute("alertaCanceladas", tieneCanceladasPorMedico);
        }
        
        req.getRequestDispatcher("/dashboard-paciente.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}
