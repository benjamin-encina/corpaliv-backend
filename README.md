# CORPALIV – Backend (microservicios Spring Boot)

> DSY1105 Desarrollo de Aplicaciones Móviles · Evaluación Parcial 4 · DuocUC

Backend de **CorpalivApp**, la app Android (Kotlin + Jetpack Compose) para visibilizar las oportunidades de
colaboración y recibir aportes de personas y empresas para CORPALIV, la Escuela Jean Van Dijk y Alba Lab.

Repositorio de la app móvil: <https://github.com/Vania-Bustos-Fuentealba/CorpalivApp>

## 1. Nombre del proyecto

**CorpalivApp** – Plataforma de Impacto Social y Vinculación Empresarial (backend de microservicios).

## 2. Integrantes

> ✍️ **Completar a mano** (solo los integrantes del grupo pueden llenar estos datos).

| Integrante | Responsabilidad principal |
|------------|---------------------------|
| `<Nombre Apellido>` | `<ej: auth-service y aportes-service>` |
| `<Nombre Apellido>` | `<ej: oportunidades-service y pruebas>` |

Tablero de planificación (Trello, RNF-10): `<URL del tablero — completar a mano>`

## 3. Funcionalidades

Tres microservicios independientes, cada uno con su propia base de datos:

| Microservicio | Puerto | Qué resuelve en la app |
|---------------|--------|------------------------|
| `auth-service` | 8083 | Inicio de sesión del administrador (cuenta + rol "Administrador" del perfil). Emite un token JWT. |
| `oportunidades-service` | 8081 | CRUD de las oportunidades/proyectos que muestra la pantalla Oportunidades. Lectura pública, escritura solo administrador. |
| `aportes-service` | 8082 | Registro de aportes de personas y empresas y de postulaciones de personas a programas (formulario de la app), y su gestión en el Dashboard: listar, filtrar, resumen, marcar como contactado, editar y eliminar. |

**Seguridad:** `auth-service` firma un JWT (HS256) con el rol de la cuenta; los otros dos servicios lo verifican con el
mismo secreto. Son públicos solo `GET /api/oportunidades/**` y `POST /api/aportes` (el formulario lo usa cualquier
visitante). Todo lo demás exige un token de **ADMINISTRADOR**. Sin token responde `401` y con otro rol `403`.

**Validaciones** (equivalentes a las del formulario de la app): RUN/RUT solo por formato (`45678987-3` se acepta),
correo, teléfono chileno (`+569 12345678` para personas, `+56 123456789` para empresas), frecuencia obligatoria para
personas que aportan (una postulación no la necesita; las empresas solo pueden aportar) y giro, dirección, representante y su RUT obligatorios para empresas. Los errores vuelven en JSON con el
detalle por campo.

**Compatibilidad con la app:** `GET /api/oportunidades` devuelve los mismos campos que `OportunidadModel` y
`GET /api/aportes` los mismos que `RegistroGuardado`, por lo que Retrofit/Gson los lee sin cambios en los modelos.

## 4. Endpoints utilizados

### Microservicios propios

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
| POST | `/api/aportes` | Público | Registrar un aporte (persona o empresa) o una postulación a programa (persona, `"motivo": "POSTULACION"`). Sin `motivo` se asume `APORTE` (`201`) |
| GET | `/api/aportes` | Admin | Lista (filtros opcionales y combinables `?tipo=PERSONA\|EMPRESA` y `?motivo=APORTE\|POSTULACION`) |
| GET | `/api/aportes/resumen` | Admin | Totales: total, aportes, postulaciones, personas, empresas, pendientes |
| GET | `/api/aportes/{id}` | Admin | Detalle |
| PUT | `/api/aportes/{id}` | Admin | Actualizar |
| PATCH | `/api/aportes/{id}/estado` | Admin | Body `{estado: "CONTACTADO" \| "PENDIENTE"}` |
| DELETE | `/api/aportes/{id}` | Admin | Eliminar (`204`) |

Ejemplos listos para ejecutar: [`docs/endpoints.http`](docs/endpoints.http).

### API externa (consumida por la app vía Retrofit)

