# PROMPT FOR AI AGENT — Migrate CitasMedicas to the new `posta_medica` schema


> **Note on language:** The project itself — code comments, variable/table/column names, JSP UI text, database schema, everything — is in **Spanish**, and must stay in Spanish. Do not translate table names, class names, UI strings, or SQL to English. This prompt is in English only so the person giving the instructions can read it comfortably; all actual output (code, SQL, UI copy) should remain in Spanish, matching the existing codebase conventions.

---

## PROJECT CONTEXT

I have a Jakarta EE web system (Servlets + JSP + DAO + Maven, deployed on Tomcat 10) called **CitasMedicas**, for the Posta Médica Jesús Oropeza Chonta. It currently runs against an older, simpler PostgreSQL schema (`citas_medicas`). I designed a new, more complete schema (`posta_medica`, attached below) that **is not implemented in the app yet**. I need to migrate the code to use this new data model, without over-engineering it: this is a university capstone project, not a real product, so prioritize that it **compiles, works, and looks complete**, not architectural perfection.

Work in phases. At the end of each phase, tell me which files you touched and wait for my confirmation before moving to the next one.

---

## NEW SCHEMA (source of truth)

```sql
-- =========================================
-- CREACIÓN DE LA BASE DE DATOS
-- =========================================
-- En PostgreSQL este comando debe ejecutarse por separado
-- (no puede ir en el mismo script que los CREATE TABLE).
-- Ver nota al final sobre cómo conectarte a ella.

CREATE DATABASE posta_medica;

-- =========================================
-- TABLA USUARIO
-- =========================================
CREATE TABLE usuario (
    id_usuario SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    contraseña VARCHAR(255) NOT NULL,
    rol VARCHAR(30) NOT NULL,
    fecha_registro DATE NOT NULL,
    estado VARCHAR(20) NOT NULL
);

-- =========================================
-- TABLA SERVICIO
-- =========================================
CREATE TABLE servicio (
    id_servicio SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT
);

-- =========================================
-- TABLA COLEGIATURA
-- =========================================
CREATE TABLE colegiatura (
    id_colegiatura SERIAL PRIMARY KEY,
    codigo_colegiatura VARCHAR(20) NOT NULL UNIQUE,
    fecha_emision DATE,
    estado VARCHAR(20) NOT NULL
);

-- =========================================
-- TABLA PACIENTE
-- =========================================
CREATE TABLE paciente (
    id_paciente SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL UNIQUE,
    dni VARCHAR(8) NOT NULL UNIQUE,
    telefono VARCHAR(15) NOT NULL,
    direccion VARCHAR(200),
    fecha_nacimiento DATE NOT NULL,
    sexo VARCHAR(15) NOT NULL,

    CONSTRAINT fk_paciente_usuario
    FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario)
);

-- =========================================
-- TABLA MEDICO
-- =========================================
CREATE TABLE medico (
    id_medico SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL UNIQUE,
    id_servicio INT NOT NULL,
    id_colegiatura INT NOT NULL UNIQUE,
    telefono VARCHAR(15) NOT NULL,
    estado VARCHAR(30) NOT NULL,

    CONSTRAINT fk_medico_usuario
    FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario),

    CONSTRAINT fk_medico_servicio
    FOREIGN KEY (id_servicio)
    REFERENCES servicio(id_servicio),

    CONSTRAINT fk_medico_colegiatura
    FOREIGN KEY (id_colegiatura)
    REFERENCES colegiatura(id_colegiatura)
);

-- =========================================
-- TABLA ADMINISTRADOR
-- =========================================
CREATE TABLE administrador (
    id_admin SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL UNIQUE,
    cargo VARCHAR(100) NOT NULL,

    CONSTRAINT fk_admin_usuario
    FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario)
);

-- =========================================
-- TABLA HORARIO
-- =========================================
CREATE TABLE horario (
    id_horario SERIAL PRIMARY KEY,
    id_medico INT NOT NULL,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    disponibilidad VARCHAR(20) NOT NULL,

    CONSTRAINT fk_horario_medico
    FOREIGN KEY (id_medico)
    REFERENCES medico(id_medico)
);

-- =========================================
-- TABLA CITA
-- =========================================
CREATE TABLE cita (
    id_cita SERIAL PRIMARY KEY,
    id_paciente INT NOT NULL,
    id_medico INT NOT NULL,
    id_horario INT NOT NULL UNIQUE,
    modalidad VARCHAR(20) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    motivo TEXT,
    fecha_registro TIMESTAMP NOT NULL,

    CONSTRAINT fk_cita_paciente
    FOREIGN KEY (id_paciente)
    REFERENCES paciente(id_paciente),

    CONSTRAINT fk_cita_medico
    FOREIGN KEY (id_medico)
    REFERENCES medico(id_medico),

    CONSTRAINT fk_cita_horario
    FOREIGN KEY (id_horario)
    REFERENCES horario(id_horario)
);

-- =========================================
-- TABLA NOTIFICACION
-- =========================================
CREATE TABLE notificacion (
    id_notificacion SERIAL PRIMARY KEY,
    id_cita INT NOT NULL,
    mensaje TEXT NOT NULL,
    fecha_envio TIMESTAMP NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    estado VARCHAR(20) NOT NULL,

    CONSTRAINT fk_notificacion_cita
    FOREIGN KEY (id_cita)
    REFERENCES cita(id_cita)
);

-- =========================================
-- TABLA CONSULTA_VIRTUAL
-- =========================================
CREATE TABLE consulta_virtual (
    id_consulta SERIAL PRIMARY KEY,
    id_cita INT NOT NULL UNIQUE,
    enlace_meet VARCHAR(255) NOT NULL,
    plataforma VARCHAR(50) NOT NULL,
    estado VARCHAR(20) NOT NULL,

    CONSTRAINT fk_consulta_cita
    FOREIGN KEY (id_cita)
    REFERENCES cita(id_cita)
);

-- =========================================
-- TABLA AUSENCIA_MEDICO
-- =========================================
CREATE TABLE ausencia_medico (
    id_ausencia SERIAL PRIMARY KEY,
    id_medico INT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    motivo VARCHAR(200) NOT NULL,
    estado VARCHAR(20) NOT NULL,

    CONSTRAINT fk_ausencia_medico
    FOREIGN KEY (id_medico)
    REFERENCES medico(id_medico)
);

-- =========================================
-- TABLA ALERTA_CAPACIDAD
-- =========================================
CREATE TABLE alerta_capacidad (
    id_alerta SERIAL PRIMARY KEY,
    id_servicio INT NOT NULL,
    id_medico INT,
    fecha TIMESTAMP NOT NULL,
    mensaje TEXT NOT NULL,
    nivel VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL,

    CONSTRAINT fk_alerta_servicio
    FOREIGN KEY (id_servicio)
    REFERENCES servicio(id_servicio),

    CONSTRAINT fk_alerta_medico
    FOREIGN KEY (id_medico)
    REFERENCES medico(id_medico)
);

-- =========================================
-- TABLA HISTORIAL_ESTADO_CITA
-- =========================================
CREATE TABLE historial_estado_cita (
    id_historial SERIAL PRIMARY KEY,
    id_cita INT NOT NULL,
    id_usuario INT NOT NULL,
    estado_anterior VARCHAR(30) NOT NULL,
    estado_nuevo VARCHAR(30) NOT NULL,
    fecha_cambio TIMESTAMP NOT NULL,
    observacion TEXT,

    CONSTRAINT fk_historial_cita
    FOREIGN KEY (id_cita)
    REFERENCES cita(id_cita),

    CONSTRAINT fk_historial_usuario
    FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario)
);
```

