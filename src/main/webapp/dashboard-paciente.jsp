<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ page import="java.util.List, model.Cita, java.time.LocalDate" %>
<%
    // CORRECCIÓN Seguridad: getSession(false) no crea sesión nueva ni lanza NPE
    HttpSession sesionPac = request.getSession(false);
    if (sesionPac == null || !"PACIENTE".equals(sesionPac.getAttribute("usuarioRol"))) {
        response.sendRedirect(request.getContextPath() + "/login?error=sesion");
        return;
    }
    String pacienteNombre = (String) sesionPac.getAttribute("pacienteNombre");
    if (pacienteNombre == null) pacienteNombre = "Paciente";
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="description" content="Panel del paciente — Sistema de Citas Médicas Posta Jesús Oropeza Chonta"/>
    <title>Mi Panel — Posta Médica Jesús Oropeza Chonta</title>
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
<div class="dashboard-layout">

    <!-- ====================================================
         SIDEBAR
         ==================================================== -->
    <aside class="sidebar" id="sidebar" role="navigation" aria-label="Menú de navegación">

        <div class="sidebar-brand">
            <div class="brand-icon"><i class="ph ph-hospital"></i></div>
            <h2>Jesús Oropeza Chonta</h2>
            <p>Sistema de Citas Médicas</p>
        </div>

        <div class="sidebar-user">
            <div class="avatar"><i class="ph ph-user"></i></div>
            <div class="user-info">
                <strong style="color:white; font-size:0.82rem;"><%= pacienteNombre %></strong>
                <span>Paciente</span>
            </div>
        </div>

        <nav class="sidebar-nav">
            <p class="nav-label">Menú principal</p>
 
            <a href="<%= request.getContextPath() %>/dashboard-paciente"
               class="nav-item active" id="nav-inicio">
                <i class="ph ph-house-line nav-icon"></i>
                Inicio
            </a>
 
            <a href="<%= request.getContextPath() %>/citas?accion=agendar"
               class="nav-item" id="nav-agendar">
                <i class="ph ph-calendar-plus nav-icon"></i>
                Agendar Cita
            </a>
 
            <a href="<%= request.getContextPath() %>/citas?accion=mis-citas"
               class="nav-item" id="nav-mis-citas">
                <i class="ph ph-calendar-blank nav-icon"></i>
                Mis Citas
            </a>
        </nav>

        <div class="sidebar-footer">
            <button id="theme-toggle" class="nav-item" aria-label="Cambiar tema" style="width: 100%; text-align: left; background: none; border: none; font-size: inherit; font-family: inherit; cursor: pointer; color: var(--sidebar-text);">
                <i class="ph ph-moon nav-icon"></i>
                <span class="theme-label">Modo Oscuro</span>
            </button>
            <a href="<%= request.getContextPath() %>/logout" class="nav-item" id="nav-logout">
                <i class="ph ph-sign-out nav-icon"></i>
                Cerrar Sesión
            </a>
        </div>
    </aside>

    <!-- Botón menú móvil -->
    <button class="menu-toggle" id="menu-toggle" aria-label="Abrir menú">☰</button>

    <!-- ====================================================
         CONTENIDO PRINCIPAL
         ==================================================== -->
    <main class="main-content" role="main">

        <%-- Mensajes de éxito/error pasados como parámetro URL --%>
        <%
            String exito = request.getParameter("exito");
            String error = request.getParameter("error");
        %>
        <% if ("cita-agendada".equals(exito)) { %>
            <div class="alert alert-success" role="alert"><i class="ph ph-check-circle"></i> ¡Cita agendada exitosamente!</div>
        <% } else if (error != null) { %>
            <div class="alert alert-error" role="alert"><i class="ph ph-warning"></i> <%= "servidor".equals(error) ? "Error interno. Intente más tarde." : "Operación no realizada." %></div>
        <% } %>

        <% Boolean alertaCanceladas = (Boolean) request.getAttribute("alertaCanceladas");
           if (alertaCanceladas != null && alertaCanceladas) { %>
            <div class="alert alert-error" role="alert" style="margin-bottom: 1rem; border-left: 4px solid #dc3545;">
                <i class="ph ph-warning-circle" style="font-size: 1.2rem; margin-right: 0.5rem;"></i>
                <strong>Aviso importante:</strong> Tienes una o más citas que fueron canceladas debido a que el médico asignado ya no se encuentra disponible. Por favor, revisa tus <a href="<%= request.getContextPath() %>/citas?accion=mis-citas" style="color: inherit; text-decoration: underline;">citas canceladas</a> y reagenda.
            </div>
        <% } %>

        <div class="page-header">
            <div>
                <h1>Bienvenido/a, <%= pacienteNombre.split(" ")[0] %></h1>
                <p class="text-muted">Panel de paciente — Posta Médica Jesús Oropeza Chonta</p>
            </div>
            <a href="<%= request.getContextPath() %>/citas?accion=agendar"
               class="btn btn-primary" id="btn-nueva-cita">
                + Nueva Cita
            </a>
        </div>

        <%-- Tarjetas de estadísticas: cargadas vía AJAX para no bloquear el render --%>
        <div class="stats-grid" id="stats-container">
            <div class="stat-card">
                <div class="stat-icon azul"><i class="ph ph-calendar"></i></div>
                <div class="stat-info">
                    <div class="stat-label">Total de Citas</div>
                    <div class="stat-valor" id="stat-total">—</div>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon verde"><i class="ph ph-check-circle"></i></div>
                <div class="stat-info">
                    <div class="stat-label">Confirmadas</div>
                    <div class="stat-valor" id="stat-confirmadas">—</div>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon naranja"><i class="ph ph-heartbeat"></i></div>
                <div class="stat-info">
                    <div class="stat-label">Atendidas</div>
                    <div class="stat-valor" id="stat-atendidas">—</div>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon rojo"><i class="ph ph-x-circle"></i></div>
                <div class="stat-info">
                    <div class="stat-label">Canceladas</div>
                    <div class="stat-valor" id="stat-canceladas">—</div>
                </div>
            </div>
        </div>

        <%-- Accesos rápidos --%>
        <div class="card">
            <div class="card-header">
                <h3 style="display: flex; align-items: center; gap: 0.5rem;"><i class="ph ph-lightning"></i> Accesos Rápidos</h3>
            </div>
            <div class="card-body">
                <div class="d-flex gap-2 flex-wrap">
                    <a href="<%= request.getContextPath() %>/citas?accion=agendar"
                       class="btn btn-primary" id="btn-agendar-quick">
                        <i class="ph ph-calendar-plus"></i> Agendar nueva cita
                    </a>
                    <a href="<%= request.getContextPath() %>/citas?accion=mis-citas"
                       class="btn btn-secondary" id="btn-ver-citas">
                        <i class="ph ph-list-bullets"></i> Ver mis citas
                    </a>
                    <a href="<%= request.getContextPath() %>/citas?accion=mis-citas&estado=CONFIRMADA"
                       class="btn btn-secondary" id="btn-confirmadas">
                        <i class="ph ph-check-square"></i> Solo confirmadas
                    </a>
                </div>
            </div>
        </div>

        <%-- Próxima cita destacada (cargada vía JS) --%>
        <div id="proxima-cita-container" style="margin-top:1.5rem; display:none;">
            <div class="next-appointment" id="proxima-cita">
                <div class="appt-icon"><i class="ph ph-calendar-blank"></i></div>
                <div>
                    <h4 id="pc-titulo">Próxima cita</h4>
                    <p id="pc-detalle"></p>
                </div>
                <div class="appt-badge" id="pc-tipo"></div>
            </div>
        </div>

    </main>
