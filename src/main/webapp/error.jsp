<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ page isErrorPage="true" %>
<%
    // Determinar código y mensaje de error
    Integer statusCode  = (Integer) request.getAttribute("javax.servlet.error.status_code");
    String  errorMsg    = (String)  request.getAttribute("javax.servlet.error.message");
    String  requestUri  = (String)  request.getAttribute("javax.servlet.error.request_uri");
    Throwable throwable = (Throwable) request.getAttribute("javax.servlet.error.exception");

    if (statusCode  == null) statusCode  = 500;
    if (errorMsg    == null || errorMsg.isBlank()) {
        errorMsg = statusCode == 404
            ? "La página que busca no existe o ha sido movida."
            : "Ocurrió un error interno en el servidor. Por favor intente más tarde.";
    }
    if (requestUri == null) requestUri = "";

    String titulo = statusCode == 404 ? "Página no encontrada" : "Error del servidor";
    String iconoClass = statusCode == 404 ? "ph ph-magnifying-glass" : "ph ph-warning-octagon";
    String iconoColor = statusCode == 404 ? "var(--color-azul-cielo)" : "var(--color-error)";
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="description" content="Error <%= statusCode %> — Posta Médica Jesús Oropeza Chonta"/>
    <title>Error <%= statusCode %> — Posta Médica Jesús Oropeza Chonta</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/styles.css"/>
    <!-- Phosphor Icons -->
    <script src="https://unpkg.com/@phosphor-icons/web"></script>
    <!-- Theme Toggle Script -->
    <script src="<%= request.getContextPath() %>/js/theme.js" defer></script>
</head>
<body>
<div class="error-page" style="position: relative;">
    <button id="theme-toggle" class="btn btn-secondary btn-sm" aria-label="Cambiar tema" style="position: absolute; top: 1rem; right: 1rem; padding: 0.5rem; border-radius: 50%;">
        <i class="ph ph-moon" style="font-size: 1.2rem;"></i>
    </button>
    <div class="auth-card" style="max-width:450px; text-align:center;">
        <div class="error-code"><%= statusCode %></div>
        <div style="font-size:3rem; margin:0.5rem 0; color: <%= iconoColor %>;"><i class="<%= iconoClass %>"></i></div>

        <h2><%= titulo %></h2>
        <p style="margin-bottom:0.5rem;"><%= errorMsg %></p>

        <% if (!requestUri.isBlank()) { %>
            <p style="font-size:0.78rem; color:var(--theme-text-muted); margin-bottom:1.5rem;">
                Ruta: <code style="background:var(--theme-bg-alt); padding:0.1rem 0.4rem;
                                   border-radius:3px; font-size:0.75rem; color:var(--theme-text);"><%= requestUri %></code>
            </p>
        <% } %>

        <div class="d-flex gap-2" style="justify-content:center; flex-wrap:wrap;">
            <a href="javascript:history.back()" class="btn btn-secondary" id="btn-volver">
                <i class="ph ph-arrow-left"></i> Volver atrás
            </a>
            <a href="<%= request.getContextPath() %>/login" class="btn btn-primary" id="btn-inicio">
                <i class="ph ph-house-line"></i> Ir al inicio
            </a>
        </div>

        <% if (statusCode == 500 && throwable != null && application.getServerInfo() != null) { %>
        <details style="margin-top:2rem; text-align:left; background:var(--theme-bg-alt);
                        padding:1rem; border-radius:var(--radius); font-size:0.78rem;">
            <summary style="cursor:pointer; font-weight:600; color:var(--theme-text-muted);">
                Detalle técnico (solo para desarrollo)
            </summary>
            <pre style="margin-top:0.75rem; overflow:auto; color:var(--color-error); font-size:0.72rem;">
<%= throwable.getClass().getName() %>: <%= throwable.getMessage() %>
            </pre>
        </details>
        <% } %>

        <p style="margin-top:2rem; font-size:0.78rem; color:var(--theme-text-muted);">
            Posta Médica Jesús Oropeza Chonta — Puente Piedra, Lima, Perú
        </p>
    </div>
</div>
</body>
</html>