Key new or changed tables compared to the old schema:
- `usuario` (`usuario` = user) — now the base table with `rol` (role), `estado` (status), `fecha_registro` (registration date).
- `servicio` (`servicio` = medical service/specialty) — specialties now live in the DB instead of a hardcoded list in `ValidadorUtil`.
- `colegiatura` (`colegiatura` = medical license/registration number) — a standalone table, 1-to-1 with `medico` (doctor), to validate that the license number is unique and has its own lifecycle (`estado`, `fecha_emision`).
- `paciente` (patient), `medico` (doctor), `administrador` (admin) — each references `usuario` via `id_usuario` (table-per-subtype inheritance pattern).
- `horario` (`horario` = schedule/time slot) — replaces any on-the-fly availability calculation; now a real slot table.
- `cita` (`cita` = appointment) — references `id_horario` (UNIQUE, meaning 1 slot = at most 1 appointment).
- `notificacion` (notification) — notification log (used for email sending).
- `consulta_virtual` (virtual consultation) — video call link for VIRTUAL-type appointments.
- `ausencia_medico` (doctor absence), `alerta_capacidad` (capacity alert), `historial_estado_cita` (appointment status history) — advanced management/audit features.

---

## PHASE 1 — Schema migration and data layer

**Goal:** get the app compiling and connecting to `posta_medica` without breaking anything, with the DAO layer updated.

