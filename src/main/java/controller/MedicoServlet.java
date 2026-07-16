package controller;

import dao.CitaDAO;
import dao.ColegiaturaDAO;
import dao.MedicoDAO;
import dao.ServicioDAO;
import model.Cita;
import model.Medico;
import model.Servicio;
import util.LoggerUtil;
import util.ValidadorUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * PRINCIPIO: MVC — Controller
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona las vistas y acciones del admin
 *            relacionadas con médicos y visualización de todas las citas.
 * PRINCIPIO: D (Dependency Inversion) — DAOs inicializados en init().
 *
 * Solo accesible con rol ADMIN.
 * URL: /admin?accion=[citas|medicos|registrar-medico]
 */
@WebServlet(name = "MedicoServlet", urlPatterns = {"/admin"})
public class MedicoServlet extends HttpServlet {

    // PRINCIPIO: D — DAOs como atributos inicializados en init()
    private CitaDAO       citaDAO;
    private MedicoDAO     medicoDAO;
    private ColegiaturaDAO colegiaturaDAO;
    private ServicioDAO   servicioDAO;

    @Override
    public void init() throws ServletException {
        citaDAO        = new CitaDAO();
        medicoDAO      = new MedicoDAO();
        colegiaturaDAO = new ColegiaturaDAO();
        servicioDAO    = new ServicioDAO();
        LoggerUtil.info("MedicoServlet (admin) inicializado");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // Verificar sesión y rol ADMIN
        HttpSession sesion = req.getSession(false);
        if (sesion == null || !"ADMIN".equals(sesion.getAttribute("usuarioRol"))) {
            LoggerUtil.accesoSinSesion(req.getRequestURI());
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }

        String accion = req.getParameter("accion");
        if (accion == null) accion = "citas";

        switch (accion) {
            case "citas"        -> mostrarTodasLasCitas(req, resp);
            case "medicos"      -> mostrarMedicos(req, resp);
            case "estadisticas" -> mostrarEstadisticas(req, resp);
            default -> resp.sendRedirect(req.getContextPath() + "/admin?accion=citas");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // Verificar sesión y rol ADMIN
        HttpSession sesion = req.getSession(false);
        if (sesion == null || !"ADMIN".equals(sesion.getAttribute("usuarioRol"))) {
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return;
        }

        String accion = req.getParameter("accion");
        if (accion == null) accion = "";

        switch (accion) {
            case "registrar-medico"        -> procesarRegistrarMedico(req, resp);
            case "toggle-disponibilidad"   -> procesarToggleDisponibilidad(req, resp);
            case "generar-horarios-masivo" -> procesarGenerarHorariosMasivo(req, resp);
            case "cancelar-cita-admin"     -> procesarCancelarCitaAdmin(req, resp, sesion);
            default -> resp.sendRedirect(req.getContextPath() + "/admin?accion=citas");
        }
    }

    // -------------------------------------------------------
    // GET handlers
    // -------------------------------------------------------

    /** Carga todas las citas con filtros opcionales para el dashboard admin */
    private void mostrarTodasLasCitas(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String filtroFecha  = req.getParameter("fecha");
        String filtroEstado = req.getParameter("estado");

        // Normalizar filtros vacíos
        if (filtroFecha  != null && filtroFecha.isBlank())  filtroFecha  = null;
        if (filtroEstado != null && filtroEstado.isBlank()) filtroEstado = null;

        List<Cita> citas = citaDAO.todasLasCitas(filtroFecha, filtroEstado);

        req.setAttribute("citas",        citas);
        req.setAttribute("filtroFecha",  filtroFecha);
        req.setAttribute("filtroEstado", filtroEstado);
        req.setAttribute("totalCitas",   citas.size());

        req.getRequestDispatcher("/dashboard-admin.jsp").forward(req, resp);
    }

    /** Carga la lista de médicos para gestión */
    private void mostrarMedicos(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Medico> medicos = medicoDAO.getTodosLosMedicos();
        List<Servicio> servicios = new ServicioDAO().listarActivos();
        // CORRECIÓN: inyectar atributos que el JSP usa para tab activo y para
        // evitar NPE en la sección de citas (siempre present en la misma vista)
        req.setAttribute("medicos",       medicos);
        req.setAttribute("servicios",     servicios);
        req.setAttribute("accionActual",  "medicos");
        req.setAttribute("citas",         new java.util.ArrayList<>());
        req.setAttribute("totalCitas",    0);
        req.getRequestDispatcher("/dashboard-admin.jsp").forward(req, resp);
    }

    /** Carga la vista de estadísticas */
    private void mostrarEstadisticas(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("accionActual",  "estadisticas");
        req.setAttribute("citas",         new java.util.ArrayList<>());
        req.setAttribute("medicos",       new java.util.ArrayList<>());
        req.setAttribute("totalCitas",    0);
        req.getRequestDispatcher("/dashboard-admin.jsp").forward(req, resp);
    }

    // -------------------------------------------------------
    // POST handlers
    // -------------------------------------------------------

    /** Registra un nuevo médico en el sistema */
    private void procesarRegistrarMedico(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String nombre       = req.getParameter("nombre");
        String apellido     = req.getParameter("apellido");
        String servicioIdStr = req.getParameter("servicioId");
        String colegiatura  = req.getParameter("colegiatura");
        String telefono     = req.getParameter("telefono");
        String correo       = req.getParameter("correo");
        String contrasena   = req.getParameter("contrasena");

        // Validación de campos obligatorios
        if (ValidadorUtil.noEstaVacio(nombre) == false || ValidadorUtil.noEstaVacio(apellido) == false
                || ValidadorUtil.noEstaVacio(servicioIdStr) == false
                || ValidadorUtil.noEstaVacio(colegiatura) == false
                || ValidadorUtil.noEstaVacio(correo) == false
                || ValidadorUtil.noEstaVacio(contrasena) == false) {
            reenviarFormularioMedico(req, resp, "Todos los campos son obligatorios.");
            return;
        }

        // Validar formato del código de colegiatura (CMP)
        if (!ValidadorUtil.esColegiaturaValida(colegiatura)) {
            reenviarFormularioMedico(req, resp,
                    "El n° de colegiatura debe tener entre 4 y 10 caracteres alfanuméricos, sin espacios.");
            return;
        }

        // Validar teléfono (9 dígitos, empieza con 9)
        if (telefono != null && !telefono.isBlank() && !ValidadorUtil.esTelefonoValido(telefono)) {
            reenviarFormularioMedico(req, resp, "El teléfono debe tener 9 dígitos y empezar con 9.");
            return;
        }

        try {
            int servicioId = Integer.parseInt(servicioIdStr.trim());

            // Validar duplicado de colegiatura en la base de datos
            if (colegiaturaDAO.existeCodigo(colegiatura)) {
                reenviarFormularioMedico(req, resp, "El n° de colegiatura ya está registrado en el sistema.");
                return;
            }

            Medico medico = new Medico();
            medico.setNombre(nombre.trim());
            medico.setApellido(apellido.trim());
            medico.setTelefono(telefono != null ? telefono.trim() : "");

            String hash = dao.UsuarioDAO.hashSHA256(contrasena);
            medicoDAO.registrarMedico(medico, correo.trim().toLowerCase(), hash,
                    colegiatura.trim(), servicioId);

            LoggerUtil.info("Admin registró nuevo médico: " + nombre + " " + apellido);
            resp.sendRedirect(req.getContextPath() + "/admin?accion=medicos&exito=medico-registrado");

        } catch (Exception e) {
            LoggerUtil.error("Error al registrar médico desde admin", e);
            resp.sendRedirect(req.getContextPath() + "/admin?accion=medicos&error=servidor");
        }
    }

    /** Reenvía al formulario de registro de médico preservando los datos y mostrando el error */
    private void reenviarFormularioMedico(HttpServletRequest req, HttpServletResponse resp, String mensaje)
            throws ServletException, IOException {
        req.setAttribute("errorMensaje", mensaje);
        // Preservar los valores ingresados para no obligar a reescribir todo
        req.setAttribute("medicoNombre",     req.getParameter("nombre"));
        req.setAttribute("medicoApellido",   req.getParameter("apellido"));
        req.setAttribute("medicoServicio",   req.getParameter("servicioId"));
        req.setAttribute("medicoColegiatura",req.getParameter("colegiatura"));
        req.setAttribute("medicoTelefono",   req.getParameter("telefono"));
        req.setAttribute("medicoCorreo",     req.getParameter("correo"));
        req.setAttribute("servicios", new ServicioDAO().listarActivos());
        req.setAttribute("accionActual", "medicos");
        req.setAttribute("citas", new java.util.ArrayList<>());
        req.setAttribute("totalCitas", 0);
        req.getRequestDispatcher("/dashboard-admin.jsp").forward(req, resp);
    }

    /** Activa o desactiva (estado) un médico */
    private void procesarToggleDisponibilidad(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String medicoIdStr   = req.getParameter("medicoId");
        String disponibleStr = req.getParameter("disponible");

        try {
            int     medicoId   = Integer.parseInt(medicoIdStr);
            boolean disponible = "true".equalsIgnoreCase(disponibleStr);
            medicoDAO.actualizarEstado(medicoId, disponible ? "ACTIVO" : "INACTIVO");

            if (!disponible) {
                // Si se deshabilita, cancelar citas pendientes y notificar
                List<String[]> notificaciones = citaDAO.cancelarYObtenerDatosNotificacion(medicoId);
                Medico medico = medicoDAO.getMedicoPorId(medicoId);
                String nombreMedico = "Dr. " + medico.getNombre() + " " + medico.getApellido();

                for (String[] data : notificaciones) {
                    String correoPaciente = data[0];
                    String nombrePaciente = data[1];
                    String fecha = data[2];
                    String hora = data[3];
                    String asunto = "Cancelación de Cita Médica - Posta Médica";
                    String cuerpo = String.format(
                            "<h2>Estimado/a %s,</h2>" +
                            "<p>Le informamos que su cita con el/la <strong>%s</strong> programada para el " +
                            "día <strong>%s</strong> a las <strong>%s</strong> ha sido cancelada debido a que " +
                            "el médico ya no se encuentra disponible.</p>" +
                            "<p>Por favor, ingrese al sistema para agendar una nueva cita.</p>" +
                            "<p>Atentamente,<br/>La Administración de Posta Médica</p>",
                            nombrePaciente, nombreMedico, fecha, hora);
                    new dao.NotificacionDAO().registrarYEnviar(-1, "CANCELACION_MEDICO",
                            "Cita cancelada por deshabilitación de " + nombreMedico, correoPaciente, asunto, cuerpo);
                }
            }

            resp.sendRedirect(req.getContextPath() + "/admin?accion=medicos&exito=disponibilidad-actualizada");
        } catch (Exception e) {
            LoggerUtil.error("Error al actualizar disponibilidad", e);
            resp.sendRedirect(req.getContextPath() + "/admin?accion=medicos&error=servidor");
        }
    }

    /** Genera horarios para todos los médicos del mes (botón del admin) */
    private void procesarGenerarHorariosMasivo(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        try {
            new dao.HorarioDAO().generarMesMasivo(java.time.LocalDate.now());
            resp.sendRedirect(req.getContextPath() + "/admin?accion=estadisticas&exito=horarios-generados");
        } catch (Exception e) {
            LoggerUtil.error("Error al generar horarios masivos", e);
            resp.sendRedirect(req.getContextPath() + "/admin?accion=estadisticas&error=servidor");
        }
    }

    /** Cancela una cita desde el panel ADMIN y envía correo de notificación con justificación */
    private void procesarCancelarCitaAdmin(HttpServletRequest req, HttpServletResponse resp,
                                            HttpSession sesion) throws IOException {
        String idCitaStr      = req.getParameter("idCita");
        String justificacion  = req.getParameter("justificacion");

        if (idCitaStr == null || idCitaStr.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/admin?accion=citas&error=datos-invalidos");
            return;
        }

        try {
            int idCita = Integer.parseInt(idCitaStr.trim());
            Integer idUsuarioAdmin = (Integer) sesion.getAttribute("usuarioId");
            if (idUsuarioAdmin == null) idUsuarioAdmin = 1;

            dao.CitaDAO citaDAO = new dao.CitaDAO();

            // Obtener datos de la cita ANTES de cancelar (para el correo)
            model.Cita cita = citaDAO.getCitaPorId(idCita);

            boolean cancelada = citaDAO.cancelarPorAdmin(idCita, idUsuarioAdmin,
                    justificacion != null ? justificacion.trim() : "");

            if (cancelada && cita != null) {
                // Obtener correo del paciente
                try {
                    String correoPaciente = citaDAO.getCorreoPaciente(cita.getPacienteId());
                    if (correoPaciente != null) {
                        String motivo = (justificacion != null && !justificacion.isBlank())
                                ? justificacion.trim() : "No se indicó un motivo específico.";
                        String asunto = "Cancelación de Cita Médica — Posta Médica";
                        String cuerpo = String.format(
                                "<h2>Estimado/a paciente,</h2>" +
                                "<p>Le informamos que su cita médica ha sido <strong>cancelada por la administración</strong>.</p>" +
                                "<ul>" +
                                "<li><strong>Médico:</strong> Dr(a). %s %s</li>" +
                                "<li><strong>Fecha:</strong> %s</li>" +
                                "<li><strong>Hora:</strong> %s</li>" +
                                "<li><strong>Especialidad:</strong> %s</li>" +
                                "</ul>" +
                                "<p><strong>Justificación:</strong> %s</p>" +
                                "<p>Lamentamos los inconvenientes ocasionados. Puede agendar una nueva cita en el sistema.</p>" +
                                "<p>Atentamente,<br/>La Administración de Posta Médica</p>",
                                cita.getNombreMedico(), cita.getApellidoMedico(),
                                cita.getFecha() != null ? cita.getFecha().toString() : "—",
                                cita.getHora()  != null ? cita.getHora().toString().substring(0, 5) : "—",
                                cita.getEspecialidad(),
                                motivo);
                        new dao.NotificacionDAO().registrarYEnviar(idCita, "CANCELACION_ADMIN",
                                "Cita cancelada por admin id=" + idCita, correoPaciente, asunto, cuerpo);
                    }
                } catch (Exception eMail) {
                    LoggerUtil.error("Error al enviar correo de cancelación admin (no bloquea)", eMail);
                }
                resp.sendRedirect(req.getContextPath() + "/admin?accion=citas&exito=cita-cancelada-admin");
            } else {
                resp.sendRedirect(req.getContextPath() + "/admin?accion=citas&error=no-cancelable");
            }
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin?accion=citas&error=datos-invalidos");
        } catch (Exception e) {
            LoggerUtil.error("Error al cancelar cita desde admin", e);
            resp.sendRedirect(req.getContextPath() + "/admin?accion=citas&error=servidor");
        }
    }
}
