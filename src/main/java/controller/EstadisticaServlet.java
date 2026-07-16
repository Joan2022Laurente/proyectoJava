package controller;

import dao.EstadisticaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * PRINCIPIO: MVC — Controller (Servlet)
 * PRINCIPIO: S (Single Responsibility) — Solo ensambla el payload JSON de estadísticas.
 *
 * URL: /admin/estadisticas
 * Devuelve un JSON con 4 conjuntos de datos para los gráficos del panel admin:
 *   - porEstado   (pie)
 *   - porServicio (bar)
 *   - porDia      (line, últimos 30 días)
 *   - topMedicos  (lista, top 5 por citas atendidas)
 */
@WebServlet(name = "EstadisticaServlet", urlPatterns = {"/admin/estadisticas"})
public class EstadisticaServlet extends HttpServlet {

    private final EstadisticaDAO estadisticaDAO = new EstadisticaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        StringBuilder json = new StringBuilder();
        json.append("{");

        // --- porEstado (pie) ---
        Map<String, Integer> porEstado = estadisticaDAO.citasPorEstado();
        json.append("\"porEstado\":[");
        int i = 0;
        for (Map.Entry<String, Integer> e : porEstado.entrySet()) {
            if (i++ > 0) json.append(",");
            json.append("{\"estado\":\"").append(e.getKey()).append("\",\"total\":").append(e.getValue()).append("}");
        }
        json.append("],");

        // --- porServicio (bar) ---
        Map<String, Integer> porServicio = estadisticaDAO.citasPorServicio();
        json.append("\"porServicio\":[");
        i = 0;
        for (Map.Entry<String, Integer> e : porServicio.entrySet()) {
            if (i++ > 0) json.append(",");
            json.append("{\"servicio\":\"").append(e.getKey()).append("\",\"total\":").append(e.getValue()).append("}");
        }
        json.append("],");

        // --- porDia (line, últimos 30 días) ---
        Map<String, Integer> porDia = estadisticaDAO.citasPorDiaUltimos30();
        json.append("\"porDia\":[");
        i = 0;
        for (Map.Entry<String, Integer> e : porDia.entrySet()) {
            if (i++ > 0) json.append(",");
            json.append("{\"dia\":\"").append(e.getKey()).append("\",\"total\":").append(e.getValue()).append("}");
        }
        json.append("],");

        // --- topMedicos (lista) ---
        List<String[]> topMedicos = estadisticaDAO.topMedicosPorCitasAtendidas(5);
        json.append("\"topMedicos\":[");
        for (int j = 0; j < topMedicos.size(); j++) {
            if (j > 0) json.append(",");
            String[] m = topMedicos.get(j);
            json.append("{\"nombre\":\"").append(m[0]).append("\",\"total\":").append(m[1]).append("}");
        }
        json.append("]");

        json.append("}");
        resp.getWriter().write(json.toString());
    }
}
