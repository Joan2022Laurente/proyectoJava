# INFORME DE PRUEBAS
## DIVISIÓN DE CONTROL DE CALIDAD

---

## I. DATOS GENERALES

* **Analista de Calidad:** Joan J.
* **Fecha de Informe:** 09/07/2026
* **Nombre del Sistema:** Sistema de Agendamiento de Citas Médicas — Posta Médica Jesús Oropeza Chonta
* **Nombre del Documento:** Informe de Pruebas Funcionales — Avance PF3 (CitasMedicas v1.0-SNAPSHOT)

---

## II. ALCANCE DE LA PRUEBA

*Defina detalladamente el propósito de las pruebas y enumere con precisión los módulos, componentes o funcionalidades que forman parte del alcance actual de la evaluación.*

El presente documento tiene como objetivo evaluar el sistema **CitasMedicas** desarrollado por **Equipo de Ingeniería de Software — Posta Médica Jesús Oropeza Chonta**, enfocándose en los siguientes módulos funcionales:
* **Módulo 1:** Registro de Pacientes (`/registro` — `RegistroServlet.java`)
* **Módulo 2:** Autenticación / Login de Usuarios (`/login` — `LoginServlet.java`)
* **Módulo 3:** Agendamiento, Cancelación y Reprogramación de Citas (`/citas` — `CitaServlet.java`)
* **Módulo 4:** Panel de Administración — Gestión de Médicos y Citas (`/admin` — `MedicoServlet.java`)

---

## III. DETALLE DE LA PRUEBA (ASPECTOS TÉCNICOS)

*Nota: En caso de que esta sección no sea requerida por el tipo de prueba (ej. pruebas puramente funcionales de caja negra), marcar explícitamente como **"No se hace"**.*

### 1. Aspectos Técnicos
* **1.1 Relación de archivos que conforman el Pase:**

  **Capa Controller (Servlets Jakarta EE):** `LoginServlet.java`, `RegistroServlet.java`, `CitaServlet.java`, `MedicoServlet.java`, `DashboardPacienteServlet.java`, `DashboardMedicoServlet.java`, `ReporteServlet.java`, `LogoutServlet.java`, `EncodingFilter.java`

  **Capa DAO:** `ConexionDB.java`, `UsuarioDAO.java`, `MedicoDAO.java`, `CitaDAO.java`

  **Capa Model:** `Usuario.java`, `Paciente.java`, `Medico.java`, `Cita.java`

  **Capa Util:** `ValidadorUtil.java`, `LoggerUtil.java`, `ReporteExcelUtil.java`, `EmailUtil.java`

  **Vistas (JSP):** `login.jsp`, `registro.jsp`, `index.jsp`, `dashboard-paciente.jsp`, `dashboard-medico.jsp`, `dashboard-admin.jsp`, `agendar-cita.jsp`, `mis-citas.jsp`, `error.jsp`

  **Recursos:** `sql/schema.sql`, `sql/schemaV2.sql`, `src/main/resources/database.properties`, `src/main/resources/reports/ticket-cita.jrxml`, `pom.xml`

* **1.2 Compilación y ejecución del programa del pase:** El proyecto se importa en **NetBeans IDE** como proyecto Maven Web Application (detecta automáticamente el `pom.xml`). Se despliega en **Apache Tomcat 10** con Context Path `/CitasMedicas`. URL de acceso: `http://localhost:8080/CitasMedicas/`.
* **1.3 Instrucciones de Compilación específicas:**
    ```bash
    # Pre-requisito: PostgreSQL corriendo con BD "citas_medicas" creada
    psql -U postgres -d citas_medicas -f sql/schema.sql

    # Compilar y empaquetar el WAR con Maven
    mvn clean package -f pom.xml

    # Artefacto resultante: target/CitasMedicas.war
    # Desplegar en Tomcat 10: copiar a $CATALINA_HOME/webapps/
    ```