1. Create `sql/schemaV3.sql` with the new schema content (the one pasted above). Don't delete `schema.sql` or `schemaV2.sql` — keep them as history.
2. Update `database.properties` to point to the `posta_medica` database.
3. Review and update the **Models** (`Usuario.java`, `Paciente.java`, `Medico.java`) to reflect the new fields. Create **new Models**: `Colegiatura.java` and `Servicio.java`.
4. Update the existing **DAOs** (`UsuarioDAO`, `MedicoDAO`, `CitaDAO`) so their INSERT/UPDATE/SELECT statements use the correct tables/columns from the new schema. Create:
   - `ServicioDAO.java` — basic CRUD for specialties (previously hardcoded).
   - `ColegiaturaDAO.java` — insert and validate uniqueness of `codigo_colegiatura`.
   - `HorarioDAO.java` — generate/query a doctor's availability slots.
5. In `ValidadorUtil.java`: **remove** the hardcoded `ImmutableList` of specialties and replace it with a call to `ServicioDAO.listarActivos()`. Cache it in memory (e.g. a static `Map` reloaded periodically or on context init) if you're worried about performance, but it's not required at this scope — a simple query is fine.

**Don't do yet:** schedule/slot business logic, email, or statistics. Just get it compiling with basic CRUD working against the new DB.

---

## PHASE 2 — Doctor registration with real data (license number, specialty, phone)

**Goal:** let an ADMIN register a doctor with all the info the new schema requires, not just name/email/password.

1. In the admin's doctor-registration form (`dashboard-admin.jsp` or wherever doctors are currently registered), add these fields:
   - Name, last name, email, password (same as base user)
   - **Specialty/service** — `<select>` populated from `ServicioDAO.listarActivos()`
   - **License number (colegiatura / CMP)** — text field, numeric-ish format. In `ValidadorUtil`, validate that it:
     - Isn't empty
     - Has a reasonable format (e.g. digits only, length between 4 and 10 characters — use a simple pattern, don't try to validate against the real Peruvian Medical College registry, that's out of scope)
     - Isn't a duplicate (`ColegiaturaDAO.existeCodigo()`)
   - Phone (9 digits, starts with 9 — same pattern already used for patients)
2. In the corresponding servlet (`MedicoServlet.java`, registration/creation method), the transaction should:
   ```
   1. INSERT into usuario (rol='MEDICO', estado='ACTIVO')
   2. INSERT into colegiatura (codigo_colegiatura, fecha_emision=today, estado='VIGENTE')
   3. INSERT into medico (id_usuario, id_servicio, id_colegiatura, telefono, estado='ACTIVO')
   ```
   Wrap these 3 INSERTs in a **real transaction** (`conn.setAutoCommit(false)` + `commit()`/`rollback()` in a catch block). This matters: if step 3 fails, you shouldn't end up with an orphaned `usuario` row with no associated doctor. This also gives you a good talking point for your defense — "ACID transaction handling."