**JSONPlaceholder** (`https://jsonplaceholder.typicode.com/`), endpoint `GET /posts`. La app lo consume con un cliente
Retrofit propio (`ExternalApiClient`, sin el token JWT) y lo muestra en la pantalla `ExternalPostScreen` (opción
«API externa» del menú lateral). No pasa por estos microservicios.

## 5. Pasos para ejecutar

Requisitos: **JDK 21** y **Maven 3.9+** (o el soporte Maven de IntelliJ / VS Code). Para MariaDB/MySQL, además,
Docker Desktop (o un MySQL instalado). Puertos usados: **8081** (oportunidades), **8082** (aportes), **8083** (auth) y **3307** en el PC para la base de datos en Docker (dentro del contenedor sigue siendo 3306).

```powershell
git clone https://github.com/benjamin-encina/corpaliv-backend.git
cd corpaliv-backend
```

### 5.1 Opción rápida: H2 (sin instalar nada)

Abre **tres terminales** (PowerShell) en la raíz del repositorio y ejecuta una línea en cada una:

```powershell
cd auth-service;          mvn spring-boot:run     # puerto 8083
cd oportunidades-service; mvn spring-boot:run     # puerto 8081
cd aportes-service;       mvn spring-boot:run     # puerto 8082
```

Cada servicio usa **H2 en archivo** (carpeta `data/`, persiste entre reinicios). Al iniciar se crean las tablas, la
cuenta de administrador y las dos oportunidades iniciales.

### 5.2 Con MySQL o MariaDB (init.sql)

1. Levantar **una** base (ambas se publican en el puerto **3307** del PC para no chocar con un MySQL local en 3306; `docker/init.sql` se ejecuta solo la primera vez y crea
   `corpaliv_auth`, `corpaliv_oportunidades`, `corpaliv_aportes` y el usuario `corpaliv`/`corpaliv`):
   ```powershell
   docker compose --profile mysql up -d mysql        # perfil de Spring: mysql
   # o bien:
   docker compose --profile mariadb up -d mariadb    # perfil de Spring: mariadb
   ```
   Con un MySQL ya instalado en el PC, ejecuta `docker/init.sql` como root (`mysql -u root -p < docker/init.sql`) tras crear el usuario `corpaliv` con contraseña `corpaliv`.
2. Iniciar los 3 servicios con el perfil elegido (una terminal por servicio):
   ```powershell
   cd auth-service;          mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
   cd oportunidades-service; mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
   cd aportes-service;       mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
   ```
   La conexión se puede cambiar con `DB_HOST`, `DB_PORT`, `DB_USER` y `DB_PASSWORD`.

   **Puerto de la base (`DB_PORT`).** Los servicios usan 3306 por defecto, pero `docker-compose.yml` publica la base
   en el **3307** del PC. Con Docker, define `DB_PORT` en cada terminal **antes** de iniciar el servicio:
   ```powershell
   $env:DB_PORT = "3307"
   cd auth-service; mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
   ```
   Repite `$env:DB_PORT = "3307"` en las terminales de `oportunidades-service` y `aportes-service`. Con un MySQL
   instalado en el PC en el puerto 3306 no hace falta definirla. Para usar otro puerto, cambia el mapeo
   `"3307:3306"` en `docker-compose.yml` y el valor de `DB_PORT`.
3. Para empezar de cero: `docker compose down -v` borra los datos (y `init.sql` se vuelve a ejecutar).

### 5.3 Comprobar que todo responde

```powershell
curl.exe http://localhost:8081/api/oportunidades          # lista pública
curl.exe -X POST http://localhost:8083/api/auth/login -H "Content-Type: application/json" -d '{\"correo\":\"admin@corpaliv.cl\",\"clave\":\"admin\"}'
```

Más ejemplos en [`docs/endpoints.http`](docs/endpoints.http) y la colección Postman `docs/CorpalivApp.postman_collection.json`.

### 5.4 Pruebas y cobertura

```powershell
cd auth-service;          mvn test      # o mvn verify para validar la cobertura JaCoCo (≥ 80 %)
cd oportunidades-service; mvn test
cd aportes-service;       mvn test
```

