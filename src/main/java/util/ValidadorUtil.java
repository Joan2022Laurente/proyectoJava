package util;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.regex.Pattern;
import util.LoggerUtil;

/**
 * PRINCIPIO: S (Single Responsibility) — Solo realiza validaciones de datos de entrada.
 * PRINCIPIO: O (Open/Closed) — Cada método es independiente y extensible sin modificar
 *            los existentes; agregar nuevas validaciones no rompe las anteriores.
 *
 * Utilidad de validación que usa Apache Commons Lang y Google Guava.
 */
public class ValidadorUtil {

    // -------------------------------------------------------
    // Constantes de validación
    // -------------------------------------------------------

    /** Regex para validar correo electrónico */
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Regex para validar DNI peruano: exactamente 8 dígitos numéricos */
    private static final Pattern PATRON_DNI =
            Pattern.compile("^\\d{8}$");

    /** Regex para validar teléfono peruano: 9 dígitos, empieza con 9 */
    private static final Pattern PATRON_TELEFONO =
            Pattern.compile("^9\\d{8}$");

    /** Regex para validar el código de colegiatura (CMP): 4 a 10 caracteres alfanuméricos */
    private static final Pattern PATRON_COLEGIATURA =
            Pattern.compile("^[0-9A-Za-z]{4,10}$");

    /** Regex para validar contraseña: mínimo 6 caracteres */
    private static final Pattern PATRON_CONTRASENA =
            Pattern.compile("^.{6,}$");

    /**
     * PRINCIPIO: Guava — ImmutableList para la lista de especialidades disponibles.
     * Se carga desde la tabla servicio (ya no está hardcodeada) y se cachea en memoria.
     * Use recargarEspecialidades() si necesita refrescar la lista tras cambios en la BD.
     */
    public static ImmutableList<String> ESPECIALIDADES_DISPONIBLES = cargarEspecialidadesDesdeBD();

    /** Recarga la lista de especialidades desde la base de datos. */
    public static void recargarEspecialidades() {
        ESPECIALIDADES_DISPONIBLES = cargarEspecialidadesDesdeBD();
    }

    /** Carga los nombres de servicios activos desde ServicioDAO. */
    private static ImmutableList<String> cargarEspecialidadesDesdeBD() {
        try {
            return ImmutableList.copyOf(new dao.ServicioDAO().listarNombres());
        } catch (RuntimeException e) {
            // Si la BD no está disponible, retorna lista vacía para no romper el arranque.
            LoggerUtil.error("ValidadorUtil: no se pudieron cargar especialidades desde la BD", e);
            return ImmutableList.of();
        }
    }

    /** Lista inmutable de modalidades de atención */
    public static final ImmutableList<String> TIPOS_CITA = ImmutableList.of(
            "PRESENCIAL",
            "VIRTUAL",
            "DOMICILIO"
    );

    /** Lista inmutable de estados de cita */
    public static final ImmutableList<String> ESTADOS_CITA = ImmutableList.of(
            "CONFIRMADA",
            "CANCELADA",
            "ATENDIDA",
            "REPROGRAMADA"
    );

    // Constructor privado: clase de utilidad estática
    private ValidadorUtil() {}

    // -------------------------------------------------------
    // Validaciones principales — usan Apache Commons Lang
    // -------------------------------------------------------

    /**
     * Verifica que un valor no sea nulo, vacío ni solo espacios.
     * Usa Apache Commons Lang StringUtils.isNotBlank().
     * PRINCIPIO: Commons Lang — uso real en validaciones de formulario.
     */
    public static boolean noEstaVacio(String valor) {
        return StringUtils.isNotBlank(valor);
    }

    /**
     * Verifica que el correo electrónico tenga formato válido.
     * Usa Apache Commons Lang StringUtils para limpieza previa
     * y regex para validación del formato.
     */
    public static boolean esCorreoValido(String correo) {
        // PRINCIPIO: Commons Lang — StringUtils para trim seguro antes de validar
        if (StringUtils.isBlank(correo)) {
            return false;
        }
        // PRINCIPIO: Guava — Strings.isNullOrEmpty como verificación adicional
        if (Strings.isNullOrEmpty(correo.trim())) {
            return false;
        }
        return PATRON_CORREO.matcher(correo.trim()).matches();
    }