</div>

<script>
    // Menú móvil
    document.getElementById('menu-toggle').addEventListener('click', function() {
        document.getElementById('sidebar').classList.toggle('abierto');
    });

    // Cargar estadísticas del paciente desde mis-citas
    fetch('<%= request.getContextPath() %>/citas?accion=mis-citas', {
        headers: { 'X-Requested-With': 'XMLHttpRequest' }
    }).then(() => {
        // Llamada real a /citas para estadísticas (simplificado: cargamos la página de citas
        // y contamos desde el DOM; en producción usar endpoint JSON)
        document.getElementById('stat-total').textContent = '—';
    }).catch(() => {});

    // Cargar estadísticas del servidor
    window.addEventListener('DOMContentLoaded', function() {
        const url = '<%= request.getContextPath() %>/citas?accion=mis-citas';
        fetch(url)
            .then(r => r.text())
            .then(html => {
                const parser = new DOMParser();
                const doc    = parser.parseFromString(html, 'text/html');
                const filas  = doc.querySelectorAll('tbody tr');
                let total = 0, conf = 0, atend = 0, canc = 0;
                filas.forEach(fila => {
                    total++;
                    const badge = fila.querySelector('.badge');
                    if (badge) {
                        const txt = badge.textContent.trim();
                        if (txt === 'CONFIRMADA' || txt === 'REPROGRAMADA') conf++;
                        else if (txt === 'ATENDIDA')  atend++;
                        else if (txt === 'CANCELADA') canc++;
                    }
                });
                document.getElementById('stat-total').textContent       = total;
                document.getElementById('stat-confirmadas').textContent = conf;
                document.getElementById('stat-atendidas').textContent   = atend;
                document.getElementById('stat-canceladas').textContent  = canc;
            })
            .catch(() => {
                ['stat-total','stat-confirmadas','stat-atendidas','stat-canceladas']
                    .forEach(id => document.getElementById(id).textContent = '0');
            });
    });
</script>
</body>
</html>
