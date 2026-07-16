<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ page session="false" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="description" content="Cree su cuenta de paciente en la Posta Médica Jesús Oropeza Chonta"/>
    <title>Registro de Paciente — Posta Médica Jesús Oropeza Chonta</title>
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
    <div class="auth-card auth-card--wide">

        <!-- Logo / Encabezado -->
        <div class="auth-logo">
            <span class="logo-icon"><i class="ph ph-hospital" style="color:var(--color-azul-cielo);"></i></span>
            <h1>Crear Cuenta de Paciente</h1>
            <p>Posta Médica Jesús Oropeza Chonta — Puente Piedra</p>
        </div>

        <%-- Mensaje de error del servidor --%>
        <%
            String errorMensaje = (String) request.getAttribute("errorMensaje");
        %>
        <% if (errorMensaje != null && !errorMensaje.isBlank()) { %>
            <div class="alert alert-error" role="alert"><i class="ph ph-warning"></i> <%= errorMensaje %></div>
        <% } %>

        <!-- Formulario de registro en dos columnas -->
        <form id="form-registro" action="<%= request.getContextPath() %>/registro" method="post" novalidate>

            <!-- Sección 1: Datos de cuenta -->
            <h3 style="color:var(--theme-header); margin-bottom:1rem; font-size:0.95rem;
                        text-transform:uppercase; letter-spacing:0.05em; border-bottom:2px solid var(--theme-border);
                        padding-bottom:0.5rem; display: flex; align-items: center; gap: 0.5rem;">
                <i class="ph ph-shield"></i> Datos de Cuenta
            </h3>

            <div class="form-grid">
                <div class="form-group form-group-full">
                    <label class="form-label" for="correo">Correo electrónico *</label>
                    <input type="email" id="correo" name="correo" class="form-control"
                           placeholder="ejemplo@correo.com" required autocomplete="email"
                           value="<%= request.getParameter("correo") != null ? request.getParameter("correo") : "" %>"/>
                </div>

                <div class="form-group">
                    <label class="form-label" for="contrasena">Contraseña *</label>
                    <input type="password" id="contrasena" name="contrasena" class="form-control"
                           placeholder="Mínimo 6 caracteres" required autocomplete="new-password"/>
                    <small class="text-muted" style="font-size:0.75rem;">Mínimo 6 caracteres</small>
                </div>

                <div class="form-group">
                    <label class="form-label" for="confirmarContrasena">Confirmar contraseña *</label>
                    <input type="password" id="confirmarContrasena" name="confirmarContrasena"
                           class="form-control" placeholder="Repita su contraseña"
                           required autocomplete="new-password"/>
                </div>
            </div>

            <!-- Sección 2: Datos personales -->
            <h3 style="color:var(--theme-header); margin:1.5rem 0 1rem; font-size:0.95rem;
                        text-transform:uppercase; letter-spacing:0.05em; border-bottom:2px solid var(--theme-border);
                        padding-bottom:0.5rem; display: flex; align-items: center; gap: 0.5rem;">
                <i class="ph ph-user"></i> Datos Personales
            </h3>

            <div class="form-grid">
                <div class="form-group">
                    <label class="form-label" for="nombre">Nombre(s) *</label>
                    <input type="text" id="nombre" name="nombre" class="form-control"
                           placeholder="Juan Carlos" required
                           value="<%= request.getParameter("nombre") != null ? request.getParameter("nombre") : "" %>"/>
                </div>

                <div class="form-group">
                    <label class="form-label" for="apellido">Apellidos *</label>
                    <input type="text" id="apellido" name="apellido" class="form-control"
                           placeholder="Pérez López" required
                           value="<%= request.getParameter("apellido") != null ? request.getParameter("apellido") : "" %>"/>
                </div>

                <div class="form-group">
                    <label class="form-label" for="dni">DNI *</label>
                    <input type="text" id="dni" name="dni" class="form-control"
                           placeholder="12345678" required maxlength="8"
                           pattern="[0-9]{8}"
                           value="<%= request.getParameter("dni") != null ? request.getParameter("dni") : "" %>"/>
                    <small class="text-muted" style="font-size:0.75rem;">Exactamente 8 dígitos</small>
                </div>

                <div class="form-group">
                    <label class="form-label" for="telefono">Teléfono celular *</label>
                    <input type="tel" id="telefono" name="telefono" class="form-control"
                           placeholder="987654321" maxlength="9" required
                           value="<%= request.getParameter("telefono") != null ? request.getParameter("telefono") : "" %>"/>
                    <small class="text-muted" style="font-size:0.75rem;">9 dígitos, empieza con 9</small>
                </div>

                <div class="form-group">
                    <label class="form-label" for="fechaNacimiento">Fecha de nacimiento *</label>
                    <input type="date" id="fechaNacimiento" name="fechaNacimiento" class="form-control" required
                           value="<%= request.getParameter("fechaNacimiento") != null ? request.getParameter("fechaNacimiento") : "" %>"/>
                </div>
                
                <div class="form-group">
                    <label class="form-label" for="sexo">Sexo *</label>
                    <select id="sexo" name="sexo" class="form-control" required>
                        <option value="">— Seleccione —</option>
                        <option value="MASCULINO" <%= "MASCULINO".equals(request.getParameter("sexo")) ? "selected" : "" %>>Masculino</option>
                        <option value="FEMENINO" <%= "FEMENINO".equals(request.getParameter("sexo")) ? "selected" : "" %>>Femenino</option>
                        <option value="OTRO" <%= "OTRO".equals(request.getParameter("sexo")) ? "selected" : "" %>>Otro</option>
                    </select>
                </div>
            </div>

            <div class="mt-3 d-flex gap-2 flex-wrap">
                <button type="submit" id="btn-registrar" class="btn btn-primary" style="flex:1; min-width:160px;">
                    Crear mi cuenta
                </button>
                <a href="<%= request.getContextPath() %>/login" class="btn btn-secondary" id="link-volver-login"
                   style="flex:1; min-width:160px; text-align:center;">
                    Ya tengo cuenta
                </a>
            </div>

        </form>
    </div>