* **1.4 Gestión de Directorios y Permisos:** Los archivos de log (`.log`) generados por Logback se almacenan en `logs/sistema-citas.log`, relativo al directorio de trabajo de Tomcat (`$CATALINA_HOME`). La carpeta `logs/` debe existir con permisos de escritura para el proceso Tomcat. Las credenciales de base de datos se gestionan en `src/main/resources/database.properties` (protegido de acceso HTTP por `WEB-INF/`).
* **1.5 Validación final de Compilación:** Verificar en la consola Maven/NetBeans que no exista `BUILD FAILURE`. Confirmar que Tomcat muestre el proyecto activo y que `http://localhost:8080/CitasMedicas/login` cargue sin error 404/500.

---

## IV. PRUEBAS FUNCIONALES Y CASOS DE USO

*Esta sección contiene el núcleo de las evidencias de las pruebas ejecutadas, estructuradas por requerimiento e historia de usuario (H.U.).*

### IV.1. Requerimiento 1: Registro de Pacientes

| Nro. | H.U. Asociado | Requisito Funcional | Descripción Detallada |
| :--- | :--- | :--- | :--- |
| 1 | H.U. 01 | Registro de Pacientes | Se requiere que el sistema permita que un ciudadano se registre como paciente ingresando: correo, contraseña (mín. 6 caracteres con confirmación), nombre, apellido, DNI (8 dígitos), teléfono opcional (9 dígitos, inicio en 9) y fecha de nacimiento. El backend valida con `ValidadorUtil.java` (Apache Commons Lang + Google Guava) y verifica duplicados de correo y DNI antes de insertar. |

#### Evidencia Fotográfica y Flujo Visual:

1. **Formulario de Registro de Paciente (`/registro`):**
   * *Descripción de la Pantalla:* Formulario web accesible públicamente (sin sesión requerida) que solicita: Nombre, Apellido, DNI, Correo electrónico, Teléfono (opcional), Fecha de Nacimiento, Contraseña y Confirmación de Contraseña. Las validaciones del lado del servidor se ejecutan en `RegistroServlet.doPost()`. En caso de error (ej. DNI ya registrado), el formulario se reenvía con el mensaje descriptivo del campo inválido. Al completarse exitosamente, redirige a `login?mensaje=registro-exitoso`.
   * *Captura de Pantalla:* `[Insertar Imagen: Formulario_Registro_Paciente.png]`

2. **Mensaje de Éxito en Login tras Registro:**
   * *Descripción de la Pantalla:* Vista de `login.jsp` mostrando el banner de éxito: *"Cuenta creada exitosamente. Ahora puede iniciar sesión."* (clase CSS `alert alert-success` con ícono Phosphor `ph-check-circle`). En caso de error (correo ya registrado), el formulario de registro muestra el mensaje de error inline.
   * *Captura de Pantalla:* `[Insertar Imagen: Registro_Exito_Banner.png]`

---

### IV.2. Requerimiento 2: Autenticación / Login Multi-Rol

| Nro. | H.U. Asociado | Requisito Funcional | Descripción Detallada |
| :--- | :--- | :--- | :--- |
| 2 | H.U. 02 | Login con redirección automática por rol | Se requiere que el sistema valide correo y contraseña (hasheada con SHA-256 en `UsuarioDAO.hashSHA256()`), cree sesión HTTP con atributos `usuarioId`, `usuarioRol`, `usuarioCorreo`, y redirija automáticamente: PACIENTE → `/dashboard-paciente`, MÉDICO → `/citas?accion=agenda-medico`, ADMIN → `/admin?accion=citas`. La sesión expira a los 30 minutos de inactividad. |

#### Evidencia Fotográfica y Flujo Visual:
* *Descripción de la Pantalla:* Tarjeta centrada (`auth-card`) sobre fondo clínico minimalista. Encabezado con ícono hospitalario Phosphor (`ph-hospital`) en azul cielo, título *"Jesús Oropeza Chonta"* y subtítulo *"Posta Médica — Puente Piedra, Lima"*. Campos limpios para `Correo electrónico` y `Contraseña` (enmascarada), botón `Iniciar Sesión` y enlace a `Regístrese aquí`. Botón de cambio de tema (modo oscuro/claro) en esquina superior derecha con ícono `ph-moon`.
   * *Captura de Pantalla:* `[Insertar Imagen: Login_Interfaz.png]`

