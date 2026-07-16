<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ page import="java.util.List, model.Cita" %>
<%
    // Seguridad: verificar sesión PACIENTE
    if (session == null || !"PACIENTE".equals(session.getAttribute("usuarioRol"))) {
        response.sendRedirect(request.getContextPath() + "/login?error=sesion");
        return;
    }
    String pacienteNombre = (String) session.getAttribute("pacienteNombre");
    if (pacienteNombre == null) pacienteNombre = "Paciente";

    // PRINCIPIO: MVC — el Servlet preparó la lista; el JSP solo presenta
    List<Cita> citas        = (List<Cita>) request.getAttribute("citas");
    String filtroEstado     = (String) request.getAttribute("filtroEstado");
    String exito            = request.getParameter("exito");
    String error            = request.getParameter("error");

    if (citas == null) citas = new java.util.ArrayList<>();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="description" content="Historial de citas médicas del paciente"/>
    <title>Mis Citas — Posta Médica Jesús Oropeza Chonta</title>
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
            <div class="avatar"><i class="ph ph-user"></i></div>
            <div class="user-info">
                <strong style="color:white;font-size:0.82rem;"><%= pacienteNombre %></strong>
                <span>Paciente</span>
            </div>
        </div>
        <nav class="sidebar-nav">
            <p class="nav-label">Menú principal</p>
            <a href="<%= request.getContextPath() %>/dashboard-paciente" class="nav-item" id="nav-inicio">
                <i class="ph ph-house-line nav-icon"></i>
                Inicio
            </a>
            <a href="<%= request.getContextPath() %>/citas?accion=agendar" class="nav-item" id="nav-agendar">
                <i class="ph ph-calendar-plus nav-icon"></i>
                Agendar Cita
            </a>
            <a href="<%= request.getContextPath() %>/citas?accion=mis-citas" class="nav-item active" id="nav-mis-citas">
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
    <button class="menu-toggle" id="menu-toggle">☰</button>

    <!-- CONTENIDO PRINCIPAL -->
    <main class="main-content">

        <div class="page-header">
            <div>
                <h1>Mis Citas</h1>
                <p class="text-muted">Historial completo de sus citas médicas</p>
            </div>
            <a href="<%= request.getContextPath() %>/citas?accion=agendar" class="btn btn-primary" id="btn-nueva-cita">
                + Nueva Cita
            </a>
        </div>

        <%-- Mensajes de operación --%>
        <% if ("cita-agendada".equals(exito)) { %>
            <div class="alert alert-success"><i class="ph ph-check-circle"></i> ¡Cita agendada exitosamente!</div>
        <% } else if ("cita-cancelada".equals(exito)) { %>
            <div class="alert alert-info"><i class="ph ph-info"></i> Cita cancelada correctamente.</div>
        <% } else if ("reprogramada".equals(exito)) { %>
            <div class="alert alert-success"><i class="ph ph-check-circle"></i> Cita reprogramada exitosamente.</div>
        <% } else if ("horario-ocupado".equals(error)) { %>
            <div class="alert alert-error"><i class="ph ph-warning"></i> El nuevo horario ya está ocupado. Seleccione otro.</div>
        <% } else if ("no-cancelable".equals(error)) { %>
            <div class="alert alert-error"><i class="ph ph-warning"></i> Esta cita no puede cancelarse (ya fue atendida o cancelada).</div>
        <% } else if (error != null) { %>
            <div class="alert alert-error"><i class="ph ph-warning"></i> Operación no realizada. Intente nuevamente.</div>
        <% } %>

        <!-- Filtros por estado -->
        <div class="card" style="margin-bottom:1.25rem;">
            <div class="card-body" style="padding:0.85rem 1.25rem;">
                <div class="filtros-bar" style="margin-bottom:0;">
                    <span style="font-size:0.85rem; font-weight:600; color:var(--color-texto-suave);">Filtrar:</span>
                    <a href="<%= request.getContextPath() %>/citas?accion=mis-citas"
                       class="btn btn-sm <%= filtroEstado == null ? "btn-primary" : "btn-secondary" %>"
                       id="filtro-todos">Todos</a>
                    <a href="<%= request.getContextPath() %>/citas?accion=mis-citas&estado=CONFIRMADA"
                       class="btn btn-sm <%= "CONFIRMADA".equals(filtroEstado) ? "btn-primary" : "btn-secondary" %>"
                       id="filtro-confirmada">Confirmadas</a>
                    <a href="<%= request.getContextPath() %>/citas?accion=mis-citas&estado=ATENDIDA"
                       class="btn btn-sm <%= "ATENDIDA".equals(filtroEstado) ? "btn-primary" : "btn-secondary" %>"
                       id="filtro-atendida">Atendidas</a>
                    <a href="<%= request.getContextPath() %>/citas?accion=mis-citas&estado=CANCELADA"
                       class="btn btn-sm <%= "CANCELADA".equals(filtroEstado) ? "btn-primary" : "btn-secondary" %>"
                       id="filtro-cancelada">Canceladas</a>
                    <a href="<%= request.getContextPath() %>/citas?accion=mis-citas&estado=REPROGRAMADA"
                       class="btn btn-sm <%= "REPROGRAMADA".equals(filtroEstado) ? "btn-primary" : "btn-secondary" %>"
                       id="filtro-reprogramada">Reprogramadas</a>
                </div>
            </div>
        </div>

        <!-- Tabla de citas -->
        <div class="card">
            <div class="card-header">
                <h3 style="display: flex; align-items: center; gap: 0.5rem;"><i class="ph ph-list-bullets"></i> Lista de Citas (<%= citas.size() %>)</h3>
            </div>
            <% if (citas.isEmpty()) { %>
                <div class="empty-state">
                    <div class="empty-icon"><i class="ph ph-calendar-blank" style="opacity: 0.5;"></i></div>
                    <h3>No hay citas registradas</h3>
                    <p>¿<a href="<%= request.getContextPath() %>/citas?accion=agendar">Agenda tu primera cita</a>?</p>
                </div>
            <% } else { %>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Médico</th>
                                <th>Especialidad</th>
                                <th>Fecha</th>
                                <th>Hora</th>
                                <th>Modalidad</th>
                                <th>Estado</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                        <%
                            for (Cita c : citas) {
                                String horaStr = c.getHora() != null ? c.getHora().toString().substring(0, 5) : "—";
                                String fechaStr = c.getFecha() != null ? c.getFecha().toString() : "—";
                        %>
                            <tr>
                                <td style="color:var(--color-texto-suave);font-size:0.8rem;">#<%= c.getId() %></td>
                                <td><strong><%= c.getNombreCompletoMedico() %></strong></td>
                                <td><%= c.getEspecialidad() %></td>
                                <td><%= fechaStr %></td>
                                <td><%= horaStr %></td>
                                <td>
                                    <% String iconClass = "VIRTUAL".equals(c.getTipo()) ? "ph ph-desktop" :
                                           "DOMICILIO".equals(c.getTipo()) ? "ph ph-house" : "ph ph-hospital"; %>
                                    <i class="<%= iconClass %>"></i> <%= c.getTipo() %>
                                </td>
                                <td>
                                    <span class="badge badge-<%= c.getEstado().toLowerCase() %>">
                                        <%= c.getEstado() %>
                                    </span>
                                    <% if ("CANCELADA".equals(c.getEstado()) && c.getObservaciones() != null && c.getObservaciones().contains("[Cancelada por deshabilitación del médico]")) { %>
                                        <div style="font-size: 0.75rem; color: #dc3545; margin-top: 4px;">
                                            <i class="ph ph-info"></i> Cancelada por disponibilidad del médico
                                        </div>
                                    <% } %>
                                </td>
                                <td>
                                    <div class="td-acciones">
                                    <a href="<%= request.getContextPath() %>/citas?accion=imprimir-ticket&idCita=<%= c.getId() %>"
                                       target="_blank" class="btn btn-sm btn-primary" title="Imprimir Ticket" style="display:inline-flex; align-items:center; gap:4px;">
                                        <i class="ph ph-printer"></i> Imprimir
                                    </a>
                                    <% if ("VIRTUAL".equals(c.getTipo()) && c.getEnlaceMeet() != null && ("CONFIRMADA".equals(c.getEstado()) || "REPROGRAMADA".equals(c.getEstado()))) { %>
                                    <a href="<%= c.getEnlaceMeet() %>"
                                       target="_blank" class="btn btn-sm btn-success" title="Unirse a la videollamada" style="display:inline-flex; align-items:center; gap:4px; background-color:#10b981; border-color:#10b981;">
                                        <i class="ph ph-video-camera"></i> Unirse
                                    </a>
                                    <% } %>
                                    <% if (c.esCancelable()) { %>
                                        <form method="post" action="<%= request.getContextPath() %>/citas"
                                              style="display:inline;"
                                              onsubmit="return confirm('¿Está seguro de cancelar esta cita?')">
                                            <input type="hidden" name="accion" value="cancelar"/>
                                            <input type="hidden" name="idCita" value="<%= c.getId() %>"/>
                                            <button type="submit" class="btn btn-sm btn-danger"
                                                    id="btn-cancelar-<%= c.getId() %>">
                                                Cancelar
                                            </button>
                                        </form>
                                    <% } %>
                                    <% if (c.esReprogramable()) { %>
                                        <button type="button" class="btn btn-sm btn-secondary"
                                                id="btn-reprogramar-<%= c.getId() %>"
                                                onclick="abrirModalReprogramar(<%= c.getId() %>, <%= c.getMedicoId() %>)">
                                            Reprogramar
                                        </button>
                                    <% } %>
                                    </div>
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

<!-- Modal de reprogramación -->
<div class="modal-overlay" id="modal-reprogramar">
    <div class="modal-box">
        <h3><i class="ph ph-arrows-counter-clockwise"></i> Reprogramar Cita</h3>
        <p class="text-muted" style="margin-bottom:1rem; font-size:0.88rem;">
            Seleccione la nueva fecha y hora para su cita.
        </p>
        <form id="form-reprogramar" method="post" action="<%= request.getContextPath() %>/citas">
            <input type="hidden" name="accion"  value="reprogramar"/>
            <input type="hidden" name="idCita"  id="modal-id-cita" value=""/>

            <div class="form-group">
                <label class="form-label" for="modal-fecha">Nueva fecha</label>
                <input type="date" id="modal-fecha" name="nuevaFecha" class="form-control"
                       min="<%= java.time.LocalDate.now() %>"
                       max="<%= java.time.LocalDate.now().plusMonths(3) %>"
                       required/>
            </div>
            <div class="form-group">
                <label class="form-label" for="modal-hora">Nueva hora</label>
                <select id="modal-hora" name="nuevaHora" class="form-control" required>
                    <option value="">— Seleccione fecha y médico —</option>
                </select>
                <small class="text-muted" style="font-size:0.75rem;">Horarios disponibles del médico para la fecha elegida.</small>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary"
                        onclick="cerrarModal()" id="btn-modal-cancelar">Cancelar</button>
                <button type="submit" class="btn btn-primary" id="btn-modal-confirmar">Confirmar</button>
            </div>
        </form>
    </div>
</div>

<script>
    document.getElementById('menu-toggle').addEventListener('click', function() {
        document.getElementById('sidebar').classList.toggle('abierto');
    });

    const ctxPath = '<%= request.getContextPath() %>';
    let modalMedicoId = null;

    function abrirModalReprogramar(idCita, medicoId) {
        modalMedicoId = medicoId;
        document.getElementById('modal-id-cita').value = idCita;
        document.getElementById('modal-fecha').value = '';
        document.getElementById('modal-hora').innerHTML = '<option value="">— Seleccione fecha —</option>';
        document.getElementById('modal-reprogramar').classList.add('activo');
    }
    function cerrarModal() {
        document.getElementById('modal-reprogramar').classList.remove('activo');
    }
    // Cerrar modal al hacer click fuera
    document.getElementById('modal-reprogramar').addEventListener('click', function(e) {
        if (e.target === this) cerrarModal();
    });

    // Cargar slots LIBRES del médico al cambiar la fecha
    document.getElementById('modal-fecha').addEventListener('change', function() {
        const fecha = this.value;
        const selHora = document.getElementById('modal-hora');
        selHora.innerHTML = '<option value="">Cargando horarios...</option>';
        if (!fecha || !modalMedicoId) {
            selHora.innerHTML = '<option value="">— Seleccione fecha —</option>';
            return;
        }
        fetch(ctxPath + '/citas?accion=horariosOcupados&medicoId=' + modalMedicoId + '&fecha=' + fecha)
            .then(r => r.json())
            .then(libres => {
                selHora.innerHTML = '<option value="">— Seleccione hora —</option>';
                if (!libres || libres.length === 0) {
                    selHora.innerHTML = '<option value="">No hay horarios disponibles</option>';
                } else {
                    libres.forEach(h => {
                        selHora.innerHTML += '<option value="' + h + '">' + h + '</option>';
                    });
                }
            })
            .catch(() => {
                selHora.innerHTML = '<option value="">Error al cargar horarios</option>';
            });
    });
</script>
</body>
</html>
