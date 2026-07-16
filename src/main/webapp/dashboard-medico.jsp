<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ page import="java.util.List, model.Cita, java.time.LocalDate" %>
<%
    // CORRECCIÓN Seguridad: getSession(false) blindado contra NPE
    HttpSession sesionMed = request.getSession(false);
    if (sesionMed == null || !"MEDICO".equals(sesionMed.getAttribute("usuarioRol"))) {
        response.sendRedirect(request.getContextPath() + "/login?error=sesion");
        return;
    }
    String medicoNombre       = (String) sesionMed.getAttribute("medicoNombre");
    String medicoEspecialidad = (String) sesionMed.getAttribute("medicoEspecialidad");
    if (medicoNombre == null)       medicoNombre = "Médico";
    if (medicoEspecialidad == null) medicoEspecialidad = "";

    // PRINCIPIO: MVC — el Servlet preparó los datos vía forward; el JSP solo presenta
    List<Cita> citas          = (List<Cita>) request.getAttribute("citas");
    String fechaSeleccionada  = (String) request.getAttribute("fechaSeleccionada");
    String exito              = request.getParameter("exito");
    String error              = request.getParameter("error");

    if (citas == null) citas = new java.util.ArrayList<>();
    if (fechaSeleccionada == null) fechaSeleccionada = LocalDate.now().toString();

    // Contar citas por estado
    long citasConfirmadas = citas.stream().filter(c -> "CONFIRMADA".equals(c.getEstado()) || "REPROGRAMADA".equals(c.getEstado())).count();
    long citasAtendidas   = citas.stream().filter(c -> "ATENDIDA".equals(c.getEstado())).count();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="description" content="Agenda médica — Sistema de Citas Posta Jesús Oropeza Chonta"/>
    <title>Mi Agenda — <%= medicoNombre %></title>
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

    <!-- SIDEBAR -->
    <aside class="sidebar" id="sidebar">
        <div class="sidebar-brand">
            <div class="brand-icon"><i class="ph ph-hospital"></i></div>
            <h2>Jesús Oropeza Chonta</h2>
            <p>Sistema de Citas Médicas</p>
        </div>
        <div class="sidebar-user">
            <div class="avatar"><i class="ph ph-stethoscope"></i></div>
            <div class="user-info">
                <strong style="color:white;font-size:0.82rem;"><%= medicoNombre %></strong>
                <span style="font-size:0.7rem;"><%= medicoEspecialidad %></span>
            </div>
        </div>
        <nav class="sidebar-nav">
            <p class="nav-label">Menú médico</p>
            <a href="<%= request.getContextPath() %>/citas?accion=agenda-medico"
               class="nav-item active" id="nav-agenda">
                <i class="ph ph-calendar nav-icon"></i>
                Mi Agenda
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
    <button class="menu-toggle" id="menu-toggle">☰</button>

    <!-- CONTENIDO PRINCIPAL -->
    <main class="main-content">

        <div class="page-header">
            <div>
                <h1>Mi Agenda del Día</h1>
                <p class="text-muted"><%= medicoNombre %> — <%= medicoEspecialidad %></p>
            </div>
        </div>

        <%-- Mensajes --%>
        <% if ("atendida".equals(exito)) { %>
            <div class="alert alert-success"><i class="ph ph-check-circle"></i> Cita marcada como atendida correctamente.</div>
        <% } else if ("horarios-generados".equals(exito)) { %>
            <div class="alert alert-success"><i class="ph ph-check-circle"></i> Agenda semanal generada correctamente (lunes a sábado, domingos omitidos).</div>
        <% } else if (error != null) { %>
            <div class="alert alert-error"><i class="ph ph-warning"></i> No se pudo completar la operación.</div>
        <% } %>

        <!-- Resumen del horario del día (todos los slots: LIBRE y OCUPADO) -->
        <div class="card" style="margin-bottom:1.25rem;">
            <div class="card-header">
                <h3 style="display:flex; align-items:center; gap:0.5rem;">
                    <i class="ph ph-clock"></i> Horario del día — <%= fechaSeleccionada %>
                </h3>
                <span style="font-size:0.82rem; color:var(--color-texto-suave);">
                    Turnos asignados por el administrador
                </span>
            </div>
            <%
                Integer medicoIdSess = (Integer) sesionMed.getAttribute("medicoId");
                java.util.List<model.Horario> todosLosSlots = new java.util.ArrayList<>();
                if (medicoIdSess != null) {
                    try {
                        todosLosSlots = new dao.HorarioDAO().listarTodosSlotsDia(medicoIdSess, java.time.LocalDate.parse(fechaSeleccionada));
                    } catch (Exception ignored) {}
                }
            %>
            <% if (todosLosSlots.isEmpty()) { %>
                <div class="empty-state" style="padding:1.5rem;">
                    <div class="empty-icon"><i class="ph ph-calendar-blank" style="opacity:0.5;"></i></div>
                    <h3>Sin horario asignado</h3>
                    <p>El administrador aún no ha generado horarios para este día.<br/>Contacta al administrador del sistema.</p>
                </div>
            <% } else { %>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Hora inicio</th>
                                <th>Hora fin</th>
                                <th>Estado del turno</th>
                            </tr>
                        </thead>
                        <tbody>
                        <% for (model.Horario slot : todosLosSlots) {
                               String horaIni = slot.getHoraInicio() != null ? slot.getHoraInicio().toString().substring(0,5) : "--";
                               String horaFin2 = slot.getHoraFin()   != null ? slot.getHoraFin().toString().substring(0,5)   : "--";
                               String disp = slot.getDisponibilidad();
                               String badgeClass = "LIBRE".equals(disp) ? "badge-confirmada" : "badge-cancelada";
                               String icon = "LIBRE".equals(disp) ? "ph-check-circle" : "ph-x-circle";
                        %>
                            <tr>
                                <td><strong><%= horaIni %></strong></td>
                                <td><%= horaFin2 %></td>
                                <td>
                                    <span class="badge <%= badgeClass %>">
                                        <i class="ph <%= icon %>"></i> <%= disp %>
                                    </span>
                                </td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </div>

        <!-- Selector de fecha + estadísticas del día -->
        <div class="d-flex gap-2 flex-wrap align-center" style="margin-bottom:1.25rem;">
            <form method="get" action="<%= request.getContextPath() %>/citas"
                  id="form-fecha" style="display:flex; gap:0.75rem; align-items:flex-end;">
                <input type="hidden" name="accion" value="agenda-medico"/>
                <div class="form-group" style="margin-bottom:0;">
                    <label class="form-label" for="fecha-selector">Ver agenda del día</label>
                    <input type="date" id="fecha-selector" name="fecha"
                           value="<%= fechaSeleccionada %>"
                           class="form-control"
                           style="border:1px solid var(--theme-border); border-radius:var(--radius-sm); padding:0.4rem 0.75rem; background:var(--theme-bg); color:var(--theme-text);"/>
                </div>
                <button type="submit" class="btn btn-primary btn-sm" id="btn-buscar-fecha">Ver agenda</button>
            </form>

            <div class="d-flex gap-1" style="margin-left:auto;">
                <div style="background:var(--badge-confirmada-bg); color:var(--badge-confirmada-txt);
                            padding:0.4rem 0.85rem; border-radius:var(--radius-sm); font-size:0.82rem; font-weight:600;">
                    Pendientes: <%= citasConfirmadas %>
                </div>
                <div style="background:var(--badge-atendida-bg); color:var(--badge-atendida-txt);
                            padding:0.4rem 0.85rem; border-radius:var(--radius-sm); font-size:0.82rem; font-weight:600;">
                    Atendidas: <%= citasAtendidas %>
                </div>
            </div>
        </div>

        <!-- Tabla de agenda -->
        <div class="card">
            <div class="card-header">
                <h3 style="display: flex; align-items: center; gap: 0.5rem;"><i class="ph ph-calendar"></i> Agenda — <%= fechaSeleccionada %></h3>
                <span style="font-size:0.82rem; color:var(--color-texto-suave);">
                    Total: <%= citas.size() %> cita(s)
                </span>
            </div>

            <% if (citas.isEmpty()) { %>
                <div class="empty-state">
                    <div class="empty-icon"><i class="ph ph-check-circle" style="opacity: 0.5;"></i></div>
                    <h3>Sin citas para este día</h3>
                    <p>No hay citas programadas para el <%= fechaSeleccionada %>.</p>
                </div>
            <% } else { %>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Hora</th>
                                <th>Paciente</th>
                                <th>Especialidad</th>
                                <th>Modalidad</th>
                                <th>Observaciones</th>
                                <th>Estado</th>
                                <th>Acción</th>
                            </tr>
                        </thead>
                        <tbody>
                        <%
                            for (Cita c : citas) {
                                String horaStr = c.getHora() != null ? c.getHora().toString().substring(0, 5) : "—";
                                String iconClass = "VIRTUAL".equals(c.getTipo()) ? "ph ph-desktop" :
                                                  "DOMICILIO".equals(c.getTipo()) ? "ph ph-house" : "ph ph-hospital";
                                String obs = c.getObservaciones() != null ? c.getObservaciones() : "—";
                                if (obs.length() > 60) obs = obs.substring(0, 57) + "...";
                        %>
                            <tr>
                                <td>
                                    <strong style="font-size:1rem; color:var(--theme-header);">
                                        <%= horaStr %>
                                    </strong>
                                </td>
                                <td>
                                    <strong><%= c.getNombreCompletoPaciente().trim() %></strong>
                                </td>
                                <td><%= c.getEspecialidad() %></td>
                                <td><i class="<%= iconClass %>"></i> <%= c.getTipo() %></td>
                                <td style="font-size:0.82rem; color:var(--color-texto-suave);
                                           max-width:200px; white-space:normal;">
                                    <%= obs %>
                                </td>
                                <td>
                                    <span class="badge badge-<%= c.getEstado().toLowerCase() %>">
                                        <%= c.getEstado() %>
                                    </span>
                                </td>
                                <td>
                                    <% if ("CONFIRMADA".equals(c.getEstado()) || "REPROGRAMADA".equals(c.getEstado())) { %>
                                        <form method="post" action="<%= request.getContextPath() %>/citas"
                                              style="display:inline;"
                                              onsubmit="return confirm('¿Marcar esta cita como ATENDIDA?')">
                                            <input type="hidden" name="accion"  value="atender"/>
                                            <input type="hidden" name="idCita" value="<%= c.getId() %>"/>
                                            <button type="submit" class="btn btn-sm btn-success"
                                                     id="btn-atender-<%= c.getId() %>">
                                                <i class="ph ph-check"></i> Atendida
                                            </button>
                                        </form>
                                        <% if ("VIRTUAL".equals(c.getTipo()) && c.getEnlaceMeet() != null) { %>
                                            <a href="<%= c.getEnlaceMeet() %>"
                                               target="_blank" class="btn btn-sm btn-primary" title="Unirse a la videollamada" style="display:inline-flex; align-items:center; gap:4px; margin-left:4px; background-color:#10b981; border-color:#10b981; color:white;">
                                                <i class="ph ph-video-camera"></i> Unirse
                                            </a>
                                        <% } %>
                                    <% } else { %>
                                        <span style="font-size:0.8rem; color:var(--color-texto-suave);">
                                            Sin acciones
                                        </span>
                                    <% } %>
                                </td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </div>
    </main>
</div>

<script>
    document.getElementById('menu-toggle').addEventListener('click', function() {
        document.getElementById('sidebar').classList.toggle('abierto');
    });
</script>
</body>
</html>