---

### IV.3. Requerimiento 3: Agendamiento, Cancelación y Reprogramación de Citas

| Nro. | H.U. Asociado | Requisito Funcional | Descripción Detallada |
| :--- | :--- | :--- | :--- |
| 3 | H.U. 03 | Agendamiento de cita con validación de conflictos | Se requiere que el paciente autenticado pueda agendar una cita seleccionando especialidad (Guava `ImmutableList` de 5 opciones), médico (cargado dinámicamente via AJAX), fecha, hora (horarios ocupados bloqueados via AJAX a `/citas?accion=horariosOcupados`) y tipo (PRESENCIAL/VIRTUAL/DOMICILIO). El DAO verifica conflicto de horario y duplicado de especialidad en el mismo día. |

#### Evidencia Fotográfica y Flujo Visual:

1. **Formulario de Agendamiento (`/citas?accion=agendar`):**
   * *Descripción de la Pantalla:* Formulario interactivo con selección dinámica: el paciente elige especialidad del `<select>` poblado por `ValidadorUtil.ESPECIALIDADES_DISPONIBLES`; el sistema llama via AJAX a `/citas?accion=medicos-por-especialidad` para poblar el selector de médicos; al elegir médico y fecha, AJAX consulta los horarios ocupados y los deshabilita. Incluye campo de observaciones opcional. Al agendar exitosamente redirige a `mis-citas?exito=cita-agendada`.
   * *Captura de Pantalla:* `[Insertar Imagen: Formulario_Agendar_Cita.png]`

2. **Historial de Citas del Paciente (`/citas?accion=mis-citas`):**
   * *Descripción de la Pantalla:* Vista `mis-citas.jsp` que lista todas las citas del paciente (cargadas por `CitaDAO.getCitasPorPaciente()`). Incluye filtro por estado (CONFIRMADA, CANCELADA, ATENDIDA, REPROGRAMADA). Cada fila muestra: fecha, hora, médico, especialidad, tipo y estado. Las citas CONFIRMADA presentan botones *"Cancelar"* y *"Reprogramar"*. Existe botón *"Imprimir Ticket PDF"* que invoca `CitaServlet → imprimirTicket()` → JasperReports → `ticket-cita-{id}.pdf`.
   * *Captura de Pantalla:* `[Insertar Imagen: Mis_Citas_Historial.png]`

---

### IV.4. Requerimiento 4: Panel de Administración — Gestión de Médicos y Citas

| Nro. | H.U. Asociado | Requisito Funcional | Descripción Detallada |
| :--- | :--- | :--- | :--- |
| 4 | H.U. 04 | Panel de Admin con gestión de médicos y reporte Excel | Se requiere que el ADMIN pueda: (a) visualizar todas las citas con filtros por fecha y estado; (b) registrar nuevos médicos y activar/desactivar su disponibilidad. Al desactivar un médico, el sistema cancela sus citas pendientes y notifica a cada paciente via `EmailUtil`. Disponible también descarga de reporte Excel (`ReporteServlet` + Apache POI `poi-ooxml 5.2.3`). |

#### Evidencia Fotográfica y Flujo Visual (Caso Alternativo / Error):
* *Descripción de la Pantalla:* Si un usuario con rol PACIENTE o MÉDICO intenta acceder a `/admin`, `MedicoServlet` detecta el rol incorrecto, registra el evento con `LoggerUtil.accesoSinSesion()` y redirige a `login?error=sesion`. El sistema muestra en el banner de login: *"Su sesión ha expirado. Por favor inicie sesión nuevamente."*, impidiendo cualquier acceso no autorizado al panel de administración.
   * *Captura de Pantalla:* `[Insertar Imagen: Admin_Acceso_Denegado.png]`

