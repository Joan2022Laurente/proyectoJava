# 🏥 Sistema de Agendamiento de Citas Médicas
**Posta Médica Jesús Oropeza Chonta — Puente Piedra, Lima, Perú**

---

## 📋 Descripción

Sistema web Java Full Stack que digitaliza el proceso de agendamiento de citas médicas de la Posta Médica Jesús Oropeza Chonta, eliminando las colas presenciales desde las 5:00 a.m.

**Tecnologías:** Java 17 · Servlets Jakarta EE · JSP · PostgreSQL · Apache Tomcat 10 · Maven

---

## 🗄️ Paso 1 — Configurar la Base de Datos (PostgreSQL)

### Prerequisitos
- PostgreSQL 15 o superior instalado y en ejecución
- Usuario `postgres` con contraseña `admin` (o ajustar `database.properties`)

### Crear la base de datos y ejecutar el schema

```sql
-- Conectarse a PostgreSQL como superusuario
psql -U postgres

-- Crear la base de datos
CREATE DATABASE citas_medicas ENCODING 'UTF8';

-- Salir
\q

-- Ejecutar el schema con datos de prueba
psql -U postgres -d citas_medicas -f sql/schema.sql
```

**Verificar la carga de datos:**
```sql
psql -U postgres -d citas_medicas
SELECT correo, rol FROM usuarios;
```

### Ajustar credenciales (si son distintas)
Edite `src/main/resources/database.properties`:
```properties
db.host=localhost
db.port=5432
db.name=citas_medicas
db.user=postgres
db.password=admin    # ← cambie aquí si su contraseña es diferente
```

---

## 🖥️ Paso 2 — Importar en NetBeans

1. Abra **NetBeans IDE** (recomendado 17 o superior)
2. Menú: **File → Open Project**
3. Navegue hasta la carpeta `CitasMedicas/`
4. NetBeans detectará automáticamente el `pom.xml` → seleccione el proyecto
5. Clic en **Open Project**
6. Espere a que Maven descargue las dependencias (primera vez puede tardar varios minutos)
7. Verifique que no haya errores en la pestaña **Output**

> **Nota:** Si NetBeans no reconoce el proyecto como Maven Web Application, haga clic derecho en el proyecto → **Customize → Categories → Sources** y confirme que el Source/Binary Format sea Java 17.

---

## 🚀 Paso 3 — Configurar Apache Tomcat 10

### Agregar Tomcat en NetBeans
1. Menú: **Tools → Servers → Add Server**
2. Seleccione **Apache Tomcat or TomEE**
3. Navegue hasta la carpeta de instalación de Tomcat 10
4. Clic en **Next** → **Finish**

### Asociar el servidor al proyecto
1. Clic derecho en el proyecto `CitasMedicas`
2. **Properties → Run**
3. En **Server**, seleccione el Tomcat 10 recién configurado
4. **Context Path:** `/CitasMedicas`
5. Clic en **OK**

### Ejecutar el proyecto
1. Clic derecho en el proyecto → **Run** (o F6)
2. NetBeans compilará, empaquetará el WAR y lo desplegará en Tomcat
3. El navegador se abrirá automáticamente en: `http://localhost:8080/CitasMedicas/`

---

## 👥 Credenciales de Usuarios de Prueba

La contraseña de todos los usuarios de prueba es: **`admin123`**

| Rol | Correo | Contraseña | Descripción |
|-----|--------|-----------|-------------|
| **ADMIN** | `admin@posta.pe` | `admin123` | Administrador del sistema |
| **MÉDICO** | `dr.garcia@posta.pe` | `admin123` | Dr. Carlos García — Medicina General |
| **MÉDICO** | `dr.torres@posta.pe` | `admin123` | Dra. Sandra Torres — Psicología |
| **MÉDICO** | `dr.flores@posta.pe` | `admin123` | Dr. Roberto Flores — Control Prenatal |
| **PACIENTE** | `juan.perez@gmail.com` | `admin123` | Juan Pérez López — DNI 45678901 |
| **PACIENTE** | `maria.lopez@gmail.com` | `admin123` | María López Gutiérrez — DNI 52341678 |

> **Nota técnica:** Las contraseñas se almacenan con hash SHA-256. El hash de `admin123` es `240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a`. Si necesita cambiar las contraseñas, use la clase `UsuarioDAO.hashSHA256()`.

---

## 📁 Estructura del Proyecto

