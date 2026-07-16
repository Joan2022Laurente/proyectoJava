package controller;

import util.LoggerUtil;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;

/**
 * PRINCIPIO: S (Single Responsibility) — Solo aplica la codificación UTF-8
 *            a todas las peticiones y respuestas de la aplicación.
 *
 * Filtro de codificación UTF-8 para todas las peticiones HTTP.
 * Se registra en web.xml con url-pattern "/*".
 */
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        String enc = filterConfig.getInitParameter("encoding");
        if (enc != null && !enc.isBlank()) {
            this.encoding = enc;
        }
        LoggerUtil.info("EncodingFilter inicializado — encoding: " + this.encoding);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding(encoding);
        response.setCharacterEncoding(encoding);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // nada que limpiar
    }
}
