package controller;

import dao.CitaDAO;
import dao.HorarioDAO;
import dao.MedicoDAO;
import model.Cita;
import model.Medico;
import util.LoggerUtil;
import util.ValidadorUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

/**
 * PRINCIPIO: MVC — Controller
 * PRINCIPIO: S (Single Responsibility) — Gestiona todas las operaciones de citas (agendar,
 *            cancelar, reprogramar, consultar) según el parámetro "accion".
 * PRINCIPIO: D (Dependency Inversion) — DAOs inicializados en init().
 *
 * URL: /citas?accion=[agendar|cancelar|reprogramar|mis-citas|agenda-medico|atender|horariosOcupados|medicos-por-especialidad]
 */
@WebServlet(name = "CitaServlet", urlPatterns = {"/citas"})
public class CitaServlet extends HttpServlet {

    // PRINCIPIO: D — DAOs como atributos de instancia
    private CitaDAO  citaDAO;
    private MedicoDAO medicoDAO;

    @Override
    public void init() throws ServletException {
        citaDAO   = new CitaDAO();
        medicoDAO = new MedicoDAO();
        LoggerUtil.info("CitaServlet inicializado");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // PRINCIPIO: Seguridad — verificar sesión activa
        HttpSession sesion = req.getSession(false);
        if (sesion == null || sesion.getAttribute("usuarioRol") == null) {
            LoggerUtil.accesoSinSesion(req.getRequestURI());
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }

        String accion = req.getParameter("accion");
        if (accion == null) accion = "mis-citas";

        switch (accion) {
            case "mis-citas"       -> mostrarMisCitas(req, resp, sesion);
            case "agendar"         -> mostrarFormularioAgendar(req, resp, sesion);
            case "agenda-medico"   -> mostrarAgendaMedico(req, resp, sesion);
            case "horariosOcupados"-> responderHorariosOcupados(req, resp);
            case "medicos-por-especialidad" -> responderMedicosPorEspecialidad(req, resp);
            case "imprimir-ticket" -> imprimirTicket(req, resp, sesion);
            default -> resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // Verificar sesión
        HttpSession sesion = req.getSession(false);
        if (sesion == null || sesion.getAttribute("usuarioRol") == null) {
            LoggerUtil.accesoSinSesion(req.getRequestURI());
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }

        String accion = req.getParameter("accion");
        if (accion == null) accion = "";

        switch (accion) {
            case "agendar"      -> procesarAgendarCita(req, resp, sesion);
            case "cancelar"     -> procesarCancelarCita(req, resp, sesion);
            case "reprogramar"  -> procesarReprogramarCita(req, resp, sesion);
            case "atender"      -> procesarMarcarAtendida(req, resp, sesion);
            case "generar-horarios" -> procesarGenerarHorarios(req, resp, sesion);
            default -> resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas");
        }
    }

    // -------------------------------------------------------
    // GET handlers
    // -------------------------------------------------------

    /** Carga y muestra el historial de citas del paciente en sesión */
    private void mostrarMisCitas(HttpServletRequest req, HttpServletResponse resp,
                                  HttpSession sesion) throws ServletException, IOException {
        String rol = (String) sesion.getAttribute("usuarioRol");
        if (!"PACIENTE".equals(rol)) {
            LoggerUtil.accesoNoAutorizado((String) sesion.getAttribute("usuarioCorreo"), "PACIENTE");
            resp.sendRedirect(req.getContextPath() + "/login?error=acceso");
            return;
        }

        // CORRECCIÓN: getAttribute devuelve Object (Integer), casteo seguro con guarda nula
        Integer pacienteIdObj = (Integer) sesion.getAttribute("pacienteId");
        if (pacienteIdObj == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }
        int pacienteId = pacienteIdObj;
        String filtroEstado = req.getParameter("estado"); // puede ser null

        List<Cita> citas = citaDAO.getCitasPorPaciente(pacienteId);

        // Filtro por estado (presentación, sin SQL extra)
        if (filtroEstado != null && !filtroEstado.isBlank() && !"TODOS".equals(filtroEstado)) {
            citas = citas.stream()
                         .filter(c -> filtroEstado.equals(c.getEstado()))
                         .toList();
        }

        req.setAttribute("citas", citas);
        req.setAttribute("filtroEstado", filtroEstado);
        req.getRequestDispatcher("/mis-citas.jsp").forward(req, resp);
    }

    /** Carga el formulario para agendar una nueva cita */
    private void mostrarFormularioAgendar(HttpServletRequest req, HttpServletResponse resp,
                                           HttpSession sesion) throws ServletException, IOException {
        String rol = (String) sesion.getAttribute("usuarioRol");
        if (!"PACIENTE".equals(rol)) {
            resp.sendRedirect(req.getContextPath() + "/login?error=acceso");
            return;
        }
        // Cargar especialidades directamente desde la BD (no usar caché estática que puede estar vacía)
        req.setAttribute("especialidades", new dao.ServicioDAO().listarNombres());
        req.setAttribute("tipos", ValidadorUtil.TIPOS_CITA);
        req.getRequestDispatcher("/agendar-cita.jsp").forward(req, resp);
    }

    /** Carga la agenda del día del médico en sesión */
    private void mostrarAgendaMedico(HttpServletRequest req, HttpServletResponse resp,
                                      HttpSession sesion) throws ServletException, IOException {
        String rol = (String) sesion.getAttribute("usuarioRol");
        if (!"MEDICO".equals(rol)) {
            resp.sendRedirect(req.getContextPath() + "/login?error=acceso");
            return;
        }

        // CORRECCIÓN: casteo seguro con guarda nula
        Integer medicoIdObj = (Integer) sesion.getAttribute("medicoId");
        if (medicoIdObj == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }
        int medicoId = medicoIdObj;
        String fecha = req.getParameter("fecha");
        if (fecha == null || fecha.isBlank()) {
            fecha = LocalDate.now().toString();
        }

        List<Cita> citas = citaDAO.getCitasPorMedico(medicoId, fecha);
        req.setAttribute("citas", citas);
        req.setAttribute("fechaSeleccionada", fecha);
        req.getRequestDispatcher("/dashboard-medico.jsp").forward(req, resp);
    }

    /**
     * Responde con JSON los horarios ocupados de un médico en una fecha.
     * Usado por AJAX en agendar-cita.jsp.
     */
    private void responderHorariosOcupados(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String medicoIdStr = req.getParameter("medicoId");
        String fecha       = req.getParameter("fecha");

        resp.setContentType("application/json;charset=UTF-8");

        if (medicoIdStr == null || fecha == null || fecha.isBlank()) {
            resp.getWriter().write("[]");
            return;
        }
        try {
            int medicoId = Integer.parseInt(medicoIdStr);
            // Ahora los slots vienen de la tabla horario; devolvemos los LIBRES (disponibles)
            List<String> libres = new HorarioDAO().listarHorasLibres(medicoId, LocalDate.parse(fecha));

            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < libres.size(); i++) {
                // Recortar de HH:mm:ss a HH:mm para el selector
                String h = libres.get(i).length() >= 5 ? libres.get(i).substring(0, 5) : libres.get(i);
                json.append("\"").append(h).append("\"");
                if (i < libres.size() - 1) json.append(",");
            }
            json.append("]");
            resp.getWriter().write(json.toString());
        } catch (Exception e) {
            LoggerUtil.error("Error en responderHorariosOcupados", e);
            resp.getWriter().write("[]");
        }
    }

