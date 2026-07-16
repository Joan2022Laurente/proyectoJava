package util;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * PRINCIPIO: S (Single Responsibility) — Solo se encarga de enviar correos electrónicos.
 * PRINCIPIO: MVC — Utilidad transversal; no pertenece a ninguna capa específica.
 *
 * Utilidad para enviar correos electrónicos de notificación mediante SMTP (Gmail).
 * El envío es síncrono y falla de forma elegante: si no hay conectividad SMTP,
 * se registra el error en los logs y se devuelve false, sin interrumpir el flujo principal.
 */
public class EmailUtil {

    private static final String CONFIG = "mail.properties";
    private static Properties propsCache;

    /** Carga (una sola vez) la configuración SMTP desde mail.properties */
    private static Properties cargarConfiguracion() {
        if (propsCache != null) return propsCache;
        Properties p = new Properties();
        try (InputStream is = EmailUtil.class.getClassLoader().getResourceAsStream(CONFIG)) {
            if (is == null) {
                LoggerUtil.error("No se encontró el archivo de configuración: " + CONFIG, null);
                return p;
            }
            p.load(is);
        } catch (IOException e) {
            LoggerUtil.error("Error al leer " + CONFIG, e);
        }
        propsCache = p;
        return p;
    }

    /**
     * Envía un correo electrónico en formato HTML.
     *
     * @param destino   correo del destinatario
     * @param asunto    asunto del mensaje
     * @param cuerpoHtml contenido HTML del mensaje
     * @return true si se envió correctamente, false en caso contrario
     */
    public static boolean enviarCorreo(String destino, String asunto, String cuerpoHtml) {
        if (destino == null || destino.isBlank()) {
            LoggerUtil.error("EmailUtil.enviarCorreo: destinatario vacío", null);
            return false;
        }

        Properties config = cargarConfiguracion();
        final String usuario  = config.getProperty("mail.usuario", "");
        final String password = config.getProperty("mail.password", "");
        String host = config.getProperty("mail.smtp.host", "smtp.gmail.com");
        String port = config.getProperty("mail.smtp.port", "587");

        Properties mailProps = new Properties();
        mailProps.put("mail.smtp.host", host);
        mailProps.put("mail.smtp.port", port);
        mailProps.put("mail.smtp.auth", config.getProperty("mail.smtp.auth", "true"));
        mailProps.put("mail.smtp.starttls.enable", config.getProperty("mail.smtp.starttls.enable", "true"));
        mailProps.put("mail.smtp.starttls.required", config.getProperty("mail.smtp.starttls.required", "true"));

        Session session = Session.getInstance(mailProps, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(usuario, password);
            }
        });

        try {
            Message mensaje = new MimeMessage(session);
            mensaje.setFrom(new InternetAddress(usuario));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destino));
            mensaje.setSubject(asunto);
            mensaje.setContent(cuerpoHtml, "text/html; charset=UTF-8");

            Transport.send(mensaje);
            LoggerUtil.info("[EMAIL SENT] A: " + destino + " | Asunto: " + asunto);
            return true;
        } catch (MessagingException e) {
            LoggerUtil.error("EmailUtil.enviarCorreo: falló el envío a " + destino, e);
            return false;
        }
    }
}
