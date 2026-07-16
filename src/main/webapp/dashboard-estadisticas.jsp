<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%
    // CORRECCIÓN Seguridad: usar getSession(false) para no crear sesión nueva
    HttpSession sesionAdmin = request.getSession(false);
    if (sesionAdmin == null || !"ADMIN".equals(sesionAdmin.getAttribute("usuarioRol"))) {
        response.sendRedirect(request.getContextPath() + "/login?error=sesion");
        return;
    }
    String adminCorreo = (String) sesionAdmin.getAttribute("usuarioCorreo");
    if (adminCorreo == null) adminCorreo = "Administrador";
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="description" content="Estadísticas del sistema — Sistema de Citas Posta Jesús Oropeza Chonta"/>
    <title>Estadísticas — Posta Médica Jesús Oropeza Chonta</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/styles.css"/>
    <!-- Phosphor Icons -->
    <script src="https://unpkg.com/@phosphor-icons/web"></script>
    <!-- Theme Toggle Script -->
    <script src="<%= request.getContextPath() %>/js/theme.js"></script>
    <!-- Chart.js (CDN, sin pasos de build) -->
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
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
               class="nav-item" id="nav-citas">
                <i class="ph ph-list-bullets nav-icon"></i>
                Todas las Citas
            </a>

            <a href="<%= request.getContextPath() %>/admin?accion=medicos"
               class="nav-item" id="nav-medicos">
                <i class="ph ph-users nav-icon"></i>
                Gestión de Médicos
            </a>

            <a href="<%= request.getContextPath() %>/admin/estadisticas"
               class="nav-item active" id="nav-estadisticas"
               style="background:rgba(56,189,248,0.15); border-left:3px solid var(--theme-border-focus);">
                <i class="ph ph-chart-line-up nav-icon"></i>
                Estadísticas
            </a>

            <a href="<%= request.getContextPath() %>/reporte"
               class="nav-item" id="nav-reporte">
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
        <div class="page-header">
            <div>
                <h1>Estadísticas del Sistema</h1>
                <p class="text-muted">Panel visual de citas médicas (últimos 30 días)</p>
            </div>
        </div>

        <div class="stats-grid" style="display:grid; grid-template-columns:repeat(auto-fit, minmax(320px, 1fr)); gap:1.25rem; margin-bottom:1.5rem;">
            <!-- Pie: por estado -->
            <div class="card">
                <h3 style="margin-bottom:1rem;"><i class="ph ph-pie-chart"></i> Citas por Estado</h3>
                <canvas id="graficoEstado" height="220"></canvas>
            </div>

            <!-- Bar: por servicio -->
            <div class="card">
                <h3 style="margin-bottom:1rem;"><i class="ph ph-bar-chart"></i> Citas por Especialidad</h3>
                <canvas id="graficoServicio" height="220"></canvas>
            </div>

            <!-- Line: tendencia 30 días -->
            <div class="card" style="grid-column: 1 / -1;">
                <h3 style="margin-bottom:1rem;"><i class="ph ph-trend-up"></i> Tendencia de Agendamiento (30 días)</h3>
                <canvas id="graficoDia" height="120"></canvas>
            </div>

            <!-- Lista: top médicos -->
            <div class="card" style="grid-column: 1 / -1;">
                <h3 style="margin-bottom:1rem;"><i class="ph ph-medal"></i> Top 5 Médicos por Citas Atendidas</h3>
                <div id="top-medicos" class="d-flex flex-column gap-1"></div>
            </div>
        </div>
    </main>
</div>

<script>
    const ctxPath = '<%= request.getContextPath() %>';

    function hexToRgba(hex, alpha) {
        const r = parseInt(hex.substring(1, 3), 16);
        const g = parseInt(hex.substring(3, 5), 16);
        const b = parseInt(hex.substring(5, 7), 16);
        return `rgba(${r},${g},${b},${alpha})`;
    }

    fetch(ctxPath + '/admin/estadisticas')
        .then(r => r.json())
        .then(data => {
            // --- Pie: por estado ---
            const estados = data.porEstado.map(e => e.estado);
            const totalesEstado = data.porEstado.map(e => e.total);
            const coloresEstado = ['#38bdf8', '#34d399', '#fbbf24', '#f87171', '#a78bfa'];
            new Chart(document.getElementById('graficoEstado'), {
                type: 'pie',
                data: {
                    labels: estados,
                    datasets: [{ data: totalesEstado, backgroundColor: coloresEstado }]
                },
                options: { responsive: true, plugins: { legend: { position: 'bottom' } } }
            });

            // --- Bar: por servicio ---
            const servicios = data.porServicio.map(e => e.servicio);
            const totalesServicio = data.porServicio.map(e => e.total);
            new Chart(document.getElementById('graficoServicio'), {
                type: 'bar',
                data: {
                    labels: servicios,
                    datasets: [{
                        label: 'Citas',
                        data: totalesServicio,
                        backgroundColor: hexToRgba('#38bdf8', 0.7),
                        borderColor: '#0ea5e9',
                        borderWidth: 1
                    }]
                },
                options: {
                    responsive: true,
                    plugins: { legend: { display: false } },
                    scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
                }
            });

            // --- Line: tendencia 30 días ---
            const dias = data.porDia.map(e => e.dia);
            const totalesDia = data.porDia.map(e => e.total);
            new Chart(document.getElementById('graficoDia'), {
                type: 'line',
                data: {
                    labels: dias,
                    datasets: [{
                        label: 'Citas agendadas',
                        data: totalesDia,
                        borderColor: '#34d399',
                        backgroundColor: hexToRgba('#34d399', 0.2),
                        fill: true,
                        tension: 0.3
                    }]
                },
                options: {
                    responsive: true,
                    plugins: { legend: { display: false } },
                    scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
                }
            });

            // --- Lista: top médicos ---
            const contenedor = document.getElementById('top-medicos');
            if (!data.topMedicos || data.topMedicos.length === 0) {
                contenedor.innerHTML = '<p class="text-muted">Aún no hay citas atendidas registradas.</p>';
            } else {
                data.topMedicos.forEach((m, idx) => {
                    const pct = Math.max(10, parseInt(m.total) * 10);
                    const div = document.createElement('div');
                    div.style.cssText = 'display:flex; align-items:center; gap:0.75rem; margin-bottom:0.5rem;';
                    div.innerHTML =
                        `<span style="width:1.5rem; font-weight:700; color:var(--theme-text-muted);">#${idx + 1}</span>` +
                        `<span style="min-width:12rem;">${m.nombre}</span>` +
                        `<div style="flex:1; background:var(--theme-border); border-radius:6px; overflow:hidden;">` +
                        `<div style="width:${pct}%; background:linear-gradient(90deg,#38bdf8,#34d399); height:1.5rem;"></div></div>` +
                        `<span style="font-weight:700;">${m.total}</span>`;
                    contenedor.appendChild(div);
                });
            }
        })
        .catch(err => {
            console.error('Error al cargar estadísticas:', err);
            document.querySelector('.main-content').insertAdjacentHTML('beforeend',
                '<div class="alert alert-error"><i class="ph ph-warning"></i> No se pudieron cargar las estadísticas.</div>');
        });
</script>
</body>
</html>
