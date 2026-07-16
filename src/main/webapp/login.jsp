<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="description" content="Inicia sesión en el Sistema de Agendamiento de Citas Médicas de la Posta Médica Jesús Oropeza Chonta"/>
    <title>Iniciar Sesión — Posta Médica Jesús Oropeza Chonta</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/styles.css"/>
    <!-- Phosphor Icons -->
    <script src="https://unpkg.com/@phosphor-icons/web"></script>
    <!-- Theme Toggle Script -->
    <script src="<%= request.getContextPath() %>/js/theme.js"></script>
    <script>
        (function() {
            var t = localStorage.getItem('theme');
            if (t === 'dark') document.documentElement.setAttribute('data-theme','dark');
        })();
    </script>
</head>
<body>
<div class="auth-page">
    <button id="theme-toggle" class="btn btn-secondary btn-sm" aria-label="Cambiar tema" style="position: absolute; top: 1rem; right: 1rem; padding: 0.5rem; border-radius: 50%;">
        <i class="ph ph-moon" style="font-size: 1.2rem;"></i>
    </button>
    <div class="auth-card">

        <!-- Logo / Encabezado -->
        <div class="auth-logo">
            <span class="logo-icon"><i class="ph ph-hospital" style="color:var(--color-azul-cielo);"></i></span>
            <h1>Jesús Oropeza Chonta</h1>
            <p>Posta Médica — Puente Piedra, Lima</p>
        </div>

        <%-- Mensajes de estado --%>
        <%
            String error   = request.getParameter("error");
            String mensaje = request.getParameter("mensaje");
        %>

        <% if ("credenciales".equals(error)) { %>
            <div class="alert alert-error" role="alert">
                <i class="ph ph-warning"></i> Correo o contraseña incorrectos. Verifique e intente nuevamente.
            </div>
        <% } else if ("sesion".equals(error)) { %>
            <div class="alert alert-warn" role="alert">
                <i class="ph ph-timer"></i> Su sesión ha expirado. Por favor inicie sesión nuevamente.
            </div>
        <% } else if ("acceso".equals(error)) { %>
            <div class="alert alert-error" role="alert">
                <i class="ph ph-prohibit"></i> No tiene permisos para acceder a esa sección.
            </div>
        <% } else if ("servidor".equals(error)) { %>
            <div class="alert alert-error" role="alert">
                <i class="ph ph-x-circle"></i> Error interno del servidor. Intente más tarde.
            </div>
        <% } else if ("registro-exitoso".equals(mensaje)) { %>
            <div class="alert alert-success" role="alert">
                <i class="ph ph-check-circle"></i> Cuenta creada exitosamente. Ahora puede iniciar sesión.
            </div>
        <% } else if ("sesion-cerrada".equals(mensaje)) { %>
            <div class="alert alert-info" role="alert">
                <i class="ph ph-hand-waving"></i> Ha cerrado sesión correctamente.
            </div>
        <% } %>

        <!-- Formulario de login -->
        <form id="form-login" action="<%= request.getContextPath() %>/login" method="post" novalidate>

            <div class="form-group">
                <label class="form-label" for="correo">Correo electrónico</label>
                <input
                    type="email"
                    id="correo"
                    name="correo"
                    class="form-control"
                    placeholder="usuario@ejemplo.com"
                    autocomplete="email"
                    required
                />
            </div>

            <div class="form-group">
                <label class="form-label" for="contrasena">Contraseña</label>
                <input
                    type="password"
                    id="contrasena"
                    name="contrasena"
                    class="form-control"
                    placeholder="••••••••"
                    autocomplete="current-password"
                    required
                />
            </div>

            <div class="mt-3">
                <button type="submit" id="btn-login" class="btn btn-primary btn-block">
                    Iniciar Sesión
                </button>
            </div>

        </form>

        <p class="text-center mt-2" style="font-size:0.88rem; color:var(--color-texto-suave);">
            ¿No tiene cuenta?
            <a href="<%= request.getContextPath() %>/registro" id="link-registro">Regístrese aquí</a>
        </p>

    </div>
</div>

<script>
    // Validación client-side inline (sin alert() nativo)
    const formLogin = document.getElementById('form-login');

    function mostrarError(inputId, mensaje) {
        const input = document.getElementById(inputId);
        input.style.borderColor = 'var(--color-error, #e53e3e)';
        let existing = input.parentNode.querySelector('.field-error-msg');
        if (!existing) {
            const msg = document.createElement('p');
            msg.className = 'field-error-msg';
            msg.style.cssText = 'color:var(--color-error,#e53e3e);font-size:0.78rem;margin-top:0.25rem;';
            msg.textContent = mensaje;
            input.parentNode.appendChild(msg);
        } else {
            existing.textContent = mensaje;
        }
    }

    function limpiarError(inputId) {
        const input = document.getElementById(inputId);
        input.style.borderColor = '';
        const msg = input.parentNode.querySelector('.field-error-msg');
        if (msg) msg.remove();
    }

    // Limpiar errores al escribir
    document.getElementById('correo').addEventListener('input', () => limpiarError('correo'));
    document.getElementById('contrasena').addEventListener('input', () => limpiarError('contrasena'));

    formLogin.addEventListener('submit', function(e) {
        let valido = true;
        const correo     = document.getElementById('correo').value.trim();
        const contrasena = document.getElementById('contrasena').value;
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (!correo) {
            mostrarError('correo', 'El correo electrónico es obligatorio.');
            valido = false;
        } else if (!emailRegex.test(correo)) {
            mostrarError('correo', 'Ingrese un correo electrónico válido.');
            valido = false;
        } else {
            limpiarError('correo');
        }

        if (!contrasena) {
            mostrarError('contrasena', 'La contraseña es obligatoria.');
            valido = false;
        } else {
            limpiarError('contrasena');
        }

        if (!valido) e.preventDefault();
    });
</script>
</body>
</html>
