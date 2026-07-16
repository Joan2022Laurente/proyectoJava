<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Posta Médica Jesús Oropeza Chonta — Sistema de Citas Médicas. Agenda tu cita con nuestros especialistas de forma rápida, segura y 100% online.">
    <title>Posta Médica Jesús Oropeza Chonta — Sistema de Citas Médicas</title>

    <!-- Google Fonts: DM Sans + Playfair Display -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=DM+Sans:opsz,wght@9..40,300;9..40,400;9..40,500;9..40,600;9..40,700&family=Playfair+Display:wght@600;700&display=swap" rel="stylesheet">

    <!-- Phosphor Icons -->
    <script src="https://unpkg.com/@phosphor-icons/web@2.1.1/src/index.js" type="module"></script>

    <!-- Custom Stylesheet -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">

    <!-- Apply theme BEFORE render to avoid flash -->
    <script>
        (function() {
            var stored = localStorage.getItem('theme');
            var prefersDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
            var theme = stored || (prefersDark ? 'dark' : 'light');
            if (theme === 'dark') {
                document.documentElement.setAttribute('data-theme', 'dark');
            }
        })();
    </script>
</head>
<body class="landing-page">

    <!-- ═══════════════════════════════════════════════════
         NAVEGACIÓN
         ═══════════════════════════════════════════════════ -->
    <nav class="landing-nav" role="navigation" aria-label="Navegación principal">
        <a class="landing-logo" href="${pageContext.request.contextPath}/" aria-label="Inicio Posta Médica">
            <div class="landing-logo-icon">
                <ph-icon name="heartbeat" weight="fill"></ph-icon>
            </div>
            <span>Posta Médica <strong>Jesús Oropeza Chonta</strong></span>
        </a>

        <div class="landing-nav-actions">
            <button id="theme-toggle" class="theme-btn" aria-label="Cambiar tema" title="Cambiar entre modo claro y oscuro">
                <span class="theme-btn-icon light-icon">&#9790;</span>
                <span class="theme-btn-icon dark-icon">&#9728;</span>
            </button>
            <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary btn-sm">Iniciar Sesión</a>
            <a href="${pageContext.request.contextPath}/registro" class="btn btn-primary btn-sm">
                Registrarse
            </a>
        </div>
    </nav>

    <!-- ═══════════════════════════════════════════════════
         HERO SECTION
         ═══════════════════════════════════════════════════ -->
    <section class="landing-hero">
        <div class="landing-hero-content">
            <div class="landing-badge">
                <span class="landing-badge-dot"></span>
                Servicio público de salud — Puente Piedra, Lima
            </div>
            <h1 class="landing-title">
                Tu salud es<br>
                <span class="landing-title-accent">nuestra prioridad</span>
            </h1>
            <p class="landing-subtitle">
                Gestiona tus citas médicas de manera rápida, segura y sin complicaciones.
                Elige a tu especialista de confianza y reserva tu turno en pocos pasos.
            </p>
            <div class="landing-ctas">
                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-lg">
                    <i class="ph ph-calendar-check"></i>
                    Agendar una Cita
                </a>
                <a href="${pageContext.request.contextPath}/registro" class="btn btn-outline btn-lg">
                    <i class="ph ph-user-plus"></i>
                    Crear una Cuenta
                </a>
            </div>

            <!-- Trusted badges -->
            <div class="landing-trust">
                <div class="trust-item">
                    <i class="ph ph-shield-check"></i>
                    <span>Sistema seguro</span>
                </div>
                <div class="trust-divider"></div>
                <div class="trust-item">
                    <i class="ph ph-clock"></i>
                    <span>Disponible 24/7</span>
                </div>
                <div class="trust-divider"></div>
                <div class="trust-item">
                    <i class="ph ph-users-three"></i>
                    <span>+5 especialidades</span>
                </div>
            </div>
        </div>

        <div class="landing-hero-visual">
            <div class="hero-card-preview">
                <div class="hero-card-header">
                    <div class="hero-card-dot red"></div>
                    <div class="hero-card-dot yellow"></div>
                    <div class="hero-card-dot green"></div>
                    <span class="hero-card-title">Sistema de Citas</span>
                </div>
                <div class="hero-card-body">
                    <div class="hero-stat-row">
                        <div class="hero-stat">
                            <div class="hero-stat-num">24</div>
                            <div class="hero-stat-label">Citas hoy</div>
                        </div>
                        <div class="hero-stat">
                            <div class="hero-stat-num">5</div>
                            <div class="hero-stat-label">Especialistas</div>
                        </div>
                        <div class="hero-stat">
                            <div class="hero-stat-num">98%</div>
                            <div class="hero-stat-label">Satisfacción</div>
                        </div>
                    </div>
                    <div class="hero-appointment">
                        <div class="hero-appt-icon">
                            <i class="ph ph-stethoscope"></i>
                        </div>
                        <div class="hero-appt-info">
                            <strong>Próxima cita</strong>
                            <span>Dr. García — Medicina General</span>
                            <span class="hero-appt-time">Hoy, 10:30 AM</span>
                        </div>
                        <span class="hero-appt-badge">Confirmada</span>
                    </div>
                    <div class="hero-appointment hero-appt-muted">
                        <div class="hero-appt-icon">
                            <i class="ph ph-baby"></i>
                        </div>
                        <div class="hero-appt-info">
                            <strong>Próxima cita</strong>
                            <span>Lic. Torres — Niño Sano CRED</span>
                            <span class="hero-appt-time">Mañana, 8:00 AM</span>
                        </div>
                        <span class="hero-appt-badge hero-appt-badge--pending">Pendiente</span>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- ═══════════════════════════════════════════════════
         FEATURES SECTION
         ═══════════════════════════════════════════════════ -->
    <section class="landing-features-section">
        <div class="landing-section-container">
            <div class="landing-section-header">
                <h2>¿Por qué usar nuestro sistema?</h2>
                <p>Diseñado para pacientes y profesionales de salud de la Posta Médica</p>
            </div>

            <div class="landing-features-grid">
                <div class="feature-card">
                    <div class="feature-card-icon feature-icon--blue">
                        <i class="ph ph-calendar-check"></i>
                    </div>
                    <h3>Agendamiento 24/7</h3>
                    <p>Reserva, reprograma o cancela tus citas médicas en cualquier momento, de manera 100% online. Sin colas, sin esperas.</p>
                </div>

                <div class="feature-card">
                    <div class="feature-card-icon feature-icon--teal">
                        <i class="ph ph-stethoscope"></i>
                    </div>
                    <h3>Médicos Especialistas</h3>
                    <p>Contamos con profesionales altamente calificados en Medicina General, Control Prenatal, Vacunación, Psicología y CRED.</p>
                </div>

                <div class="feature-card">
                    <div class="feature-card-icon feature-icon--green">
                        <i class="ph ph-shield-check"></i>
                    </div>
                    <h3>Seguridad y Confianza</h3>
                    <p>Tus datos médicos y de citas se gestionan bajo estrictas medidas de seguridad y privacidad. Tu información está protegida.</p>
                </div>

                <div class="feature-card">
                    <div class="feature-card-icon feature-icon--purple">
                        <i class="ph ph-device-mobile"></i>
                    </div>
                    <h3>Citas a Domicilio</h3>
                    <p>¿No puedes desplazarte? Solicita una consulta médica a domicilio o por videollamada desde la comodidad de tu hogar.</p>
                </div>

                <div class="feature-card">
                    <div class="feature-card-icon feature-icon--orange">
                        <i class="ph ph-bell-ringing"></i>
                    </div>
                    <h3>Sin Complicaciones</h3>
                    <p>Interface simple e intuitiva. Regístrate, elige tu especialista, selecciona fecha y hora, y ¡listo! Tu cita está agendada.</p>
                </div>

                <div class="feature-card">
                    <div class="feature-card-icon feature-icon--red">
                        <i class="ph ph-chart-line-up"></i>
                    </div>
                    <h3>Historial Completo</h3>
                    <p>Accede a todo tu historial de citas, con estados, médicos atendidos y posibilidad de reprogramar fácilmente.</p>
                </div>
            </div>
        </div>
    </section>

    <!-- ═══════════════════════════════════════════════════
         CTA SECTION
         ═══════════════════════════════════════════════════ -->
    <section class="landing-cta-section">
        <div class="landing-section-container landing-cta-content">
            <div class="landing-cta-icon">
                <i class="ph ph-hospital"></i>
            </div>
            <h2>¿Listo para agendar tu cita?</h2>
            <p>Únete a los cientos de pacientes que ya gestionan su salud de forma digital. Es gratis, rápido y seguro.</p>
            <div class="landing-ctas">
                <a href="${pageContext.request.contextPath}/registro" class="btn btn-primary btn-lg">
                    <i class="ph ph-user-plus"></i>
                    Crear Cuenta Gratis
                </a>
                <a href="${pageContext.request.contextPath}/login" class="btn btn-outline-white btn-lg">
                    Ya tengo cuenta — Iniciar Sesión
                </a>
            </div>
        </div>
    </section>

    <!-- ═══════════════════════════════════════════════════
         FOOTER
         ═══════════════════════════════════════════════════ -->
    <footer class="landing-footer">
        <div class="landing-footer-inner">
            <div class="landing-footer-brand">
                <i class="ph ph-heartbeat"></i>
                <span>Posta Médica Jesús Oropeza Chonta</span>
            </div>
            <p>&copy; 2026 Posta Médica Jesús Oropeza Chonta. Puente Piedra, Lima, Perú. Todos los derechos reservados.</p>
        </div>
    </footer>

    <!-- Theme Toggle Script -->
    <script>
        (function() {
            var btn = document.getElementById('theme-toggle');
            if (!btn) return;

            function applyTheme(theme) {
                if (theme === 'dark') {
                    document.documentElement.setAttribute('data-theme', 'dark');
                    document.body.setAttribute('data-theme', 'dark');
                } else {
                    document.documentElement.removeAttribute('data-theme');
                    document.body.removeAttribute('data-theme');
                }
            }

            btn.addEventListener('click', function() {
                var current = document.documentElement.getAttribute('data-theme');
                var next = current === 'dark' ? 'light' : 'dark';
                localStorage.setItem('theme', next);
                applyTheme(next);
            });
        })();
    </script>

</body>
</html>