</div>

<script>
    // Validación client-side — PRINCIPIO: JSP solo presenta, JS solo valida UI
    document.getElementById('form-registro').addEventListener('submit', function(e) {
        const correo     = document.getElementById('correo').value.trim();
        const pass       = document.getElementById('contrasena').value;
        const confirmar  = document.getElementById('confirmarContrasena').value;
        const nombre     = document.getElementById('nombre').value.trim();
        const apellido   = document.getElementById('apellido').value.trim();
        const dni        = document.getElementById('dni').value.trim();
        const telefono   = document.getElementById('telefono').value.trim();
        const fechaNac   = document.getElementById('fechaNacimiento').value;
        const sexo       = document.getElementById('sexo').value;
        let errores = [];

        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(correo))        errores.push('El correo no tiene formato válido.');
        if (pass.length < 6)                  errores.push('La contraseña debe tener al menos 6 caracteres.');
        if (pass !== confirmar)               errores.push('Las contraseñas no coinciden.');
        if (!nombre)                          errores.push('El nombre es obligatorio.');
        if (!apellido)                        errores.push('El apellido es obligatorio.');
        if (!/^\d{8}$/.test(dni))            errores.push('El DNI debe tener exactamente 8 dígitos.');
        if (!/^\d{9}$/.test(telefono))       errores.push('El teléfono es obligatorio y debe tener 9 dígitos.');
        if (!fechaNac)                        errores.push('La fecha de nacimiento es obligatoria.');
        if (!sexo)                            errores.push('El sexo es obligatorio.');

        if (errores.length > 0) {
            e.preventDefault();
            alert('Por favor corrija los siguientes errores:\n\n• ' + errores.join('\n• '));
        }
    });

    // Solo permitir números en DNI y teléfono
    document.getElementById('dni').addEventListener('input', function() {
        this.value = this.value.replace(/\D/g, '').slice(0, 8);
    });
    document.getElementById('telefono').addEventListener('input', function() {
        this.value = this.value.replace(/\D/g, '').slice(0, 9);
    });
</script>
</body>
</html>