```
CitasMedicas/
├── pom.xml                         ← Dependencias Maven
├── sql/
│   └── schema.sql                  ← Script completo BD PostgreSQL
├── src/main/
│   ├── java/
│   │   ├── model/                  ← Entidades (Usuario, Paciente, Medico, Cita)
│   │   ├── dao/                    ← Acceso a datos (ConexionDB, UsuarioDAO, MedicoDAO, CitaDAO)
│   │   ├── controller/             ← Servlets Jakarta EE (6 servlets + 2 auxiliares)
│   │   └── util/                   ← Utilidades (LoggerUtil, ValidadorUtil, ReporteExcelUtil)
│   ├── resources/
│   │   ├── database.properties     ← Configuración BD
│   │   └── logback.xml             ← Configuración de logs
│   └── webapp/
│       ├── WEB-INF/web.xml         ← Configuración de la aplicación web
│       ├── css/styles.css          ← Estilos (minimalista clínico profesional)
│       ├── index.jsp               ← Redirige a login
│       ├── login.jsp               ← Inicio de sesión
│       ├── registro.jsp            ← Registro de pacientes
│       ├── dashboard-paciente.jsp  ← Panel del paciente
│       ├── dashboard-medico.jsp    ← Agenda del médico
│       ├── dashboard-admin.jsp     ← Panel de administración
│       ├── agendar-cita.jsp        ← Formulario de agendamiento
│       ├── mis-citas.jsp           ← Historial de citas del paciente
│       └── error.jsp               ← Página de error genérica
└── logs/
    └── sistema-citas.log           ← Generado automáticamente al ejecutar
```

---

## 🔗 URLs Principales

| URL | Descripción | Acceso |
|-----|------------|--------|
| `/CitasMedicas/` | Página de inicio (→ login) | Público |
| `/CitasMedicas/login` | Inicio de sesión | Público |
| `/CitasMedicas/registro` | Registro de paciente | Público |
| `/CitasMedicas/dashboard-paciente` | Panel del paciente | PACIENTE |
| `/CitasMedicas/citas?accion=agendar` | Agendar cita | PACIENTE |
| `/CitasMedicas/citas?accion=mis-citas` | Historial de citas | PACIENTE |
| `/CitasMedicas/citas?accion=agenda-medico` | Agenda del día | MÉDICO |
| `/CitasMedicas/admin?accion=citas` | Todas las citas | ADMIN |
| `/CitasMedicas/admin?accion=medicos` | Gestión de médicos | ADMIN |
| `/CitasMedicas/reporte` | Descarga Excel | ADMIN |
| `/CitasMedicas/logout` | Cerrar sesión | Autenticado |

---

## 🛠️ Librerías Utilizadas

| Librería | Versión | Uso en el código |
|----------|---------|-----------------|
| `jakarta.servlet-api` | 6.0.0 | Base de todos los Servlets |
| `postgresql` | 42.6.0 | Driver JDBC en `ConexionDB.java` |
| `logback-classic` | 1.4.11 | Logs en `LoggerUtil.java` (5+ puntos) |
| `poi-ooxml` | 5.2.3 | Excel en `ReporteExcelUtil.java` |
| `commons-lang3` | 3.13.0 | Validaciones en `ValidadorUtil.java` |
| `guava` | 32.1.2-jre | `ImmutableList` de especialidades |
| `jakarta.servlet.jsp.jstl` | 3.0.0 | Soporte JSTL en JSPs |

---

## 🏗️ Principios de Arquitectura Implementados

| Principio | Dónde se aplica |
|-----------|----------------|
| **MVC** | Models sin lógica · DAOs con SQL · Servlets sin HTML · JSPs sin lógica |
| **DAO** | `ConexionDB`, `UsuarioDAO`, `MedicoDAO`, `CitaDAO` — SQL centralizado |
| **S (SRP)** | `ReporteExcelUtil` solo genera Excel · `LoggerUtil` solo loguea |
| **O (OCP)** | `ValidadorUtil` extensible sin modificar métodos existentes |
| **D (DIP)** | DAOs inyectados en `init()` de cada Servlet, no con `new` en `doPost()` |
| **Guava** | `ImmutableList.of(...)` para especialidades disponibles (thread-safe) |
| **Commons** | `StringUtils`, `StringUtils.isNumeric()`, `WordUtils` en validaciones |

---

## 📊 Logs Generados (Logback)

Los logs se escriben en `logs/sistema-citas.log` y en consola:

- ✅ **INFO:** Login exitoso, cita agendada, cita cancelada, reporte descargado
- ⚠️ **WARN:** Login fallido, horario ocupado, acceso sin sesión, acceso no autorizado
- ❌ **ERROR:** Errores de BD, excepciones no controladas

---

## ⚠️ Solución de Problemas Comunes

| Problema | Solución |
|----------|---------|
| `Connection refused` al BD | Verificar que PostgreSQL esté corriendo y las credenciales en `database.properties` |
| Error 404 en rutas | Verificar que el Context Path en NetBeans sea `/CitasMedicas` |
| `ClassNotFoundException: org.postgresql.Driver` | Ejecutar `mvn clean install` para descargar dependencias |
| Logs no aparecen | Verificar que la carpeta `logs/` exista en el directorio de trabajo de Tomcat |
| Caracteres especiales rotos | Asegurarse de que PostgreSQL y la BD usen encoding UTF-8 |

---

*Sistema desarrollado para uso académico — Ingeniería de Software · Java Full Stack*
