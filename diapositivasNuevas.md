# Diapositivas Nuevas — Avance PF4
## Sistema de Citas Médicas — Posta Jesús Oropeza Chonta

> **Instrucción para la IA que elaborará las diapositivas:**
> Este archivo describe diapositivas NUEVAS para insertar en un PowerPoint ya existente.
> El estilo visual debe ser moderno, limpio, con fondo oscuro azul-petróleo o degradado azul/índigo,
> tipografía blanca y detalles en azul cielo o verde menta.
> Cada diapositiva tiene: TÍTULO, CONTENIDO PRINCIPAL e ÍCONO/ELEMENTO VISUAL sugerido.

---

## DIAPOSITIVA 1 — Portada de Nuevas Mejoras

**Título principal:** Avance PF4 — Nuevas Implementaciones

**Subtítulo:** Mejoras aplicadas al Sistema CitasMedicas v1.1 en respuesta al informe de pruebas PF3

**Elemento visual sugerido:**
- Ícono de flecha hacia arriba con engranaje (mejora continua)
- Fondo degradado azul oscuro a índigo
- Chip: "v1.0 → v1.1"

---

## DIAPOSITIVA 2 — Resumen de Mejoras

**Título:** ¿Qué mejoramos respecto al PF3?

**Contenido (checklist):**
1. ✉️ Correo real con Jakarta Mail — stub reemplazado por notificaciones reales
2. 📊 Módulo de Estadísticas — gráficos interactivos en el panel admin
3. 👨‍⚕️ Registro de médicos ampliado — Colegiatura CMP, especialidad, teléfono
4. 🗓️ Horarios centralizados — admin genera agendas en 1 clic para todos
5. 🧪 Pruebas JUnit 5 — 51 tests unitarios, 0 fallos
6. ✅ Validación inline — sin alert() nativos, mensajes integrados al diseño
7. 🐛 Corrección de bugs críticos — secuencias PostgreSQL y restricción UNIQUE

---

## DIAPOSITIVA 3 — Notificaciones por Correo Real

**Título:** De Stub a Sistema Real: Jakarta Mail

**Antes (PF3):** EmailUtil.java vacío → pacientes NO recibían correos → falla silenciosa

**Después (PF4):** NotificacionDAO.java → Jakarta Mail 2.1.2 + Angus Mail → SMTP Gmail TLS 587 → credenciales en mail.properties

**Eventos cubiertos:**
- Registro → bienvenida al paciente
- Cita agendada → confirmación con detalles
- Cita cancelada por médico → aviso de cancelación

**Visual:** dos columnas rojo/verde, ícono de sobre con check

---

## DIAPOSITIVA 4 — Módulo de Estadísticas

**Título:** Estadísticas en Tiempo Real con Chart.js

**Tres gráficos:**
- Doughnut: Citas por Estado (CONFIRMADA / CANCELADA / ATENDIDA)
- Barras: Citas por Especialidad
- Línea: Tendencia de citas en los últimos 30 días

**Arquitectura:** endpoint /admin/estadisticas devuelve JSON → JSP hace fetch() → Chart.js renderiza sin recargar

**Visual:** mockup del panel con 3 gráficos en tarjetas glassmorphism

---

## DIAPOSITIVA 5 — Registro de Médicos Ampliado

**Título:** Formulario de Médicos: Más Datos, Más Validaciones

**Antes:** solo nombre, apellido y correo, sin validación de código

**Después (campos nuevos):**
- N° de Colegiatura CMP (regex 4-10 alfanum, unicidad en BD)
- Especialidad (select dinámico desde PostgreSQL)
- Teléfono (9 dígitos, empieza con 9)

**Visual:** formulario con campos nuevos resaltados en verde, ícono de tarjeta médica

---

## DIAPOSITIVA 6 — Horarios Centralizados

**Título:** Gestión de Horarios: 1 Clic para Todo el Mes

**Problema:** médicos olvidaban generar su agenda → paciente veía "No hay horarios disponibles"

**Solución (flujo 3 pasos):**
1. Admin pulsa "Generar Horarios del Mes"
2. Sistema crea slots Mañana 8-13 + Tarde 14-17, L-S, 30 días, sin duplicados
3. Paciente ve horarios disponibles al instante

**Nuevo rol del médico:** solo consulta el estado de sus turnos (LIBRE 🟢 / OCUPADO 🔴)

**Visual:** diagrama de flujo 3 cajas + mini tabla de turnos con badges de color

---

## DIAPOSITIVA 7 — Pruebas Unitarias JUnit 5

**Título:** Testing: 51 Pruebas Unitarias, 0 Fallos

**Cobertura de ValidadorUtil:**
- noEstaVacio(): 4 tests
- esCorreoValido(): 10 tests (parametrizados)
- esDniValido(): 7 tests
- esTelefonoValido(): 6 tests
- esContrasenaValida(): 3 tests
- esColegiaturaValida(): 8 tests
- esTipoCitaValido(): 10 tests
- contrasenasCoinsciden(): 3 tests
- TOTAL: 51 tests | 0 fallos | BUILD SUCCESS

**Visual:** terminal oscuro con output verde, contador grande "51 / 51 ✅"

---

## DIAPOSITIVA 8 — Validación Inline y Bugs Corregidos

**Título:** UX Mejorado y Bugs Críticos Corregidos

**Validación inline (izquierda):**
- PF3: alert('Por favor complete los campos.')
- PF4: mensaje rojo debajo del campo inválido, se limpia al escribir, valida formato de correo

**Bugs corregidos (derecha):**
- Bug 1: "Llave duplicada" al registrarse → secuencias SERIAL desincronizadas → fix: setval() en schemaV3.sql
- Bug 2: Horarios siempre "no disponibles" → UNIQUE constraint en cita.id_horario → fix: DROP CONSTRAINT + filtro en CitaDAO

**Visual:** comparativa de código izquierda, tarjetas de bug con check verde derecha

---

## DIAPOSITIVA 9 — Conclusión PF4

**Título:** Sistema más Robusto, Funcional y Probado

**Comparativa PF3 vs PF4:**
- Correos: 0 stub → 3 eventos reales ✅
- Tests: 0 → 51 (0 fallos) ✅
- Gráficos: 0 → 3 Chart.js ✅
- Bugs BD: 2 activos → 0 pendientes ✅
- Validación frontend: alert() → Inline CSS ✅
- Horarios: Manual (médico) → Centralizado (admin) ✅

**Frase de cierre:**
"Cada mejora responde directamente al informe PF3, demostrando un ciclo de mejora continua."

**Visual:** tabla rojo/verde, badge "Avance PF4 — Completado ✅"