---

### IV.5. PRUEBAS DE ACEPTACIÓN DE USUARIO (UAT)

* **Estado:** El pase de prueba **no requiere** de la aceptación formal o validación directa del usuario final en esta etapa académica.
* *Nota del informe:* "El pase de prueba no requiere de aceptación de usuario en el entorno de pruebas local (`localhost:8080/CitasMedicas`). Se recomienda ejecutar UAT con usuarios reales de la Posta Médica antes del despliegue en producción."

---

## V. OBSERVACIONES REPORTADAS (Caja de Hallazgos / Bugs)

*En esta sección se listan los errores, comportamientos inesperados, vulnerabilidades o defectos de diseño encontrados durante la ejecución de las pruebas, acompañados de su respectiva evidencia visual.*

### Hallazgo 1: Validación Client-Side Mínima — Uso de `alert()` Nativo en Login
* **Descripción del Defecto:** El formulario de login (`login.jsp`) implementa una validación JavaScript que usa un `alert()` nativo del navegador al intentar enviar el formulario con campos vacíos: `alert('Por favor complete todos los campos.')`. No realiza validación del formato del correo en el cliente ni proporciona feedback visual inline (resaltado de campo, mensaje debajo del input). Aunque el servidor (`LoginServlet`) valida correctamente con `ValidadorUtil.esCorreoValido()`, la experiencia de usuario del lado del cliente es básica y dependiente de cuadros de diálogo nativos del browser, inconsistentes con el sistema de alertas CSS (`alert alert-error`) ya implementado en el resto de la aplicación.
* **Evidencia Visual:**
    * *Descripción:* Captura del navegador mostrando el cuadro de alerta nativo de JavaScript al intentar enviar el formulario de login con campos vacíos, en lugar de un mensaje de error integrado en el diseño de la interfaz.
    * *Captura de Pantalla:* `[Insertar Imagen: Hallazgo_Alert_Nativo_Login.png]`

### Hallazgo 2: `EmailUtil.java` sin Implementación Real (Stub Vacío)
* **Descripción del Defecto:** La clase `util/EmailUtil.java` contiene el método `enviarCorreoCancelacionPorDeshabilitacion()`, invocado por `MedicoServlet` al desactivar un médico para notificar a los pacientes afectados. Sin embargo, no existe ninguna dependencia de librería de email (`jakarta.mail` / `javax.mail`) declarada en `pom.xml`, lo que indica que `EmailUtil` es un stub vacío o placeholder. Los pacientes **no reciben notificación real** cuando su cita es cancelada por desactivación del médico, constituyendo una **falla silenciosa** que el sistema no reporta como error.
* **Evidencia Visual:**
    * *Descripción:* Vista del `pom.xml` sin dependencia `jakarta.mail`, y `EmailUtil.java` (1,473 bytes) con implementación stub, mientras `MedicoServlet.procesarToggleDisponibilidad()` la invoca esperando un envío real de correos electrónicos.
    * *Captura de Pantalla:* `[Insertar Imagen: Hallazgo_EmailUtil_Stub.png]`

---

## VI. CONCLUSIÓN

En síntesis, el sistema **CitasMedicas** presenta una arquitectura MVC bien estructurada y un backend robusto para la gestión integral de citas médicas en la Posta Médica Jesús Oropeza Chonta. Los flujos principales (registro con validación multicapa, login multi-rol, agendamiento con verificación AJAX de horarios, historial de citas, panel de administración y generación de ticket PDF con JasperReports) **funcionan correctamente en el happy path**. La aplicación de principios SOLID (SRP en utilidades, OCP en `ValidadorUtil`, DIP en la inicialización de DAOs en `init()`) y el uso de librerías estándar (Apache Commons Lang, Google Guava, Logback, Apache POI) elevan la calidad técnica del código. No obstante, **se identifican dos hallazgos** que deben ser atendidos antes de un despliegue en producción: la ausencia de feedback visual integrado en el cliente y la implementación stub de `EmailUtil`, que deja sin efecto las notificaciones a pacientes ante cancelaciones masivas por desactivación de médicos.

