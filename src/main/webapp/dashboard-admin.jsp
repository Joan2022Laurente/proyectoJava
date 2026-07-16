<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ page import="java.util.List, model.Cita, model.Medico" %>
<%
    // CORRECCIÓN Seguridad: usar getSession(false) para no crear sesión nueva
    // y evitar NullPointerException si la variable implícita 'session' está alterada
    HttpSession sesionAdmin = request.getSession(false);
    if (sesionAdmin == null || !"ADMIN".equals(sesionAdmin.getAttribute("usuarioRol"))) {
        response.sendRedirect(request.getContextPath() + "/login?error=sesion");
        return;
    }
    String adminCorreo = (String) sesionAdmin.getAttribute("usuarioCorreo");
    if (adminCorreo == null) adminCorreo = "Administrador";

    // PRINCIPIO: MVC — el Servlet prep aró los datos vía forward; el JSP solo presenta.
    // CORRECCIÓN: leer atributos del request (forward) con fallback a getParameter (redirect)
    List<Cita>   citas   = (List<Cita>)   request.getAttribute("citas");
    List<Medico> medicos = (List<Medico>) request.getAttribute("medicos");
    List<model.Servicio> servicios = (List<model.Servicio>) request.getAttribute("servicios");
    String filtroFecha   = (String) request.getAttribute("filtroFecha");
    String filtroEstado  = (String) request.getAttribute("filtroEstado");
    Integer totalCitas   = (Integer) request.getAttribute("totalCitas");

    // accionActual: viene como atributo en forward, o como parámetro en redirect
    String accionActual = (String) request.getAttribute("accionActual");
    if (accionActual == null) accionActual = request.getParameter("accion");
    if (accionActual == null) accionActual = "citas";

    String exito = request.getParameter("exito");
    String error = request.getParameter("error");

    String mensajeExito = null;
    if ("cita-cancelada-admin".equals(exito)) {
        mensajeExito = "La cita fue cancelada y se notificó al paciente por correo.";
    } else if ("horarios-generados".equals(exito)) {
        mensajeExito = "Horarios generados exitosamente para todos los médicos.";
    } else if ("medico-registrado".equals(exito)) {
        mensajeExito = "Médico registrado correctamente.";
    } else if ("disponibilidad-actualizada".equals(exito)) {
        mensajeExito = "Disponibilidad del médico actualizada.";
    }
    String mensajeError = null;
    if ("no-cancelable".equals(error)) {
        mensajeError = "Esta cita ya no puede cancelarse (ya fue atendida o cancelada).";
    } else if ("datos-invalidos".equals(error)) {
        mensajeError = "Datos inválidos. Intente nuevamente.";
    } else if ("servidor".equals(error)) {
        mensajeError = "Error interno del servidor. Intente más tarde.";
    }

    if (citas   == null) citas   = new java.util.ArrayList<>();
    if (medicos == null) medicos = new java.util.ArrayList<>();
    if (totalCitas == null) totalCitas = citas.size();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="description" content="Panel de administración — Sistema de Citas Posta Jesús Oropeza Chonta"/>
    <title>Panel Administrador — Posta Médica Jesús Oropeza Chonta</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/styles.css"/>
    <!-- Phosphor Icons -->
    <script src="https://unpkg.com/@phosphor-icons/web"></script>
    <!-- Theme Toggle Script -->
    <script src="<%= request.getContextPath() %>/js/theme.js"></script>
    <!-- Apply theme immediately to avoid flash -->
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
            <p>Panel de Administración</p>
        </div>
        <div class="sidebar-user">
            <div class="avatar"><i class="ph ph-shield-check"></i></div>
            <div class="user-info">
                <strong style="color:white;font-size:0.82rem;">Administrador</strong>
                <span style="font-size:0.7rem;"><%= adminCorreo %></span>
            </div>
        </div>
        <nav class="sidebar-nav">
            <p class="nav-label">Gestión del sistema</p>
 
            <a href="<%= request.getContextPath() %>/admin?accion=citas"
               class="nav-item <%= "citas".equals(accionActual) ? "active" : "" %>" id="nav-citas">
                <i class="ph ph-list-bullets nav-icon"></i>
                Todas las Citas
            </a>
 
            <a href="<%= request.getContextPath() %>/admin?accion=medicos"
               class="nav-item <%= "medicos".equals(accionActual) ? "active" : "" %>" id="nav-medicos">
                <i class="ph ph-users nav-icon"></i>
                Gestión de Médicos
            </a>

            <a href="<%= request.getContextPath() %>/admin?accion=estadisticas"
               class="nav-item <%= "estadisticas".equals(accionActual) ? "active" : "" %>" id="nav-estadisticas">
                <i class="ph ph-chart-line-up nav-icon"></i>
                Estadísticas
            </a>

            <a href="<%= request.getContextPath() %>/reporte"
               class="nav-item" id="nav-reporte"
               style="background:rgba(56,189,248,0.15); border-left:3px solid var(--theme-border-focus);">
                <i class="ph ph-file-xls nav-icon"></i>
                Descargar Reporte Excel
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

        <%-- Mensajes --%>
        <% if (mensajeExito != null) { %>
            <div class="alert alert-success"><i class="ph ph-check-circle"></i> <%= mensajeExito %></div>
        <% } else if (mensajeError != null) { %>
            <div class="alert alert-error"><i class="ph ph-x-circle"></i> <%= mensajeError %></div>
        <% } else if ("reporte-fallido".equals(error)) { %>
            <div class="alert alert-error"><i class="ph ph-x-circle"></i> Error al generar el reporte. Intente nuevamente.</div>
        <% } %>

        <!-- ================================================
             VISTA: TODAS LAS CITAS
             ================================================ -->
        <% if ("citas".equals(accionActual)) { %>

        <div class="page-header">
            <div>
                <h1>Todas las Citas</h1>
                <p class="text-muted">Vista completa del sistema — <%= totalCitas %> cita(s) encontrada(s)</p>
            </div>
            <a href="<%= request.getContextPath() %>/reporte" class="btn btn-primary" id="btn-descargar-excel">
                <i class="ph ph-file-xls" style="margin-right: 4px;"></i>
                Descargar Excel
            </a>
        </div>

        <!-- Filtros -->
        <div class="card" style="margin-bottom:1.25rem;">
            <div class="card-body" style="padding:1rem 1.25rem;">
                <form method="get" action="<%= request.getContextPath() %>/admin" id="form-filtros">
                    <input type="hidden" name="accion" value="citas"/>
                    <div class="filtros-bar" style="margin-bottom:0;">
                        <div class="form-group">
                            <label class="form-label" for="filtro-fecha">Filtrar por fecha</label>
                            <input type="date" id="filtro-fecha" name="fecha"
                                   value="<%= filtroFecha != null ? filtroFecha : "" %>"
                                   class="form-control"/>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="filtro-estado">Estado</label>
                            <select id="filtro-estado" name="estado" class="form-control">
                                <option value="">Todos los estados</option>
                                <% String[] estados = {"CONFIRMADA","CANCELADA","ATENDIDA","REPROGRAMADA"};
                                   for (String est : estados) { %>
                                    <option value="<%= est %>" <%= est.equals(filtroEstado) ? "selected" : "" %>>
                                        <%= est %>
                                    </option>
                                <% } %>
                            </select>
                        </div>
                        <button type="submit" class="btn btn-primary btn-sm" id="btn-filtrar"
                                style="align-self:flex-end;">Filtrar</button>
                        <a href="<%= request.getContextPath() %>/admin?accion=citas"
                           class="btn btn-secondary btn-sm" id="btn-limpiar"
                           style="align-self:flex-end;">Limpiar</a>
                    </div>
                </form>
            </div>
        </div>

        <!-- Tabla de todas las citas -->
        <div class="card">
            <div class="card-header">
                <h3 style="display: flex; align-items: center; gap: 0.5rem;"><i class="ph ph-list-bullets"></i> Registro de Citas</h3>
            </div>
            <% if (citas.isEmpty()) { %>
                <div class="empty-state">
                    <div class="empty-icon"><i class="ph ph-calendar-blank" style="opacity: 0.5;"></i></div>
                    <h3>No hay citas con los filtros seleccionados</h3>
                    <p>Intente con otros criterios de búsqueda.</p>
                </div>
            <% } else { %>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>#ID</th>
                                <th>Paciente</th>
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
                                String horaStr  = c.getHora()  != null ? c.getHora().toString().substring(0, 5) : "—";
                                String fechaStr = c.getFecha() != null ? c.getFecha().toString() : "—";
                                String iconClass = "VIRTUAL".equals(c.getTipo()) ? "ph ph-desktop" :
                                                   "DOMICILIO".equals(c.getTipo()) ? "ph ph-house" : "ph ph-hospital";
                        %>
                            <tr>
                                <td style="color:var(--color-texto-suave);font-size:0.78rem;">#<%= c.getId() %></td>
                                <td><strong><%= c.getNombreCompletoPaciente().trim() %></strong></td>
                                <td><%= c.getNombreCompletoMedico() %></td>
                                <td style="font-size:0.85rem;"><%= c.getEspecialidad() %></td>
                                <td><%= fechaStr %></td>
                                <td><%= horaStr %></td>
                                <td style="font-size:0.85rem;"><i class="<%= iconClass %>"></i> <%= c.getTipo() %></td>
                                <td>
                                    <span class="badge badge-<%= c.getEstado().toLowerCase() %>">
                                        <%= c.getEstado() %>
                                    </span>
                                </td>
                                <td>
                                    <% if ("CONFIRMADA".equals(c.getEstado()) || "REPROGRAMADA".equals(c.getEstado())) { %>
                                    <button class="btn btn-danger btn-sm"
                                            id="btn-cancelar-admin-<%= c.getId() %>"
                                            onclick="abrirModalCancelar(<%= c.getId() %>, '<%= c.getNombreCompletoPaciente().trim().replace("'", "\\'") %>')"
                                            style="font-size:0.78rem; padding:0.25rem 0.6rem;">
                                        <i class="ph ph-x-circle"></i> Cancelar
                                    </button>
                                    <% } else { %>
                                    <span style="color:var(--color-texto-suave);font-size:0.78rem;">—</span>
                                    <% } %>
                                </td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </div>

        <!-- ================================================
             VISTA: GESTIÓN DE MÉDICOS
             ================================================ -->
        <% } else if ("medicos".equals(accionActual)) { %>

        <div class="page-header">
            <div>
                <h1>Gestión de Médicos</h1>
                <p class="text-muted"><%= medicos.size() %> médico(s) registrado(s)</p>
            </div>
            <button class="btn btn-primary" id="btn-nuevo-medico"
                    onclick="document.getElementById('panel-nuevo-medico').style.display =
                             document.getElementById('panel-nuevo-medico').style.display === 'none' ? 'block' : 'none'">
                + Registrar Médico
            </button>
        </div>

        <!-- Formulario: nuevo médico (colapsable) -->
        <div id="panel-nuevo-medico" class="card" style="display:none; margin-bottom:1.25rem;">
            <div class="card-header"><h3 style="display: flex; align-items: center; gap: 0.5rem;"><i class="ph ph-user-plus"></i> Nuevo Médico</h3></div>
            <div class="card-body">
                <% String errorMedico = (String) request.getAttribute("errorMensaje");
                   if (errorMedico != null && !errorMedico.isBlank()) { %>
                    <div class="alert alert-error" role="alert"><i class="ph ph-warning"></i> <%= errorMedico %></div>
                <% } %>
                <form method="post" action="<%= request.getContextPath() %>/admin" id="form-nuevo-medico">
                    <input type="hidden" name="accion" value="registrar-medico"/>
                    <div class="form-grid">
                        <div class="form-group">
                            <label class="form-label" for="med-nombre">Nombre *</label>
                            <input type="text" id="med-nombre" name="nombre" class="form-control" required
                                   value="<%= request.getAttribute("medicoNombre") != null ? request.getAttribute("medicoNombre") : "" %>"/>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="med-apellido">Apellido *</label>
                            <input type="text" id="med-apellido" name="apellido" class="form-control" required
                                   value="<%= request.getAttribute("medicoApellido") != null ? request.getAttribute("medicoApellido") : "" %>"/>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="med-servicio">Servicio (especialidad) *</label>
                            <select id="med-servicio" name="servicioId" class="form-control" required>
                                <option value="">— Seleccione —</option>
                                <% if (servicios != null) {
                                    for (model.Servicio s : servicios) {
                                        String sel = (request.getAttribute("medicoServicio") != null
                                            && request.getAttribute("medicoServicio").toString().equals(String.valueOf(s.getId())))
                                            ? "selected" : ""; %>
                                        <option value="<%= s.getId() %>" <%= sel %>><%= s.getNombre() %></option>
                                <% }} %>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="med-colegiatura">N° de Colegiatura (CMP) *</label>
                            <input type="text" id="med-colegiatura" name="colegiatura" class="form-control"
                                   placeholder="Ej: CMP00123" required
                                   pattern="[0-9A-Za-z]{4,10}" maxlength="20"
                                   value="<%= request.getAttribute("medicoColegiatura") != null ? request.getAttribute("medicoColegiatura") : "" %>"/>
                            <small class="text-muted" style="font-size:0.75rem;">4 a 10 caracteres alfanuméricos, sin espacios.</small>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="med-telefono">Teléfono *</label>
                            <input type="tel" id="med-telefono" name="telefono" class="form-control"
                                   placeholder="999888777" required pattern="9[0-9]{8}" maxlength="9"
                                   value="<%= request.getAttribute("medicoTelefono") != null ? request.getAttribute("medicoTelefono") : "" %>"/>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="med-correo">Correo (usuario) *</label>
                            <input type="email" id="med-correo" name="correo" class="form-control" required
                                   value="<%= request.getAttribute("medicoCorreo") != null ? request.getAttribute("medicoCorreo") : "" %>"/>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="med-contrasena">Contraseña *</label>
                            <input type="password" id="med-contrasena" name="contrasena" class="form-control"
                                   minlength="6" required/>
                        </div>
                    </div>
                    <div class="d-flex gap-2 mt-2">
                        <button type="submit" class="btn btn-primary" id="btn-guardar-medico">Guardar</button>
                        <button type="button" class="btn btn-secondary"
                                onclick="document.getElementById('panel-nuevo-medico').style.display='none'">
                            Cancelar
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <!-- Tabla de médicos -->
        <div class="card">
            <div class="card-header"><h3 style="display: flex; align-items: center; gap: 0.5rem;"><i class="ph ph-stethoscope"></i> Lista de Médicos</h3></div>
            <% if (medicos.isEmpty()) { %>
                <div class="empty-state">
                    <div class="empty-icon"><i class="ph ph-stethoscope" style="opacity: 0.5;"></i></div>
                    <h3>No hay médicos registrados</h3>
                    <p>Use el botón "Registrar Médico" para agregar el primero.</p>
                </div>
            <% } else { %>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Nombre</th>
                                <th>Especialidad</th>
                                <th>Colegiatura</th>
                                <th>Correo</th>
                                <th>Estado</th>
                                <th>Disponibilidad</th>
                                <th>Acción</th>
                            </tr>
                        </thead>
                        <tbody>
                        <% for (Medico m : medicos) { %>
                            <tr>
                                <td style="color:var(--color-texto-suave);font-size:0.78rem;">#<%= m.getId() %></td>
                                <td><strong><%= m.getNombreCompleto() %></strong></td>
                                <td><%= m.getEspecialidad() %></td>
                                <td style="font-size:0.82rem;"><%= m.getCodigoColegiatura() %></td>
                                <td style="font-size:0.82rem;"><%= m.getCorreo() %></td>
                                <td>
                                    <span class="badge <%= "ACTIVO".equals(m.getEstado())
                                                          ? "badge-atendida" : "badge-cancelada" %>">
                                        <%= m.getEstado() %>
                                    </span>
                                </td>
                                <td>
                                    <span class="badge <%= "ACTIVO".equals(m.getEstado())
                                                          ? "badge-confirmada" : "badge-cancelada" %>">
                                        <%= "ACTIVO".equals(m.getEstado()) ? "Disponible" : "No disponible" %>
                                    </span>
                                </td>
                                <td>
                                    <form method="post" action="<%= request.getContextPath() %>/admin"
                                          style="display:inline;">
                                        <input type="hidden" name="accion"     value="toggle-disponibilidad"/>
                                        <input type="hidden" name="medicoId"   value="<%= m.getId() %>"/>
                                        <input type="hidden" name="disponible" value="<%= !"ACTIVO".equals(m.getEstado()) %>"/>
                                        <button type="submit" class="btn btn-sm btn-secondary"
                                                id="btn-toggle-<%= m.getId() %>">
                                            <%= "ACTIVO".equals(m.getEstado()) ? "Deshabilitar" : "Habilitar" %>
                                        </button>
                                    </form>
                                </td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </div>

        <% } else if ("estadisticas".equals(accionActual)) { %>

        <div class="page-header">
            <div>
                <h1>Estadísticas Generales</h1>
                <p class="text-muted">Resumen del rendimiento de la Posta Médica</p>
            </div>
            <div>
                <form action="<%= request.getContextPath() %>/admin" method="post" style="display:inline;" onsubmit="return confirm('¿Generar horarios del mes para todos los médicos? Esto podría tardar unos segundos.');">
                    <input type="hidden" name="accion" value="generar-horarios-masivo"/>
                    <button type="submit" class="btn btn-primary">
                        <i class="ph ph-calendar-plus"></i> Generar Horarios del Mes
                    </button>
                </form>
            </div>
        </div>
        
        <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
        
        <div class="form-grid">
            <div class="card" style="padding:1rem;">
                <h3 style="margin-bottom: 1rem;"><i class="ph ph-pie-chart"></i> Citas por Estado</h3>
                <div style="position: relative; height: 300px; width: 100%;">
                    <canvas id="chartEstado"></canvas>
                </div>
            </div>
            <div class="card" style="padding:1rem;">
                <h3 style="margin-bottom: 1rem;"><i class="ph ph-chart-bar"></i> Citas por Servicio</h3>
                <div style="position: relative; height: 300px; width: 100%;">
                    <canvas id="chartServicio"></canvas>
                </div>
            </div>
        </div>
        
        <div class="card" style="margin-top:1.25rem; padding:1rem;">
            <h3 style="margin-bottom: 1rem;"><i class="ph ph-trend-up"></i> Citas en los últimos 30 días</h3>
            <div style="position: relative; height: 300px; width: 100%;">
                <canvas id="chartDia"></canvas>
            </div>
        </div>
        
        <script>
        document.addEventListener("DOMContentLoaded", function() {
            fetch('<%= request.getContextPath() %>/admin/estadisticas')
                .then(r => r.json())
                .then(data => {
                    // Chart Estado (Pie)
                    new Chart(document.getElementById('chartEstado'), {
                        type: 'doughnut',
                        data: {
                            labels: data.porEstado.map(e => e.estado),
                            datasets: [{
                                data: data.porEstado.map(e => e.total),
                                backgroundColor: ['#0ea5e9', '#10b981', '#f43f5e', '#f59e0b']
                            }]
                        },
                        options: { maintainAspectRatio: false }
                    });
                    
                    // Chart Servicio (Bar)
                    new Chart(document.getElementById('chartServicio'), {
                        type: 'bar',
                        data: {
                            labels: data.porServicio.map(e => e.servicio),
                            datasets: [{
                                label: 'Citas',
                                data: data.porServicio.map(e => e.total),
                                backgroundColor: '#6366f1'
                            }]
                        },
                        options: { maintainAspectRatio: false }
                    });
                    
                    // Chart Dia (Line)
                    new Chart(document.getElementById('chartDia'), {
                        type: 'line',
                        data: {
                            labels: data.porDia.map(e => e.dia),
                            datasets: [{
                                label: 'Citas por día',
                                data: data.porDia.map(e => e.total),
                                borderColor: '#0ea5e9',
                                fill: true,
                                backgroundColor: 'rgba(14, 165, 233, 0.1)'
                            }]
                        },
                        options: { maintainAspectRatio: false }
                    });
                })
                .catch(err => console.error("Error al cargar estadísticas:", err));
        });
        </script>

        <% } %>

    </main>
</div>

<script>
    document.getElementById('menu-toggle').addEventListener('click', function() {
        document.getElementById('sidebar').classList.toggle('abierto');
    });

    // Validación client-side del formulario de nuevo médico
    document.getElementById('form-nuevo-medico').addEventListener('submit', function(e) {
        const colegiatura = document.getElementById('med-colegiatura').value.trim();
        const telefono    = document.getElementById('med-telefono').value.trim();
        let errores = [];

        // La colegiatura no debe tener espacios ni caracteres no alfanuméricos
        if (!colegiatura) {
            errores.push('El n° de colegiatura es obligatorio.');
        } else if (/\s/.test(colegiatura) || !/^[0-9A-Za-z]{4,10}$/.test(colegiatura)) {
            errores.push('El n° de colegiatura debe tener entre 4 y 10 caracteres alfanuméricos, sin espacios.');
        }
        if (telefono && !/^9\d{8}$/.test(telefono)) {
            errores.push('El teléfono debe tener 9 dígitos y empezar con 9.');
        }

        if (errores.length > 0) {
            e.preventDefault();
            alert('Por favor corrija los siguientes errores:\n\n• ' + errores.join('\n• '));
        }
    });

    // Solo permitir alfanuméricos en el campo de colegiatura (sin espacios)
    document.getElementById('med-colegiatura').addEventListener('input', function() {
        this.value = this.value.replace(/[^0-9A-Za-z]/g, '').slice(0, 20);
    });
</script>

<!-- ===== MODAL: Cancelar Cita (Admin) ===== -->
<div id="modal-cancelar-admin"
     style="display:none; position:fixed; top:0; left:0; width:100%; height:100%;
            background:rgba(0,0,0,0.65); z-index:9999; align-items:center; justify-content:center;">
    <div style="background:#1a1f2e; border:1px solid #374151; border-radius:1rem; padding:2rem;
                max-width:480px; width:90%; box-shadow:0 8px 40px rgba(0,0,0,0.6);">
        <h3 style="margin:0 0 0.35rem; color:#f1f5f9; font-size:1.1rem;"
            id="modal-cancelar-titulo">Cancelar Cita</h3>
        <p style="margin:0 0 1.25rem; font-size:0.88rem; color:#94a3b8;"
           id="modal-cancelar-info">Paciente: —</p>

        <form method="post" action="<%= request.getContextPath() %>/admin">
            <input type="hidden" name="accion" value="cancelar-cita-admin"/>
            <input type="hidden" name="idCita" id="modal-cita-id" value=""/>

            <div style="margin-bottom:1rem;">
                <label for="modal-justificacion"
                       style="display:block; font-weight:600; font-size:0.88rem;
                              color:#e2e8f0; margin-bottom:0.4rem;">
                    Justificación <span style="color:#f87171;">*</span>
                </label>
                <textarea id="modal-justificacion" name="justificacion" rows="4"
                          placeholder="Explique el motivo de la cancelación (se enviará al paciente por correo)"
                          required maxlength="500"
                          style="width:100%; box-sizing:border-box; resize:vertical;
                                 font-size:0.9rem; padding:0.65rem 0.85rem;
                                 background:#0f172a; color:#f1f5f9;
                                 border:1px solid #374151; border-radius:0.5rem;
                                 font-family:inherit; outline:none;
                                 transition:border-color 0.2s;"
                          onfocus="this.style.borderColor='#6366f1'"
                          onblur="this.style.borderColor='#374151'"></textarea>
                <small style="color:#64748b; font-size:0.77rem;">
                    El paciente recibirá un correo automático con esta justificación.
                </small>
            </div>

            <div style="display:flex; gap:0.75rem; justify-content:flex-end; margin-top:1.25rem;">
                <button type="button"
                        onclick="cerrarModalCancelar()"
                        id="btn-modal-no-cancelar"
                        style="padding:0.55rem 1.2rem; border-radius:0.5rem; border:1px solid #374151;
                               background:#1e293b; color:#cbd5e1; cursor:pointer; font-size:0.88rem;
                               font-family:inherit;">
                    No cancelar
                </button>
                <button type="submit"
                        id="btn-modal-confirmar-cancelar"
                        onclick="return document.getElementById('modal-justificacion').value.trim().length > 0
                                 || (alert('Debe ingresar una justificación.') && false)"
                        style="padding:0.55rem 1.2rem; border-radius:0.5rem; border:none;
                               background:#ef4444; color:#fff; cursor:pointer; font-size:0.88rem;
                               font-family:inherit; font-weight:600;
                               display:flex; align-items:center; gap:0.4rem;">
                    <i class="ph ph-x-circle"></i> Confirmar cancelación
                </button>
            </div>
        </form>
    </div>
</div>


<script>
function abrirModalCancelar(idCita, nombrePaciente) {
    document.getElementById('modal-cita-id').value   = idCita;
    document.getElementById('modal-justificacion').value = '';
    document.getElementById('modal-cancelar-titulo').textContent = 'Cancelar Cita #' + idCita;
    document.getElementById('modal-cancelar-info').textContent  = 'Paciente: ' + nombrePaciente;
    var modal = document.getElementById('modal-cancelar-admin');
    modal.style.display = 'flex';
}
function cerrarModalCancelar() {
    document.getElementById('modal-cancelar-admin').style.display = 'none';
}
// Cerrar al hacer clic fuera del cuadro
document.getElementById('modal-cancelar-admin').addEventListener('click', function(e) {
    if (e.target === this) cerrarModalCancelar();
});
</script>

</body>
</html>
