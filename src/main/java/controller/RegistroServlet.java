package controller;

import dao.MedicoDAO;
import dao.UsuarioDAO;
import model.Paciente;
import model.Usuario;
import util.LoggerUtil;
import util.ValidadorUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/**
 * PRINCIPIO: MVC — Controller
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona el registro de nuevos pacientes.
 * PRINCIPIO: D (Dependency Inversion) — DAOs inicializados en init().
 *
 * GET  → muestra registro.jsp
 * POST → valida, crea usuario + paciente, redirige a login
 */
@WebServlet(name = "RegistroServlet", urlPatterns = {"/registro"})
public class RegistroServlet extends HttpServlet {

    // PRINCIPIO: D — DAOs como atributos inicializados en init()
    private UsuarioDAO usuarioDAO;
    private MedicoDAO  medicoDAO;

    @Override
    public void init() throws ServletException {
        usuarioDAO = new UsuarioDAO();
        medicoDAO  = new MedicoDAO();
        LoggerUtil.info("RegistroServlet inicializado");
    }

    /** GET: muestra el formulario de registro */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/registro.jsp").forward(req, resp);
    }

    /** POST: procesa el registro de un nuevo paciente */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // Leer parámetros del formulario
        String correo     = req.getParameter("correo");
        String contrasena = req.getParameter("contrasena");
        String confirmar  = req.getParameter("confirmarContrasena");
        String nombre     = req.getParameter("nombre");
        String apellido   = req.getParameter("apellido");
        String dni        = req.getParameter("dni");
        String telefono   = req.getParameter("telefono");
        String fechaNac   = req.getParameter("fechaNacimiento");
        String sexo       = req.getParameter("sexo");

        // -------------------------------------------------------
        // Validaciones — PRINCIPIO: MVC (validaciones en controller, no en JSP)
        // -------------------------------------------------------
        if (!ValidadorUtil.esCorreoValido(correo)) {
            reenviarConError(req, resp, "El correo electrónico no tiene un formato válido.");
            return;
        }
        if (!ValidadorUtil.esContrasenaValida(contrasena)) {
            reenviarConError(req, resp, "La contraseña debe tener al menos 6 caracteres.");
            return;
        }
        if (!ValidadorUtil.contrasenasCoinsciden(contrasena, confirmar)) {
            reenviarConError(req, resp, "Las contraseñas no coinciden.");
            return;
        }
        if (!ValidadorUtil.noEstaVacio(nombre)) {
            reenviarConError(req, resp, "El nombre es obligatorio.");
            return;
        }
        if (!ValidadorUtil.noEstaVacio(apellido)) {
            reenviarConError(req, resp, "El apellido es obligatorio.");
            return;
        }
        if (!ValidadorUtil.esDniValido(dni)) {
            reenviarConError(req, resp, "El DNI debe tener exactamente 8 dígitos numéricos.");
            return;
        }
        // Teléfono: obligatorio (telefono NOT NULL en tabla paciente)
        if (!ValidadorUtil.noEstaVacio(telefono)) {
            reenviarConError(req, resp, "El teléfono celular es obligatorio.");
            return;
        }
        if (!ValidadorUtil.esTelefonoValido(telefono)) {
            reenviarConError(req, resp, "El teléfono debe tener 9 dígitos y empezar con 9.");
            return;
        }
        // Fecha de nacimiento: obligatoria (fecha_nacimiento NOT NULL en tabla paciente)
        if (fechaNac == null || fechaNac.isBlank()) {
            reenviarConError(req, resp, "La fecha de nacimiento es obligatoria.");
            return;
        }
        // Sexo: obligatorio (sexo NOT NULL en tabla paciente)
        if (sexo == null || sexo.isBlank()) {
            reenviarConError(req, resp, "El sexo es obligatorio.");
            return;
        }

        LocalDate fechaNacimiento;
        try {
            fechaNacimiento = LocalDate.parse(fechaNac);
        } catch (Exception ex) {
            reenviarConError(req, resp, "La fecha de nacimiento no tiene un formato válido.");
            return;
        }

        try {
            // Verificar duplicados — PRINCIPIO: DAO (no SQL en el Servlet)
            if (usuarioDAO.existeCorreo(correo)) {
                reenviarConError(req, resp, "El correo electrónico ya está registrado.");
                return;
            }
            if (medicoDAO.existeDni(dni)) {
                reenviarConError(req, resp, "El DNI ya está registrado en el sistema.");
                return;
            }

            // Construir objetos de dominio
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setNombre(ValidadorUtil.capitalizarNombre(nombre));
            nuevoUsuario.setApellido(ValidadorUtil.capitalizarNombre(apellido));
            nuevoUsuario.setCorreo(correo.trim().toLowerCase());
            nuevoUsuario.setContrasena(contrasena); // el DAO hashea internamente

            Paciente paciente = new Paciente();
            paciente.setDni(dni.trim());
            paciente.setTelefono(telefono.trim());
            paciente.setFechaNacimiento(fechaNacimiento);
            paciente.setSexo(sexo.trim());

            // Registro atómico: usuario + paciente en UNA transacción
            // Si falla el INSERT de paciente, se hace rollback del usuario también.
            medicoDAO.registrarUsuarioYPaciente(nuevoUsuario, paciente);

            LoggerUtil.info("Registro exitoso — correo: " + correo + ", DNI: " + dni);

            // Correo de bienvenida (efecto secundario — no bloquea el registro si falla)
            // idCita = 0 → NotificacionDAO lo convierte en NULL (sin cita asociada)
            try {
                String asunto = "¡Bienvenido a Posta Médica!";
                String cuerpo = String.format(
                        "<h2>Estimado/a %s %s,</h2>" +
                        "<p>Su cuenta en el sistema de <strong>Posta Médica</strong> " +
                        "ha sido creada exitosamente.</p>" +
                        "<p>Ya puede iniciar sesión para agendar sus citas médicas.</p>" +
                        "<p>Atentamente,<br/>La Administración de Posta Médica</p>",
                        ValidadorUtil.capitalizarNombre(nombre),
                        ValidadorUtil.capitalizarNombre(apellido));
                new dao.NotificacionDAO().registrarYEnviar(0, "BIENVENIDA",
                        "Registro de paciente: " + correo.trim().toLowerCase(),
                        correo.trim().toLowerCase(), asunto, cuerpo);
            } catch (Exception eMail) {
                LoggerUtil.error("Error al enviar correo de bienvenida (no bloquea el registro)", eMail);
            }

            // Redirigir a login con mensaje de éxito
            resp.sendRedirect(req.getContextPath() + "/login?mensaje=registro-exitoso");

        } catch (Exception e) {
            LoggerUtil.error("Error en RegistroServlet.doPost()", e);
            reenviarConError(req, resp, "Error interno del servidor. Intente más tarde.");
        }
    }

    /** Reenvía al formulario de registro preservando los datos y mostrando el error */
    private void reenviarConError(HttpServletRequest req, HttpServletResponse resp, String mensaje)
            throws ServletException, IOException {
        req.setAttribute("errorMensaje", mensaje);
        req.getRequestDispatcher("/registro.jsp").forward(req, resp);
    }
}