---

## VII. RECOMENDACIONES

1. **Reemplazar `alert()` por Validación Inline en el Frontend:** Desarrollar funciones JavaScript que resalten visualmente los campos con error (borde rojo, mensaje debajo del campo) en todos los formularios (`login.jsp`, `registro.jsp`, `agendar-cita.jsp`), eliminando el uso de `alert()` nativo en favor de los componentes de alerta CSS (`alert alert-error`) ya existentes en el sistema de estilos del proyecto.
2. **Implementar `EmailUtil` con Jakarta Mail:** Agregar la dependencia `jakarta.mail` en `pom.xml` e implementar el envío real de correos en `EmailUtil.enviarCorreoCancelacionPorDeshabilitacion()`. Configurar las credenciales SMTP en un archivo de propiedades separado (`mail.properties`) fuera del WAR para garantizar que los pacientes sean notificados efectivamente ante cancelaciones por desactivación del médico.
3. **Agregar Pruebas Unitarias con JUnit 5:** Incorporar la dependencia `junit-jupiter` en `pom.xml` y crear pruebas unitarias para `ValidadorUtil`, `CitaDAO` y `UsuarioDAO`. Las validaciones de `ValidadorUtil` son especialmente candidatas, ya que contienen lógica crítica de negocio (formato correo, DNI, teléfono, especialidades válidas) que actualmente solo se verifica en integración.

---

## VIII. MEJORAS IMPLEMENTADAS — AVANCE PF4 (CitasMedicas v1.1)

*Esta sección documenta las nuevas implementaciones realizadas en el ciclo de mejora continua posterior al Avance PF3, dando respuesta directa a las observaciones y recomendaciones del informe anterior.*

---

### VIII.1. Implementación Real de Notificaciones por Correo Electrónico

**Recomendación atendida:** Hallazgo 2 — `EmailUtil.java` sin implementación real (stub vacío).

**Descripción de la Mejora:**
Se reemplazó completamente el stub `EmailUtil.java` por el nuevo módulo `NotificacionDAO.java`, que implementa el envío real de correos HTML mediante **Jakarta Mail 2.1.2** + **Angus Mail 2.0.2** vía SMTP de Gmail con autenticación TLS (puerto 587). Las credenciales SMTP se externalizaron al archivo `src/main/resources/mail.properties`, fuera del código fuente, cumpliendo la recomendación de seguridad del informe PF3.

**Eventos cubiertos por notificación:**
| Evento | Destinatario | Template |
|:---|:---|:---|
| Registro de nuevo paciente | Paciente | Correo de bienvenida con nombre del sistema |
| Cita agendada exitosamente | Paciente | Detalle: médico, especialidad, fecha, hora, modalidad |
| Cita cancelada por deshabilitación del médico | Paciente | Nombre del médico, fecha y hora de la cita cancelada |

**Archivos modificados/creados:**
- `src/main/java/dao/NotificacionDAO.java` — Lógica de persistencia + envío SMTP real.
- `src/main/resources/mail.properties` — Credenciales SMTP externalizadas.
- `pom.xml` — Dependencias `jakarta.mail-api:2.1.2` y `angus-mail:2.0.2` agregadas.

**Resultado:** Los pacientes reciben correos HTML formateados de forma inmediata. El envío de correo está aislado con `try-catch` para no bloquear la operación principal en caso de fallo SMTP.

---

### VIII.2. Módulo de Estadísticas con Gráficos Interactivos

**Recomendación atendida:** Nueva funcionalidad solicitada por el docente.

**Descripción de la Mejora:**
Se implementó un nuevo módulo de estadísticas accesible desde el panel de administrador en `/admin?accion=estadisticas`. El módulo consume datos en tiempo real desde la base de datos a través del nuevo `EstadisticaDAO.java` y los visualiza con **Chart.js** (CDN).