3. When listing doctors in the admin panel, `JOIN` with `servicio` and `colegiatura` to show specialty and license number in the table, not just name/email.
4. Add simple client-side JS validation to make sure the license number has no spaces or odd characters before submitting the form.

---

## PHASE 3 — Real time slots instead of computed availability

**Goal:** use the `horario` table as the real source of slots, instead of calculating availability on the fly.

1. Either the ADMIN or the DOCTOR themselves (pick whichever fits your current flow better) can generate slots: date, start time, end time, initially marked `disponibilidad='LIBRE'` (available).
   - To avoid tedium: add a "Generate this week's schedule" button that creates 30-minute slots between a start and end time the doctor configures (e.g. 08:00–13:00 → 10 LIBRE slots).
2. When a patient books: the AJAX call you already have (`/citas?accion=horariosOcupados`) should now query `horario WHERE id_medico=? AND fecha=? AND disponibilidad='LIBRE'` instead of computing gaps against the `cita` table directly.
3. When creating an appointment:
   ```
   1. INSERT into cita (id_horario = the selected slot)
   2. UPDATE horario SET disponibilidad='OCUPADO' WHERE id_horario=?
   ```
   Also wrap in a transaction.
4. When cancelling an appointment:
   ```
   1. UPDATE cita SET estado='CANCELADA'
   2. UPDATE horario SET disponibilidad='LIBRE' WHERE id_horario=?
   3. INSERT into historial_estado_cita (estado_anterior, estado_nuevo, id_usuario of whoever made the change)
   ```
5. Every appointment status change (CONFIRMADA→CANCELADA, CONFIRMADA→REPROGRAMADA, CONFIRMADA→ATENDIDA) should insert a row into `historial_estado_cita`. This is cheap to implement (a `HistorialDAO.registrar()` method called from `CitaDAO` every time `estado` changes) and gives you free audit trail + a nice visual demo ("appointment timeline") in `mis-citas.jsp`.

---

## PHASE 4 — Real email sending (replaces the `EmailUtil` stub)

**Goal:** close Finding #2 from your own test report.

1. Add to `pom.xml`:
   ```xml
   <dependency>
       <groupId>jakarta.mail</groupId>
       <artifactId>jakarta.mail-api</artifactId>
       <version>2.1.2</version>
   </dependency>
   <dependency>
       <groupId>org.eclipse.angus</groupId>
       <artifactId>angus-mail</artifactId>
       <version>2.0.2</version>
   </dependency>
   ```
2. Create `src/main/resources/mail.properties` (kept outside the public WAR, same principle as `database.properties`):
   ```
   mail.smtp.host=smtp.gmail.com
   mail.smtp.port=587
   mail.usuario=your-email@gmail.com
   mail.password=app-password-generated-in-gmail
   ```
   **Important:** use a Gmail "app password" (Google Account → Security → App Passwords), never your real password. Mention this in the report as a security best practice.
3. Rewrite `EmailUtil.java` with real synchronous SMTP sending:
   ```java
   public class EmailUtil {
       public static boolean enviarCorreo(String destino, String asunto, String cuerpoHtml) {
           // load mail.properties, build a Session with an Authenticator,
           // build a MimeMessage, session.transport.send()
           // return true/false based on success, log with LoggerUtil on exception
       }
   }
   ```
   (Keep the method name and Spanish parameter names as-is — `destino`, `asunto`, `cuerpoHtml` — to match the rest of the codebase.)