    /**
     * Verifica que el DNI peruano sea exactamente 8 dígitos numéricos.
     * Usa Apache Commons Lang StringUtils para la verificación inicial.
     */
    public static boolean esDniValido(String dni) {
        // PRINCIPIO: Commons Lang — StringUtils.isNumeric para verificar que sean solo números
        if (StringUtils.isBlank(dni)) {
            return false;
        }
        String dniLimpio = StringUtils.trim(dni);
        return StringUtils.isNumeric(dniLimpio) && PATRON_DNI.matcher(dniLimpio).matches();
    }

    /**
     * Verifica que la contraseña tenga al menos 6 caracteres.
     * Usa Apache Commons Lang StringUtils.
     */
    public static boolean esContrasenaValida(String contrasena) {
        if (StringUtils.isBlank(contrasena)) {
            return false;
        }
        return PATRON_CONTRASENA.matcher(contrasena).matches();
    }

    /**
     * Verifica que dos contraseñas coincidan.
     */
    public static boolean contrasenasCoinsciden(String contrasena, String confirmar) {
        if (StringUtils.isBlank(contrasena) || StringUtils.isBlank(confirmar)) {
            return false;
        }
        return StringUtils.equals(contrasena, confirmar);
    }

    /**
     * Verifica que el teléfono peruano sea válido (9 dígitos, empieza con 9).
     * El teléfono es opcional, pero si se provee debe ser válido.
     */
    public static boolean esTelefonoValido(String telefono) {
        // Si está vacío, es válido (campo opcional)
        if (StringUtils.isBlank(telefono)) {
            return true;
        }
        String tel = StringUtils.trim(telefono);
        return PATRON_TELEFONO.matcher(tel).matches();
    }

    /**
     * Verifica que la especialidad sea una de las permitidas en el sistema.
     * Usa la ImmutableList de Guava para la comparación.
     */
    public static boolean esEspecialidadValida(String especialidad) {
        if (StringUtils.isBlank(especialidad)) {
            return false;
        }
        return ESPECIALIDADES_DISPONIBLES.contains(especialidad.trim());
    }

    /**
     * Verifica que el código de colegiatura (CMP) tenga un formato válido:
     * no vacío, sin espacios ni caracteres extraños, entre 4 y 10 caracteres alfanuméricos.
     */
    public static boolean esColegiaturaValida(String colegiatura) {
        if (StringUtils.isBlank(colegiatura)) {
            return false;
        }
        String limpio = StringUtils.trim(colegiatura);
        // Rechaza cualquier espacio o carácter no alfanumérico
        if (limpio.contains(" ")) {
            return false;
        }
        return PATRON_COLEGIATURA.matcher(limpio).matches();
    }

    /**
     * Verifica que el tipo de cita sea uno de los permitidos.
     */
    public static boolean esTipoCitaValido(String tipo) {
        if (StringUtils.isBlank(tipo)) {
            return false;
        }
        return TIPOS_CITA.contains(tipo.trim().toUpperCase());
    }

    /**
     * Trunca un texto a la longitud máxima especificada.
     * Usa Apache Commons Lang StringUtils.abbreviate().
     */
    public static String truncar(String texto, int maxLength) {
        if (StringUtils.isBlank(texto)) {
            return "";
        }
        return StringUtils.abbreviate(texto, maxLength);
    }

    /**
     * Capitaliza las palabras del nombre para formato estético.
     * Usa Apache Commons Lang WordUtils.
     */
    public static String capitalizarNombre(String nombre) {
        if (StringUtils.isBlank(nombre)) {
            return "";
        }
        // Capitaliza primera letra de cada palabra
        return org.apache.commons.lang3.text.WordUtils.capitalizeFully(nombre.trim());
    }

    /**
     * Devuelve la lista de especialidades disponibles.
     * PRINCIPIO: Guava — retorna ImmutableList (inmutable, thread-safe).
     */
    public static List<String> getEspecialidades() {
        return ESPECIALIDADES_DISPONIBLES;
    }
}