**Gráficos implementados:**
| Gráfico | Tipo | Datos |
|:---|:---|:---|
| Citas por Estado | Doughnut | CONFIRMADA, CANCELADA, ATENDIDA, REPROGRAMADA |
| Citas por Servicio | Barras verticales | Agrupado por especialidad médica |
| Tendencia de Citas (30 días) | Línea con área rellena | Citas por día en los últimos 30 días |

**Arquitectura:** El endpoint `/admin/estadisticas` (`EstadisticaServlet.java`) devuelve JSON puro. La vista JSP hace una llamada AJAX con `fetch()` al cargar la página y renderiza los gráficos dinámicamente, sin recargar la página.

**Archivos creados:**
- `src/main/java/controller/EstadisticaServlet.java`
- `src/main/java/dao/EstadisticaDAO.java`
- Sección `estadisticas` en `dashboard-admin.jsp`

---

### VIII.3. Ampliación del Formulario de Registro de Médicos

**Recomendación atendida:** Solicitud del docente de agregar más datos al registrar un médico.

**Descripción de la Mejora:**
El formulario de registro de médicos en el panel de administrador fue ampliado con campos adicionales y validaciones tanto en frontend como backend.

**Campos nuevos agregados:**
| Campo | Tipo | Validación |
|:---|:---|:---|
| N° de Colegiatura (CMP) | Texto alfanumérico | 4-10 caracteres, sin espacios, no duplicado en BD |
| Especialidad / Servicio | Select dinámico | Cargado desde tabla `servicio` en PostgreSQL |
| Teléfono | Tel (9 dígitos) | Regex `^9\d{8}$` |

**Validación de unicidad:** Se implementó `ColegiaturaDAO.existeCodigo()` que verifica en la base de datos que el número CMP no esté registrado antes de insertar el médico, devolviendo un mensaje de error descriptivo al administrador.

**Archivos modificados:**
- `src/main/java/controller/MedicoServlet.java`
- `src/main/java/dao/ColegiaturaDAO.java` (nuevo)
- `src/main/java/util/ValidadorUtil.java` — Método `esColegiaturaValida()` agregado.
- `src/main/webapp/dashboard-admin.jsp`

---

### VIII.4. Sistema de Horarios Centralizado (Gestión desde el Administrador)

**Recomendación atendida:** Nueva funcionalidad para mejorar la experiencia operativa.

**Descripción de la Mejora:**
Se rediseñó el flujo de gestión de horarios. Anteriormente, cada médico debía generar su propia agenda semanal de forma manual desde su panel individual. Este proceso era propenso a olvidos, causando que los pacientes vieran siempre "No hay horarios disponibles este día".

**Nuevo flujo implementado:**
1. El Administrador pulsa el botón **"Generar Horarios del Mes"** en el panel de Estadísticas.
2. El sistema ejecuta `HorarioDAO.generarMesMasivo()`, que recorre todos los médicos con estado `ACTIVO` y crea automáticamente slots de 30 minutos para los próximos 30 días (L-S), en dos turnos:
   - **Mañana:** 08:00 a 13:00
   - **Tarde:** 14:00 a 17:00
3. La inserción usa `WHERE NOT EXISTS` para evitar duplicados si se ejecuta varias veces.
4. El médico ya no necesita administrar su agenda; en su panel visualiza una tabla de estado (LIBRE / OCUPADO) de sus turnos del día seleccionado.

**Archivos modificados:**
- `src/main/java/dao/HorarioDAO.java` — Nuevos métodos `generarMesMasivo()`, `listarTodosSlotsDia()`.
- `src/main/java/controller/MedicoServlet.java` — Nuevo case `generar-horarios-masivo`.
- `src/main/webapp/dashboard-admin.jsp` — Botón de generación masiva.
- `src/main/webapp/dashboard-medico.jsp` — Tabla de estado del horario (reemplaza formulario).

---

