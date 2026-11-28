# corpaliv-backend – Microservicios de CorpalivMobile

> DSY1105 Desarrollo de Aplicaciones Móviles · Evaluación Parcial 4 · DuocUC

- Repositorio del backend: <https://github.com/benjamin-encina/corpaliv-backend>
- Repositorio de la app: <https://github.com/Vania-Bustos-Fuentealba/CorpalivMobile>

**Contenido:** [1. Nombre del proyecto](#1-nombre-del-proyecto) · [2. Integrantes](#2-integrantes) · [3. Funcionalidades](#3-funcionalidades) · [4. Endpoints utilizados](#4-endpoints-utilizados) · [5. Pasos para ejecutar](#5-pasos-para-ejecutar)

---

## 1. Nombre del proyecto

**corpaliv-backend**: backend de **CorpalivMobile – Plataforma de Impacto Social y Vinculación Empresarial**.
Tres microservicios **Spring Boot 3.5 (Java 21)** que dan inicio de sesión, oportunidades y aportes a la app Android
de CORPALIV, la Escuela Especial Jean Van Dijk y Alba Lab.

---

## 2. Integrantes

| Integrante | GitHub | Aporte principal |
|------------|--------|------------------|
| **Benjamín Encina** | `benjamin-encina` | Estructura de los 3 microservicios, seguridad JWT, base de datos (H2, MySQL/MariaDB, `init.sql`), pruebas y cobertura JaCoCo de `auth` y `oportunidades` |
| **Vania Bustos Fuentealba** | `Vania-Bustos-Fuentealba` | Pruebas de `aportes-service`, documentación de variables de entorno y README verificado en su PC |

Historial de `main`:

| Commit | Fecha | Autor | Aporte |
|--------|-------|-------|--------|
| `c1676b0` | 18-11-2026 | Benjamín | Estructura inicial de los microservicios |
| `b8db18e` | 18-11-2026 | Benjamín | Backend con pruebas de base de datos |
| `e887e26` | 27-11-2026 | Benjamín | Establecimiento del proyecto, pruebas y versión 1 |

> ⏳ **Pendiente del equipo** (solo ustedes pueden completarlo):
> - Agregar a la tabla los PR de Vania cuando se mergeen: pruebas de `aportes-service`, variables de entorno y README probado (revisa y mergea Benjamín).
> - Tablero de Trello (RNF-10): `PENDIENTE: pegar aquí la URL pública del tablero`.

---

## 3. Funcionalidades

| Microservicio | Puerto | Qué resuelve en la app |
|---------------|--------|------------------------|
| `auth-service` | **8083** | Inicio de sesión del administrador. Emite un token JWT (HS256) con el rol de la cuenta |
| `oportunidades-service` | **8081** | CRUD de las oportunidades que muestra la pantalla Oportunidades. Lectura pública, escritura solo administrador |
| `aportes-service` | **8082** | Registro de aportes de personas y empresas y de postulaciones a programas, y su gestión en el Dashboard: listar, filtrar, resumen, marcar como contactado, editar y eliminar |

- **Seguridad:** `oportunidades` y `aportes` verifican el JWT con el mismo secreto que `auth`. Son públicos solo
  `GET /api/oportunidades/**` y `POST /api/aportes`; todo lo demás exige rol **ADMINISTRADOR** (`401` sin token, `403` con otro rol).
- **Validaciones** (iguales a las del formulario de la app): RUN/RUT por formato, correo, teléfono chileno, frecuencia
  obligatoria para personas que aportan, y giro, dirección, representante y su RUT obligatorios para empresas. Los
  errores vuelven en JSON con el detalle por campo.
- **Base de datos:** cada servicio tiene la suya. H2 en archivo por defecto (sin instalar nada) o MySQL/MariaDB con el perfil `mysql`/`mariadb`.
- **Datos iniciales:** al iniciar se crean las tablas, la cuenta de administrador y dos oportunidades de ejemplo.
- **Capas:** `controller → service → repository → model`, con DTOs, manejo global de errores (`exception/`) y `security/`.

---

## 4. Endpoints utilizados

### 4.1 Microservicios

**auth-service** · `http://localhost:8083`

| Método | Ruta | Acceso | Descripción |
|--------|------|--------|-------------|
| POST | `/api/auth/login` | Público | Body `{correo, clave}` → token y datos de la sesión |
| GET | `/api/auth/me` | Token | Datos de la cuenta autenticada |

**oportunidades-service** · `http://localhost:8081`

| Método | Ruta | Acceso | Descripción |
|--------|------|--------|-------------|
| GET | `/api/oportunidades` | Público | Lista (filtro opcional `?categoria=`) |
| GET | `/api/oportunidades/{id}` | Público | Detalle |
| POST | `/api/oportunidades` | Admin | Crear (`201`) |
| PUT | `/api/oportunidades/{id}` | Admin | Actualizar |
| DELETE | `/api/oportunidades/{id}` | Admin | Eliminar (`204`) |

**aportes-service** · `http://localhost:8082`

| Método | Ruta | Acceso | Descripción |
|--------|------|--------|-------------|
| POST | `/api/aportes` | Público | Aporte (persona o empresa) o postulación (`"motivo": "POSTULACION"`; sin `motivo` se asume `APORTE`) (`201`) |
| GET | `/api/aportes` | Admin | Lista (filtros `?tipo=PERSONA\|EMPRESA` y `?motivo=APORTE\|POSTULACION`) |
| GET | `/api/aportes/resumen` | Admin | Totales: total, aportes, postulaciones, personas, empresas, pendientes |
| GET | `/api/aportes/{id}` | Admin | Detalle |
| PUT | `/api/aportes/{id}` | Admin | Actualizar |
| PATCH | `/api/aportes/{id}/estado` | Admin | Body `{"estado": "CONTACTADO" \| "PENDIENTE"}` |
| DELETE | `/api/aportes/{id}` | Admin | Eliminar (`204`) |

Ejemplos listos para ejecutar en [`docs/endpoints.http`](docs/endpoints.http) y la colección Postman `docs/CorpalivApp.postman_collection.json`.

### 4.2 API externa

**JSONPlaceholder** (`https://jsonplaceholder.typicode.com/`), endpoint **`GET /posts`**. La consume la app
directamente con un cliente Retrofit propio (`ExternalApiClient`, sin token JWT) en la pantalla `ExternalPostScreen`;
no pasa por estos microservicios.

---

## 5. Pasos para ejecutar

Probado en Windows con PowerShell. Puertos: **8083** (auth), **8081** (oportunidades), **8082** (aportes) y **3307** solo si usas MySQL en Docker.

### 5.1 Instalar JDK 21 y Maven 3.9+

1. **JDK 21** (no 24: el proyecto compila con `java.version` 21):
   ```powershell
   winget install EclipseAdoptium.Temurin.21.JDK
   ```
2. **Maven** (`winget install Apache.Maven` **no existe**, se instala a mano):
   1. Descargar `apache-maven-3.9.x-bin.zip` desde <https://maven.apache.org/download.cgi>.
   2. Descomprimir en `C:\apache-maven` (debe quedar `C:\apache-maven\bin\mvn.cmd`).
   3. *Editar las variables de entorno del sistema* › `Path` › *Nuevo* › `C:\apache-maven\bin`.
3. **`JAVA_HOME` en ruta corta, sin espacios.** Si `mvn` responde *«No se esperaba Files\Eclipse en este momento»*,
   es porque `JAVA_HOME` apunta a `C:\Program Files\Eclipse Adoptium\...` y los espacios rompen `mvn.cmd`. Usa la
   ruta corta 8.3 (ajusta la carpeta a la versión que instalaste):
   ```powershell
   cmd /c 'for /d %I in ("C:\Program Files\Eclipse Adoptium\jdk-21*") do @echo %~sI'
   # Muestra algo como C:\PROGRA~1\ECLIPS~1\JDK-21~1 ; copia TU salida en la línea siguiente
   setx JAVA_HOME "C:\PROGRA~1\ECLIPS~1\JDK-21~1"
   ```
   Otra opción es instalar o copiar el JDK en una carpeta sin espacios (por ejemplo `C:\Java\jdk-21`) y apuntar `JAVA_HOME` ahí.
4. Cerrar y abrir PowerShell, y comprobar:
   ```powershell
   java -version   # debe decir 21
   mvn -v          # debe decir Apache Maven 3.9.x y Java version: 21
   ```

### 5.2 Clonar

```powershell
git clone https://github.com/benjamin-encina/corpaliv-backend.git
cd corpaliv-backend
```

### 5.3 Levantar los 3 servicios con H2 (por defecto)

Abre **tres terminales** en la raíz del repositorio, una por servicio, y déjalas abiertas:

```powershell
cd auth-service;          mvn spring-boot:run   # terminal 1, puerto 8083
cd oportunidades-service; mvn spring-boot:run   # terminal 2, puerto 8081
cd aportes-service;       mvn spring-boot:run   # terminal 3, puerto 8082
```

Cada servicio usa H2 en archivo (carpeta `data/`, persiste entre reinicios). La primera ejecución descarga
dependencias y tarda unos minutos; está listo cuando aparece `Started ...Application`.

### 5.4 Alternativa: MySQL en Docker

1. Levantar la base (se publica en el puerto **3307** del PC; `docker/init.sql` crea las tres bases y el usuario de desarrollo la primera vez):
   ```powershell
   docker compose --profile mysql up -d mysql      # o: --profile mariadb up -d mariadb
   ```
2. En **cada** una de las tres terminales, definir el puerto antes de iniciar el servicio:
   ```powershell
   $env:DB_PORT = "3307"; cd auth-service;          mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
   $env:DB_PORT = "3307"; cd oportunidades-service; mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
   $env:DB_PORT = "3307"; cd aportes-service;       mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
   ```
   La conexión también se ajusta con `DB_HOST`, `DB_USER` y `DB_PASSWORD`. `docker compose down -v` borra los datos.

### 5.5 Comprobar

```powershell
curl.exe http://localhost:8081/api/oportunidades
curl.exe -X POST http://localhost:8083/api/auth/login -H "Content-Type: application/json" -d '{\"correo\":\"admin@corpaliv.cl\",\"clave\":\"admin\"}'
```

**Cuenta de demostración:** `admin@corpaliv.cl` / `admin` (solo entorno académico). Se cambia con `ADMIN_CORREO`,
`ADMIN_CLAVE` y `ADMIN_NOMBRE`; el secreto del token con `JWT_SECRET`, que debe ser el mismo en los tres servicios.
No guardes secretos reales en el repositorio: usa variables de entorno.

### 5.6 Conectar la app

| Dónde corre la app | Host |
|--------------------|------|
| Emulador de Android Studio | `10.0.2.2` (valor por defecto de la app, no hay que configurar nada) |
| Celular físico (misma Wi-Fi) | IP del PC (`ipconfig`) con `-Pcorpaliv.backendHost=<IP>`, y abrir los puertos 8081–8083 en el firewall |

### 5.7 Pruebas y cobertura

```powershell
cd auth-service;          mvn verify   # pruebas + JaCoCo (≥ 80 %)
cd oportunidades-service; mvn verify
cd aportes-service;       mvn test
```

Informe HTML: `<servicio>\target\site\jacoco\index.html`.

### 5.8 Problemas frecuentes

| Síntoma | Solución |
|---------|----------|
| `No se esperaba Files\Eclipse en este momento` | `JAVA_HOME` con espacios: usar la ruta corta (paso 5.1.3) |
| `mvn` no se reconoce | Falta `C:\apache-maven\bin` en `Path`, o no se reabrió la terminal |
| Error de compilación con `release 21` o versión de clase | Se está usando otro JDK (por ejemplo 24): `java -version` y `mvn -v` deben decir 21 |
| `Port 808x was already in use` | Ya hay una instancia corriendo: cerrar esa terminal o `Get-NetTCPConnection -LocalPort 8081` para ver el proceso |
| `Communications link failure` con MySQL | Falta `$env:DB_PORT = "3307"` en esa terminal o el contenedor no está arriba (`docker ps`) |
| La app en el emulador no conecta | Usar `10.0.2.2`, no `localhost`, y tener los 3 servicios encendidos |