4. Points where an email should fire (reuse the `notificacion` table to keep a record):
   - Successful patient registration → welcome email.
   - Appointment booked → confirmation with date/time/doctor.
   - Appointment cancelled (by the patient or due to doctor deactivation) → notice.
   - Appointment rescheduled → new date/time.
   For each one: first `INSERT into notificacion (tipo, mensaje, estado='PENDIENTE')`, then attempt to send, then `UPDATE notificacion SET estado='ENVIADO'` or `'FALLIDO'`. That way, even if the email fails (SMTP down, etc.), the appointment/registration itself doesn't break — email is a side effect, not something that should block the main transaction.
5. Don't implement a queue or automatic retries — out of scope. If sending fails, it just gets logged as `FALLIDO` in `notificacion` and the normal flow continues.

---

## PHASE 5 — Statistics panel for the ADMIN

**Goal:** a simple visual dashboard with Chart.js (CDN, no build steps) that feels complete during your defense.

1. Create `EstadisticaDAO.java` with these methods (all simple `GROUP BY` queries, nothing more sophisticated needed):
   - `citasPorEstado()` → for a pie chart (CONFIRMADA, CANCELADA, ATENDIDA, REPROGRAMADA)
   - `citasPorServicio()` → for a bar chart (most in-demand specialty)
   - `citasPorDiaUltimos30()` → for a line chart (booking trend)
   - `topMedicosPorCitasAtendidas(int limite)` → top 5

2. Optional but recommended (and a good point if your syllabus covers SQL views): create 2-3 `CREATE VIEW` statements in `schemaV3.sql` for the most repeated queries:
   ```sql
   CREATE VIEW vista_citas_por_estado AS
   SELECT estado, COUNT(*) AS total FROM cita GROUP BY estado;

   CREATE VIEW vista_citas_por_servicio AS
   SELECT s.nombre AS servicio, COUNT(c.id_cita) AS total
   FROM cita c
   JOIN medico m ON c.id_medico = m.id_medico
   JOIN servicio s ON m.id_servicio = s.id_servicio
   GROUP BY s.nombre;
   ```
   The DAO then just does `SELECT * FROM vista_citas_por_estado`.

3. Create `EstadisticaServlet.java` at `/admin/estadisticas` that assembles a simple JSON payload with the 4 datasets and returns it (`response.setContentType("application/json")`, build it by hand with a `StringBuilder` or use a lightweight library if you already have one in `pom.xml` — if not, don't add Jackson/Gson just for this; hand-building JSON for 4 small arrays is perfectly fine).
4. Create `dashboard-estadisticas.jsp` that:
   - Loads Chart.js from CDN (`https://cdn.jsdelivr.net/npm/chart.js`)
   - Does a `fetch('/admin/estadisticas')` on page load
   - Renders 4 charts: pie (statuses), bar (specialties), line (30-day trend), simple list (top doctors)
5. Add an "Estadísticas" link to the existing admin dashboard menu (keep the label in Spanish, matching the rest of the UI).

---

## ACCEPTANCE CRITERIA (final checklist)

- [ ] The app compiles and runs against `posta_medica` with no errors in the Tomcat/Maven console.
- [ ] An ADMIN can register a doctor with specialty + license number, and the transaction is atomic (fully succeeds or fully fails, never half-committed).
- [ ] The appointment-booking form's specialties come from the `servicio` table, not a hardcoded list.
- [ ] Available time slots come from the `horario` table, not an on-the-fly calculation.
- [ ] Every appointment status change is logged in `historial_estado_cita`.
- [ ] `EmailUtil` sends real emails (or at least fails gracefully and logs it if there's no SMTP connectivity in the test environment).
- [ ] The admin panel has a statistics view with at least 3 working charts.
- [ ] No new tables were added beyond what's already defined in the attached schema — scope is limited to what the DB already supports.

---

## NOTE FOR THE AGENT

Get each phase fully working before moving to the next. If anything about the schema is unclear (e.g. how to bulk-generate time slots), ask before assuming. Don't introduce new frameworks (React, Spring, etc.) — the project is plain Jakarta EE + Servlets + JSP, keep that architecture. And again: **all code, SQL, comments, and UI text must stay in Spanish** — only this instruction document is in English.