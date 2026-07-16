<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ page import="java.util.List, model.Medico" %>
<%
    // Seguridad: verificar sesión con rol PACIENTE
    if (session == null || !"PACIENTE".equals(session.getAttribute("usuarioRol"))) {
        response.sendRedirect(request.getContextPath() + "/login?error=sesion");
        return;
    }
    String pacienteNombre = (String) session.getAttribute("pacienteNombre");
    if (pacienteNombre == null) pacienteNombre = "Paciente";

    // PRINCIPIO: MVC — el Servlet cargó las listas; el JSP solo las presenta
    List<String> especialidades = (List<String>) request.getAttribute("especialidades");
    List<String> tipos          = (List<String>) request.getAttribute("tipos");
    String errorMensaje         = (String) request.getAttribute("errorMensaje");

    // Calcular fecha mínima (hoy) y máxima (3 meses)
    java.time.LocalDate hoy      = java.time.LocalDate.now();
    java.time.LocalDate maxFecha = hoy.plusMonths(3);
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="description" content="Agendar una nueva cita médica — Posta Médica Jesús Oropeza Chonta"/>
    <title>Agendar Cita — Posta Médica Jesús Oropeza Chonta</title>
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
            <a href="<%= request.getContextPath() %>/citas?accion=agendar" class="nav-item active" id="nav-agendar">
                <i class="ph ph-calendar-plus nav-icon"></i>
                Agendar Cita
            </a>
            <a href="<%= request.getContextPath() %>/citas?accion=mis-citas" class="nav-item" id="nav-mis-citas">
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
                <h1>Agendar Nueva Cita</h1>
                <p class="text-muted">Complete el formulario para reservar su cita médica</p>
            </div>
        </div>

        <% if (errorMensaje != null && !errorMensaje.isBlank()) { %>
            <div class="alert alert-error"><i class="ph ph-warning"></i> <%= errorMensaje %></div>
        <% } %>

        <div class="card">
            <div class="card-header">
                <h3 style="display: flex; align-items: center; gap: 0.5rem;"><i class="ph ph-calendar"></i> Datos de la Cita</h3>
                <p class="text-muted" style="font-size:0.82rem;">Los campos marcados con * son obligatorios</p>
            </div>
            <div class="card-body">
                <form id="form-agendar" action="<%= request.getContextPath() %>/citas" method="post" novalidate>
                    <input type="hidden" name="accion" value="agendar"/>

                    <div class="form-grid">

                        <!-- Paso 1: Especialidad -->
                        <div class="form-group">
                            <label class="form-label" for="especialidad">Especialidad *</label>
                            <select id="especialidad" name="especialidad" class="form-control" required>
                                <option value="">— Seleccione especialidad —</option>
                                <% if (especialidades != null) {
                                    for (String esp : especialidades) { %>
                                        <option value="<%= esp %>"><%= esp %></option>
                                <% }} %>
                            </select>
                        </div>

                        <!-- Paso 2: Médico (cargado vía AJAX) -->
                        <div class="form-group">
                            <label class="form-label" for="medicoId">Médico disponible *</label>
                            <select id="medicoId" name="medicoId" class="form-control" required disabled>
                                <option value="">— Primero seleccione especialidad —</option>
                            </select>
                            <div id="cargando-medicos" style="display:none; font-size:0.78rem; color:var(--color-texto-suave); margin-top:0.3rem;">
                                Cargando médicos...
                            </div>
                        </div>

                        <!-- Paso 3: Fecha -->
                        <div class="form-group">
                            <label class="form-label" for="fecha">Fecha de la cita *</label>
                            <input type="date" id="fecha" name="fecha" class="form-control"
                                   min="<%= hoy %>"
                                   max="<%= maxFecha %>"
                                   required disabled/>
                            <small class="text-muted" style="font-size:0.75rem;">Disponible de hoy hasta 3 meses</small>
                        </div>

                        <!-- Paso 4: Hora (cargado vía AJAX, filtra ocupadas) -->
                        <div class="form-group">
                            <label class="form-label" for="hora">Hora disponible *</label>
                            <select id="hora" name="hora" class="form-control" required disabled>
                                <option value="">— Primero seleccione fecha y médico —</option>
                            </select>
                            <div id="cargando-horas" style="display:none; font-size:0.78rem; color:var(--color-texto-suave); margin-top:0.3rem;">
                                Cargando horarios disponibles...
                            </div>
                        </div>

                        <!-- Modalidad -->
                        <div class="form-group">
                            <label class="form-label" for="tipo">Modalidad de atención *</label>
                            <select id="tipo" name="tipo" class="form-control" required>
                                <option value="">— Seleccione modalidad —</option>
                                <% if (tipos != null) {
                                    for (String t : tipos) {
                                        String label = switch(t) {
                                            case "PRESENCIAL" -> "Presencial";
                                            case "VIRTUAL"    -> "Virtual (videollamada)";
                                            case "DOMICILIO"  -> "A domicilio";
                                            default           -> t;
                                        };
                                %>
                                        <option value="<%= t %>"><%= label %></option>
                                <% }} %>
                            </select>
                        </div>

                        <!-- Observaciones -->
                        <div class="form-group form-group-full">
                            <label class="form-label" for="observaciones">Motivo / Observaciones</label>
                            <textarea id="observaciones" name="observaciones" class="form-control"
                                      placeholder="Describa brevemente el motivo de la consulta (opcional)"
                                      rows="3" maxlength="500"
                                      style="border: none; border-bottom: 2px solid var(--color-borde);
                                             resize:vertical; font-family: var(--font-body);
                                             padding: 0.5rem 0;"></textarea>
                        </div>
                    </div>

                    <div class="d-flex gap-2 flex-wrap mt-3">
                                        <button type="submit" id="btn-confirmar" class="btn btn-primary">
                                            <i class="ph ph-check"></i> Confirmar Cita
                                        </button>
                                        <a href="<%= request.getContextPath() %>/citas?accion=mis-citas"
                                           class="btn btn-secondary" id="btn-cancelar-form">
                                            Cancelar
                                        </a>
                                    </div>
                                </form>
                            </div>
                        </div>

                        <!-- Info de horarios disponibles -->
                        <div class="card" style="margin-top:1.25rem;">
                            <div class="card-body" style="padding:1rem 1.5rem;">
                                <p style="font-size:0.85rem; color:var(--theme-text-muted); display: flex; align-items: center; gap: 0.5rem;">
                                    <i class="ph ph-clock"></i> <strong>Horarios de atención:</strong>
                                    Lunes a Sábado — Mañana: 08:00 a 13:00 | Tarde: 14:00 a 17:00 (cada 30 minutos)
                                </p>
                            </div>
                        </div>
    </main>