### VIII.5. Pruebas Unitarias con JUnit 5 — ValidadorUtil

**Recomendación atendida:** Recomendación 3 del Informe PF3 — Pruebas unitarias con JUnit 5.

**Descripción de la Mejora:**
Se incorporó la dependencia `junit-jupiter:5.10.0` (scope `test`) en `pom.xml` y el plugin `maven-surefire-plugin:3.2.5` para su ejecución automática con `mvn test`. Se creó la clase `ValidadorUtilTest.java` con cobertura completa de `ValidadorUtil`.

**Resultado de ejecución (`mvn test`):**
```
[INFO] Tests run: 51, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Casos de prueba implementados (51 en total):**
| Clase Anidada (@Nested) | Método Testeado | Tests |
|:---|:---|:---|
| `NoEstaVacioTest` | `noEstaVacio()` | 4 |
| `EsCorreoValidoTest` | `esCorreoValido()` | 10 (parametrizados) |
| `EsDniValidoTest` | `esDniValido()` | 7 (parametrizados) |
| `EsTelefonoValidoTest` | `esTelefonoValido()` | 6 (parametrizados) |
| `EsContrasenaValidaTest` | `esContrasenaValida()` | 3 |
| `EsColegiaturaValidaTest` | `esColegiaturaValida()` | 8 (parametrizados) |
| `EsTipoCitaValidoTest` | `esTipoCitaValido()` | 10 (parametrizados) |
| `ContrasenasCoinscidenTest` | `contrasenasCoinsciden()` | 3 |

**Archivo creado:**
- `src/test/java/util/ValidadorUtilTest.java`

---

### VIII.6. Validación Inline en el Frontend — Eliminación de `alert()` Nativo

**Recomendación atendida:** Recomendación 1 del Informe PF3 — Reemplazar `alert()` por validación inline.

**Descripción de la Mejora:**
Se reemplazó el `alert()` nativo de `login.jsp` por un sistema de validación visual integrado al diseño. El nuevo sistema JavaScript:

1. **Muestra mensajes de error** directamente debajo del campo inválido con color rojo (`var(--color-error)`), consistente con el sistema de alertas CSS del proyecto.
2. **Valida el formato del correo** en el cliente (regex `^[^\s@]+@[^\s@]+\.[^\s@]+$`) antes de enviar el formulario.
3. **Limpia los errores** automáticamente cuando el usuario empieza a corregir el campo (`addEventListener('input', ...)`).
4. **No usa `alert()`** en ninguna parte del flujo de validación.

**Archivo modificado:**
- `src/main/webapp/login.jsp` — Bloque `<script>` al final del archivo.

---

### VIII.7. Corrección de Bugs Críticos de la Base de Datos

**Descripción de la Mejora:**
Durante el proceso de pruebas de integración se identificaron y corrigieron dos bugs críticos que impedían el funcionamiento normal del sistema:

**Bug 1 — Secuencias PostgreSQL desincronizadas:**
La inserción de datos de prueba con IDs explícitos en `schemaV3.sql` no actualizaba las secuencias SERIAL, causando `ERROR: llave duplicada viola restricción de unicidad «usuario_pkey»` al registrar nuevos usuarios. Se corrigió con llamadas `SELECT setval(...)` al final del script SQL.

**Bug 2 — Horarios no disponibles por restricción UNIQUE:**
La tabla `cita` tenía `id_horario INT NOT NULL UNIQUE`, lo que impedía que un slot de horario cuya cita había sido cancelada pudiera ser reutilizado (el registro cancelado seguía ocupando el constraint único). Se eliminó la restricción y se corrigió `CitaDAO.existeConflicto()` para filtrar solo citas `CONFIRMADA` o `REPROGRAMADA`.

**Archivos modificados:**
- `sql/schemaV3.sql`
- `src/main/java/dao/CitaDAO.java`
- Base de datos `posta_medica`: `ALTER TABLE cita DROP CONSTRAINT cita_id_horario_key`