> Si la rama `test/cobertura-backend` aún no está fusionada, el plugin JaCoCo y las pruebas de `auth` y `oportunidades`
> no estarán presentes en tu copia. El informe HTML queda en `<servicio>/target/site/jacoco/index.html`.

Cobertura de líneas medida con `mvn verify` (rama `test/cobertura-backend`, mínimo exigido 80 %):

| Servicio | Cobertura de líneas |
|----------|---------------------|
| `auth-service` | 100 % |
| `oportunidades-service` | 99,2 % |
| `aportes-service` | 82,7 % |

La cobertura de la app Android (94 % de instrucciones sobre el código lógico) está en el README de CorpalivApp.

### 5.5 Cuenta de demostración y variables de entorno

**Cuenta de administrador de demostración:** `admin@corpaliv.cl` / `admin`. Es solo para el entorno académico:
se puede cambiar con `ADMIN_CORREO`, `ADMIN_CLAVE` y `ADMIN_NOMBRE`, y el secreto del token con `JWT_SECRET`
(debe ser el mismo en los tres servicios; hay un valor de desarrollo por defecto). No guardes secretos reales en el
repositorio: usa variables de entorno (`$env:JWT_SECRET = "..."` en PowerShell) o un archivo `.env`/`application-local.yml`, ambos ignorados por Git.

### Conexión desde la app Android

La app lee el host de `BuildConfig.BACKEND_HOST` (RB-08); ver el README de CorpalivApp.

| Dónde corre la app | Host a usar |
|--------------------|-------------|
| Emulador de Android Studio | `10.0.2.2` (valor por defecto, no requiere configurar) |
| Celular físico (misma red Wi-Fi) | IP del PC (`ipconfig`), con `-Pcorpaliv.backendHost=<IP>` o en `local.properties` de la app; abrir los puertos 8081–8083 en el firewall |

Como las URLs son `http` (sin TLS) la app permite tráfico en claro mientras se desarrolla
(`android:usesCleartextTraffic="true"` en el `AndroidManifest.xml`).

## 6. Captura del APK firmado y .jks

El APK *release* se generó el 27-11-2026 en Android Studio (*Build › Generate Signed App Bundle or APK › APK*) con un
`.jks` propio guardado fuera del repositorio, y se instaló y probó en el emulador con estos 3 servicios arriba.
Procedimiento completo: sección 6 del README de CorpalivApp (alternativa por consola: `scripts/generar-apk-firmado.ps1`).

> ✍️ **Completar a mano.** Guarda las imágenes en `docs/capturas/` con estos nombres y borra los `<!--` y `-->` de
> cada línea para que se muestren. Pueden ser las mismas del README de la app.

| # | Captura | Archivo |
|---|---------|---------|
| 1 | Aviso *APK(s) generated successfully* de Android Studio | `docs/capturas/01-apk-generado.png` |
| 2 | Archivo `.jks` en su carpeta (solo nombre y ubicación, nunca contraseñas) | `docs/capturas/02-archivo-jks.png` |
| 3 | App firmada en el emulador consumiendo estos servicios (por ejemplo, el Dashboard) | `docs/capturas/03-app-emulador.png` |

<!-- ![APK generado](docs/capturas/01-apk-generado.png) -->
<!-- ![Archivo .jks](docs/capturas/02-archivo-jks.png) -->
<!-- ![App en el emulador](docs/capturas/03-app-emulador.png) -->

El `.jks` no se sube a este repositorio: la firma pertenece a la app. Cómo se decidió entregarlo (aparte o como llave
solo de entrega): ver sección 6.3 del README de CorpalivApp.

## Estructura

```text
corpaliv-backend/
├── auth-service/            # JWT + cuenta de administrador
├── oportunidades-service/   # CRUD de oportunidades
├── aportes-service/         # Aportes de personas y empresas + Dashboard
├── docker/init.sql          # Crea las bases de datos en MariaDB / MySQL
├── docker-compose.yml
└── docs/endpoints.http      # Pruebas de todos los endpoints
```

Cada servicio sigue las capas `controller → service → repository → model` con DTOs, manejo global de errores
(`exception/`) y seguridad (`security/`).