</div>

<script>
    document.getElementById('menu-toggle').addEventListener('click', function() {
        document.getElementById('sidebar').classList.toggle('abierto');
    });

    const ctxPath  = '<%= request.getContextPath() %>';

    const selEspecialidad = document.getElementById('especialidad');
    const selMedico       = document.getElementById('medicoId');
    const inpFecha        = document.getElementById('fecha');
    const selHora         = document.getElementById('hora');

    // 1. Al cambiar especialidad → cargar médicos
    selEspecialidad.addEventListener('change', function() {
        const esp = this.value;
        selMedico.innerHTML = '<option value="">Cargando...</option>';
        selMedico.disabled  = true;
        inpFecha.disabled   = true;
        selHora.disabled    = true;

        if (!esp) {
            selMedico.innerHTML = '<option value="">— Primero seleccione especialidad —</option>';
            return;
        }
        document.getElementById('cargando-medicos').style.display = 'block';

        fetch(ctxPath + '/citas?accion=medicos-por-especialidad&especialidad=' + encodeURIComponent(esp))
            .then(r => r.json())
            .then(medicos => {
                document.getElementById('cargando-medicos').style.display = 'none';
                selMedico.innerHTML = '<option value="">— Seleccione médico —</option>';
                if (medicos.length === 0) {
                    selMedico.innerHTML = '<option value="">No hay médicos disponibles</option>';
                } else {
                    medicos.forEach(m => {
                        selMedico.innerHTML += `<option value="\${m.id}">\${m.nombre}</option>`;
                    });
                    selMedico.disabled = false;
                    inpFecha.disabled  = false;
                }
            })
            .catch(() => {
                document.getElementById('cargando-medicos').style.display = 'none';
                selMedico.innerHTML = '<option value="">Error al cargar médicos</option>';
            });
    });

    // 2. Al cambiar médico o fecha → cargar slots LIBRES desde la tabla horario
    function actualizarHorarios() {
        const medicoId = selMedico.value;
        const fecha    = inpFecha.value;
        selHora.innerHTML = '<option value="">Cargando horarios...</option>';
        selHora.disabled  = true;

        if (!medicoId || !fecha) {
            selHora.innerHTML = '<option value="">— Seleccione médico y fecha —</option>';
            return;
        }
        document.getElementById('cargando-horas').style.display = 'block';

        fetch(ctxPath + '/citas?accion=horariosOcupados&medicoId=' + medicoId + '&fecha=' + fecha)
            .then(r => r.json())
            .then(libres => {
                document.getElementById('cargando-horas').style.display = 'none';
                selHora.innerHTML = '<option value="">— Seleccione hora —</option>';
                if (!libres || libres.length === 0) {
                    selHora.innerHTML = '<option value="">No hay horarios disponibles ese día</option>';
                } else {
                    libres.forEach(h => {
                        selHora.innerHTML += `<option value="\${h}">\${h}</option>`;
                    });
                    selHora.disabled = false;
                }
            })
            .catch(() => {
                document.getElementById('cargando-horas').style.display = 'none';
                selHora.innerHTML = '<option value="">Error al cargar horarios</option>';
            });
    }

    selMedico.addEventListener('change', actualizarHorarios);
    inpFecha.addEventListener('change',  actualizarHorarios);

    // 3. Validación del formulario antes de enviar
    document.getElementById('form-agendar').addEventListener('submit', function(e) {
        const campos = {
            especialidad: document.getElementById('especialidad').value,
            medico:       document.getElementById('medicoId').value,
            fecha:        document.getElementById('fecha').value,
            hora:         document.getElementById('hora').value,
            tipo:         document.getElementById('tipo').value
        };
        if (!campos.especialidad || !campos.medico || !campos.fecha || !campos.hora || !campos.tipo) {
            e.preventDefault();
            alert('Por favor complete todos los campos obligatorios.');
        }
    });
</script>
</body>
</html>