    /**
     * Responde con JSON la lista de médicos por especialidad.
     * Usado por AJAX en agendar-cita.jsp.
     */
    private void responderMedicosPorEspecialidad(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String especialidad = req.getParameter("especialidad");
        resp.setContentType("application/json;charset=UTF-8");

        if (especialidad == null || especialidad.isBlank()) {
            resp.getWriter().write("[]");
            return;
        }
        try {
            List<Medico> medicos = medicoDAO.getMedicosPorEspecialidad(especialidad);
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < medicos.size(); i++) {
                Medico m = medicos.get(i);
                json.append("{\"id\":").append(m.getId())
                    .append(",\"nombre\":\"Dr. ").append(m.getNombre())
                    .append(" ").append(m.getApellido()).append("\"}");
                if (i < medicos.size() - 1) json.append(",");
            }
            json.append("]");
            resp.getWriter().write(json.toString());
        } catch (Exception e) {
            LoggerUtil.error("Error en responderMedicosPorEspecialidad", e);
            resp.getWriter().write("[]");
        }
    }

    /**
     * Genera el ticket de la cita en PDF usando JasperReports
     */
    private void imprimirTicket(HttpServletRequest req, HttpServletResponse resp, HttpSession sesion) 
            throws ServletException, IOException {
        String idCitaStr = req.getParameter("idCita");
        if (idCitaStr == null || idCitaStr.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=datos-invalidos");
            return;
        }

        try {
            int idCita = Integer.parseInt(idCitaStr);
            Cita cita = citaDAO.getCitaPorId(idCita);

            if (cita == null) {
                resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=cita-invalida");
                return;
            }

            // Validar que el paciente actual sea el dueño de la cita o que sea admin
            String rol = (String) sesion.getAttribute("usuarioRol");
            if ("PACIENTE".equals(rol)) {
                Integer pacienteId = (Integer) sesion.getAttribute("pacienteId");
                if (pacienteId == null || cita.getPacienteId() != pacienteId) {
                    resp.sendRedirect(req.getContextPath() + "/login?error=acceso");
                    return;
                }
            }

            // Preparar parámetros para JasperReports
            Map<String, Object> parametros = new HashMap<>();
            DateTimeFormatter formatterFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter formatterHora = DateTimeFormatter.ofPattern("HH:mm");

            parametros.put("P_FECHA_CITA", cita.getFecha().format(formatterFecha));
            parametros.put("P_HORA_CITA", cita.getHora().format(formatterHora));
            parametros.put("P_MEDICO", cita.getNombreCompletoMedico());
            parametros.put("P_ESPECIALIDAD", cita.getEspecialidad());
            parametros.put("P_TIPO_ATENCION", cita.getTipo());
            parametros.put("P_PACIENTE", cita.getNombreCompletoPaciente());
            parametros.put("P_ESTADO", cita.getEstado());
            parametros.put("P_FECHA_IMPRESION", LocalDate.now().format(formatterFecha));
            parametros.put("P_HORA_IMPRESION", LocalTime.now().format(formatterHora));
            parametros.put("P_ID_CITA", String.valueOf(cita.getId()));

            // Cargar y compilar el reporte
            InputStream jrxmlInput = getClass().getResourceAsStream("/reports/ticket-cita.jrxml");
            if (jrxmlInput == null) {
                throw new RuntimeException("No se encontró el template del reporte (ticket-cita.jrxml)");
            }
            
            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlInput);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parametros, new JREmptyDataSource());
            byte[] pdfBytes = JasperExportManager.exportReportToPdf(jasperPrint);

            // Configurar respuesta para PDF
            resp.setContentType("application/pdf");
            resp.setHeader("Content-Disposition", "inline; filename=\"ticket-cita-" + idCita + ".pdf\"");
            resp.setContentLength(pdfBytes.length);
            resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

            try (OutputStream out = resp.getOutputStream()) {
                out.write(pdfBytes);
                out.flush();
            }

            LoggerUtil.info("Ticket PDF generado para la cita " + idCita);

        } catch (Exception e) {
            LoggerUtil.error("Error al generar ticket PDF", e);
            resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=reporte-fallido");
        }
    }

    // -------------------------------------------------------
    // POST handlers
    // -------------------------------------------------------

    /** Procesa el formulario de agendar una nueva cita */
    private void procesarAgendarCita(HttpServletRequest req, HttpServletResponse resp,
                                      HttpSession sesion) throws IOException, ServletException {
        String rol = (String) sesion.getAttribute("usuarioRol");
        if (!"PACIENTE".equals(rol)) {
            resp.sendRedirect(req.getContextPath() + "/login?error=acceso");
            return;
        }

        // CORRECCIÓN: casteo seguro con guarda nula
        Integer pacienteIdObj = (Integer) sesion.getAttribute("pacienteId");
        if (pacienteIdObj == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }
        int    pacienteId   = pacienteIdObj;
        String medicoIdStr  = req.getParameter("medicoId");
        String fecha        = req.getParameter("fecha");
        String hora         = req.getParameter("hora");
        String tipo         = req.getParameter("tipo");
        String especialidad = req.getParameter("especialidad");
        String observaciones= req.getParameter("observaciones");

        // Validaciones básicas: todos los campos obligatorios deben estar presentes
        // NOTA: no se valida especialidad contra lista estática (puede estar vacía al startup)
        if (!ValidadorUtil.noEstaVacio(medicoIdStr) || !ValidadorUtil.noEstaVacio(fecha)
                || !ValidadorUtil.noEstaVacio(hora) || !ValidadorUtil.esTipoCitaValido(tipo)
                || !ValidadorUtil.noEstaVacio(especialidad)) {
            req.setAttribute("errorMensaje", "Todos los campos son obligatorios y deben ser válidos.");
            req.setAttribute("especialidades", new dao.ServicioDAO().listarNombres());
            req.setAttribute("tipos", ValidadorUtil.TIPOS_CITA);
            req.getRequestDispatcher("/agendar-cita.jsp").forward(req, resp);
            return;
        }

        try {
            int medicoId = Integer.parseInt(medicoIdStr);

            // Resolver el slot de horario (id_horario) a partir de médico + fecha + hora.
            // El slot debe estar LIBRE; si no existe o está ocupado, se rechaza.
            int horarioId = new dao.HorarioDAO().resolverHorarioLibre(
                    medicoId, LocalDate.parse(fecha), LocalTime.parse(hora));
            if (horarioId <= 0) {
                req.setAttribute("errorMensaje", "El horario seleccionado ya no está disponible. Elija otro.");
                req.setAttribute("especialidades", ValidadorUtil.ESPECIALIDADES_DISPONIBLES);
                req.setAttribute("tipos", ValidadorUtil.TIPOS_CITA);
                req.getRequestDispatcher("/agendar-cita.jsp").forward(req, resp);
                return;
            }

            LocalDate fechaParsed = LocalDate.parse(fecha);
            if (fechaParsed.isBefore(LocalDate.now())) {
                req.setAttribute("errorMensaje", "No se puede agendar citas en fechas pasadas.");
                req.setAttribute("especialidades", new dao.ServicioDAO().listarNombres());
                req.setAttribute("tipos", ValidadorUtil.TIPOS_CITA);
                req.getRequestDispatcher("/agendar-cita.jsp").forward(req, resp);
                return;
            }

            Cita cita = new Cita();
            cita.setPacienteId(pacienteId);
            cita.setMedicoId(medicoId);
            cita.setHorarioId(horarioId);
            cita.setFecha(LocalDate.parse(fecha));
            cita.setHora(LocalTime.parse(hora));
            cita.setTipo(tipo.toUpperCase());
            cita.setEspecialidad(especialidad);
            cita.setObservaciones(observaciones);

            // PRINCIPIO: DAO — la validación de conflicto está en CitaDAO, no aquí
            int nuevoId = citaDAO.agendar(cita);

            // Si la cita es VIRTUAL, generar enlace Jitsi Meet
            String enlaceMeet = null;
            if ("VIRTUAL".equals(tipo.toUpperCase())) {
                try {
                    enlaceMeet = new dao.ConsultaVirtualDAO().generarYGuardar(nuevoId);
                } catch (Exception eMeet) {
                    LoggerUtil.error("Error al generar enlace virtual (no bloquea la cita)", eMeet);
                }
            }

            // Enviar correo de confirmación (efecto secundario: no bloquea la cita)
            try {
                Medico medico = new dao.MedicoDAO().getMedicoPorId(medicoId);
                String correoPaciente = citaDAO.getCorreoPaciente(pacienteId);
                if (medico != null && correoPaciente != null) {
                    String asunto = "Confirmación de Cita Médica - Posta Médica";
                    String bloqueVirtual = (enlaceMeet != null)
                        ? "<p><strong>Enlace de videollamada:</strong> <a href=\"" + enlaceMeet + "\">" + enlaceMeet + "</a><br/>"
                          + "<small>Puede unirse a la reunión 5 minutos antes de la hora indicada.</small></p>"
                        : "";
                    String cuerpo = String.format(
                            "<h2>Estimado/a paciente,</h2>" +
                            "<p>Su cita ha sido <strong>agendada exitosamente</strong>.</p>" +
                            "<ul>" +
                            "<li><strong>Médico:</strong> Dr(a). %s %s</li>" +
                            "<li><strong>Especialidad:</strong> %s</li>" +
                            "<li><strong>Fecha:</strong> %s</li>" +
                            "<li><strong>Hora:</strong> %s</li>" +
                            "<li><strong>Modalidad:</strong> %s</li>" +
                            "</ul>" +
                            "%s" +
                            "<p>Atentamente,<br/>La Administración de Posta Médica</p>",
                            medico.getNombre(), medico.getApellido(),
                            medico.getEspecialidad(), fecha, hora, tipo.toUpperCase(),
                            bloqueVirtual);
                    new dao.NotificacionDAO().registrarYEnviar(nuevoId, "CONFIRMACION_CITA",
                            "Cita agendada id=" + nuevoId, correoPaciente, asunto, cuerpo);
                }
            } catch (Exception eMail) {
                LoggerUtil.error("Error al enviar correo de confirmación (no bloquea la cita)", eMail);
            }


            resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&exito=cita-agendada");

        } catch (IllegalStateException e) {
            if ("ESPECIALIDAD_DUPLICADA".equals(e.getMessage())) {
                req.setAttribute("errorMensaje", "No puede registrar más de una cita de la misma especialidad en el mismo día.");
            } else if ("HORA_DUPLICADA".equals(e.getMessage())) {
                req.setAttribute("errorMensaje", "Ya tiene otra cita agendada exactamente a la misma fecha y hora.");
            } else {
                req.setAttribute("errorMensaje", "El horario seleccionado ya está ocupado. Elija otro.");
            }
            req.setAttribute("especialidades", new dao.ServicioDAO().listarNombres());
            req.setAttribute("tipos", ValidadorUtil.TIPOS_CITA);
            req.getRequestDispatcher("/agendar-cita.jsp").forward(req, resp);
        } catch (Exception e) {
            LoggerUtil.error("Error al agendar cita", e);
            req.setAttribute("errorMensaje", "Error interno. Intente más tarde.");
            req.setAttribute("especialidades", new dao.ServicioDAO().listarNombres());
            req.setAttribute("tipos", ValidadorUtil.TIPOS_CITA);
            req.getRequestDispatcher("/agendar-cita.jsp").forward(req, resp);
        }
    }

    /** Procesa la cancelación de una cita */
    private void procesarCancelarCita(HttpServletRequest req, HttpServletResponse resp,
                                       HttpSession sesion) throws IOException {
        String rol = (String) sesion.getAttribute("usuarioRol");
        if (!"PACIENTE".equals(rol)) {
            resp.sendRedirect(req.getContextPath() + "/login?error=acceso");
            return;
        }

        // CORRECCIÓN: casteo seguro con guarda nula
        Integer pacienteIdObj = (Integer) sesion.getAttribute("pacienteId");
        if (pacienteIdObj == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }
        int pacienteId = pacienteIdObj;
        String idCitaStr = req.getParameter("idCita");

        if (!ValidadorUtil.noEstaVacio(idCitaStr)) {
            resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=cita-invalida");
            return;
        }

        try {
            int idCita = Integer.parseInt(idCitaStr);
            Integer usuarioId = (Integer) sesion.getAttribute("usuarioId");
            boolean cancelada = citaDAO.cancelar(idCita, pacienteId, usuarioId != null ? usuarioId : pacienteId);
            if (cancelada) {
                // Enviar correo de cancelación (efecto secundario)
                try {
                    Cita cita = citaDAO.getCitaPorId(idCita);
                    String correoPaciente = citaDAO.getCorreoPaciente(pacienteId);
                    if (cita != null && correoPaciente != null) {
                        String asunto = "Cancelación de Cita Médica - Posta Médica";
                        String cuerpo = String.format(
                                "<h2>Estimado/a paciente,</h2>" +
                                "<p>Su cita ha sido <strong>cancelada</strong>.</p>" +
                                "<ul>" +
                                "<li><strong>Médico:</strong> Dr(a). %s %s</li>" +
                                "<li><strong>Fecha:</strong> %s</li>" +
                                "<li><strong>Hora:</strong> %s</li>" +
                                "</ul>" +
                                "<p>Si desea agendar una nueva cita, ingrese al sistema.</p>" +
                                "<p>Atentamente,<br/>La Administración de Posta Médica</p>",
                                cita.getNombreMedico(), cita.getApellidoMedico(),
                                cita.getFecha() != null ? cita.getFecha().toString() : "",
                                cita.getHora() != null ? cita.getHora().toString() : "");
                        new dao.NotificacionDAO().registrarYEnviar(idCita, "CANCELACION_CITA",
                                "Cita cancelada id=" + idCita, correoPaciente, asunto, cuerpo);
                    }
                } catch (Exception eMail) {
                    LoggerUtil.error("Error al enviar correo de cancelación (no bloquea la cita)", eMail);
                }
                resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&exito=cita-cancelada");
            } else {
                resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=no-cancelable");
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al cancelar cita", e);
            resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=servidor");
        }
    }

    /** Procesa la reprogramación de una cita */
    private void procesarReprogramarCita(HttpServletRequest req, HttpServletResponse resp,
                                          HttpSession sesion) throws IOException {
        String rol = (String) sesion.getAttribute("usuarioRol");
        if (!"PACIENTE".equals(rol)) {
            resp.sendRedirect(req.getContextPath() + "/login?error=acceso");
            return;
        }

        // CORRECCIÓN: casteo seguro con guarda nula
        Integer pacienteIdObj = (Integer) sesion.getAttribute("pacienteId");
        if (pacienteIdObj == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }
        int pacienteId = pacienteIdObj;
        String idCitaStr  = req.getParameter("idCita");
        String nuevaFecha = req.getParameter("nuevaFecha");
        String nuevaHora  = req.getParameter("nuevaHora");

        if (!ValidadorUtil.noEstaVacio(idCitaStr) || !ValidadorUtil.noEstaVacio(nuevaFecha)
                || !ValidadorUtil.noEstaVacio(nuevaHora)) {
            resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=datos-invalidos");
            return;
        }

        LocalDate fechaParsed = LocalDate.parse(nuevaFecha);
        if (fechaParsed.isBefore(LocalDate.now())) {
            resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=fecha-pasada");
            return;
        }

        try {
            int idCita = Integer.parseInt(idCitaStr);
            Integer usuarioId = (Integer) sesion.getAttribute("usuarioId");
            boolean reprogramada = citaDAO.reprogramar(idCita, pacienteId,
                    usuarioId != null ? usuarioId : pacienteId, nuevaFecha, nuevaHora);
            if (reprogramada) {
                // Enviar correo de reprogramación (efecto secundario)
                try {
                    String correoPaciente = citaDAO.getCorreoPaciente(pacienteId);
                    if (correoPaciente != null) {
                        String asunto = "Reprogramación de Cita Médica - Posta Médica";
                        String cuerpo = String.format(
                                "<h2>Estimado/a paciente,</h2>" +
                                "<p>Su cita ha sido <strong>reprogramada</strong>.</p>" +
                                "<ul>" +
                                "<li><strong>Nueva fecha:</strong> %s</li>" +
                                "<li><strong>Nueva hora:</strong> %s</li>" +
                                "</ul>" +
                                "<p>Atentamente,<br/>La Administración de Posta Médica</p>",
                                nuevaFecha, nuevaHora);
                        new dao.NotificacionDAO().registrarYEnviar(idCita, "REPROGRAMACION_CITA",
                                "Cita reprogramada id=" + idCita, correoPaciente, asunto, cuerpo);
                    }
                } catch (Exception eMail) {
                    LoggerUtil.error("Error al enviar correo de reprogramación (no bloquea la cita)", eMail);
                }
                resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&exito=reprogramada");
            } else {
                resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=no-reprogramable");
            }
        } catch (IllegalStateException e) {
            resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=horario-ocupado");
        } catch (Exception e) {
            LoggerUtil.error("Error al reprogramar cita", e);
            resp.sendRedirect(req.getContextPath() + "/citas?accion=mis-citas&error=servidor");
        }
    }

    /** Procesa "Marcar como Atendida" (solo médicos) */
    private void procesarMarcarAtendida(HttpServletRequest req, HttpServletResponse resp,
                                         HttpSession sesion) throws IOException {
        String rol = (String) sesion.getAttribute("usuarioRol");
        if (!"MEDICO".equals(rol)) {
            resp.sendRedirect(req.getContextPath() + "/login?error=acceso");
            return;
        }

        // CORRECCIÓN: casteo seguro con guarda nula
        Integer medicoIdObj = (Integer) sesion.getAttribute("medicoId");
        if (medicoIdObj == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }
        int medicoId = medicoIdObj;
        String idCitaStr = req.getParameter("idCita");

        try {
            int idCita = Integer.parseInt(idCitaStr);
            boolean atendida = citaDAO.marcarAtendida(idCita, medicoId);
            if (atendida) {
                resp.sendRedirect(req.getContextPath() + "/citas?accion=agenda-medico&exito=atendida");
            } else {
                resp.sendRedirect(req.getContextPath() + "/citas?accion=agenda-medico&error=no-atendible");
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al marcar cita como atendida", e);
            resp.sendRedirect(req.getContextPath() + "/citas?accion=agenda-medico&error=servidor");
        }
    }

    /** Genera la agenda semanal de slots para el médico en sesión */
    private void procesarGenerarHorarios(HttpServletRequest req, HttpServletResponse resp,
                                         HttpSession sesion) throws IOException {
        String rol = (String) sesion.getAttribute("usuarioRol");
        if (!"MEDICO".equals(rol)) {
            resp.sendRedirect(req.getContextPath() + "/login?error=acceso");
            return;
        }

        Integer medicoIdObj = (Integer) sesion.getAttribute("medicoId");
        if (medicoIdObj == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }
        int medicoId = medicoIdObj;

        String fechaInicioStr = req.getParameter("fechaInicio");
        String horaInicioStr  = req.getParameter("horaInicio");
        String horaFinStr     = req.getParameter("horaFin");

        try {
            LocalDate fechaInicio = (fechaInicioStr != null && !fechaInicioStr.isBlank())
                    ? LocalDate.parse(fechaInicioStr) : LocalDate.now();
            LocalTime horaInicio = (horaInicioStr != null && !horaInicioStr.isBlank())
                    ? LocalTime.parse(horaInicioStr) : LocalTime.of(8, 0);
            LocalTime horaFin = (horaFinStr != null && !horaFinStr.isBlank())
                    ? LocalTime.parse(horaFinStr) : LocalTime.of(13, 0);

            new HorarioDAO().generarSemana(medicoId, fechaInicio, horaInicio, horaFin);
            resp.sendRedirect(req.getContextPath() + "/citas?accion=agenda-medico&exito=horarios-generados");
        } catch (Exception e) {
            LoggerUtil.error("Error al generar horarios del médico", e);
            resp.sendRedirect(req.getContextPath() + "/citas?accion=agenda-medico&error=servidor");
        }
    }
}
