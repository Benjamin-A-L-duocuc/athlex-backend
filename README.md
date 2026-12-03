# Athlex Store — Backend Spring Boot

API REST para la tienda deportiva Athlex, desarrollada con Spring Boot, Spring Security, JWT, Spring Data JPA y PostgreSQL. Incluye un perfil H2 para ejecutar sin Docker y documentación interactiva con Swagger.

## Tecnologías

- Java 21+ (proyecto compilado con JDK 25).
- Spring Boot 4.1.3.
- Spring Security 7 + JWT (jjwt 0.12.6).
- Spring Data JPA + Hibernate.
- PostgreSQL 15 (runtime) y H2 (runtime/tests).
- Springdoc OpenAPI 3.2.0.
- Lombok.
- Maven Wrapper.

## Requisitos

- Java 21 o superior.
- Docker Desktop (opcional, para PostgreSQL).
- No se requiere Maven instalado: se usa `mvnw` / `mvnw.cmd`.

## Ejecución

### Opción A — PostgreSQL con Docker

```bash
docker compose up -d
```

Crea la base `athlex_db` en `localhost:5433` con:

- Usuario: `athlex_admin`
- Contraseña: `athlex123`

Luego:

```powershell
.\mvnw.cmd spring-boot:run
```

### Opción B — H2 en memoria (sin Docker)

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

También puede compilarse y ejecutarse el JAR:

```powershell
.\mvnw.cmd -DskipTests package
java -jar target\backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2
```

La API queda en `http://localhost:4040`.

## Documentación

- Swagger UI: `http://localhost:4040/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:4040/v3/api-docs`
- Prefijo versionado: `/api/v1`

## Configuración

`src/main/resources/application.properties`:

```properties
server.port=4040
spring.datasource.url=jdbc:postgresql://localhost:5433/athlex_db
spring.datasource.username=athlex_admin
spring.datasource.password=athlex123
spring.jpa.hibernate.ddl-auto=update
app.jwt.secret=...
app.jwt.expiration-ms=3600000
```

`src/main/resources/application-h2.properties` define el perfil de demostración con H2 en memoria y `create-drop`.

## Seguridad y roles

- Contraseñas almacenadas con BCrypt.
- Autenticación stateless mediante JWT firmado (HS256, expiración de 1 hora).
- Filtro `JwtAuthenticationFilter` valida el token en cada solicitud.
- Autorización con `@PreAuthorize` y reglas en `SecurityConfig`.

| Rol | Permisos |
|---|---|
| `ADMIN` | CRUD de productos y categorías, cambio de estado/eliminación de boletas, gestión de usuarios. |
| `VENDEDOR` | Consulta de catálogo y de todas las boletas. Sin escrituras administrativas. |
| `CLIENTE` | Compra, consulta de sus propias boletas. |

Rutas públicas: `POST /auth/login`, `POST /auth/register`, `GET /productos/**`, `GET /categorias/**` y Swagger.

## Cuentas demo

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@duoc.cl` | `admin123` |
| Vendedor | `vendedor@duoc.cl` | `vendedor1` |
| Cliente | `cliente@duoc.cl` | `client1` |

El `DataSeeder` crea estas cuentas, 3 categorías y 4 productos cuando la base está vacía.

## Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/v1/auth/login` | Login y token JWT. |
| POST | `/api/v1/auth/register` | Registro de cliente. |
| GET | `/api/v1/auth/me` | Usuario autenticado. |
| POST | `/api/v1/auth/refresh` | Renueva token. |
| GET | `/api/v1/productos` | Catálogo activo con filtros. |
| GET | `/api/v1/productos/todos` | Todos los productos (ADMIN). |
| GET | `/api/v1/productos/{id}` | Detalle de producto. |
| POST/PUT/DELETE | `/api/v1/productos` | Gestión de productos (ADMIN). |
| GET | `/api/v1/categorias` | Lista de categorías. |
| POST/PUT/DELETE | `/api/v1/categorias` | Gestión de categorías (ADMIN). |
| POST | `/api/v1/boletas` | Registra compra (CLIENTE/ADMIN). |
| GET | `/api/v1/boletas` | Lista boletas según rol. |
| GET | `/api/v1/boletas/{id}` | Detalle de boleta. |
| PATCH | `/api/v1/boletas/{id}/estado` | Cambia estado (ADMIN). |
| DELETE | `/api/v1/boletas/{id}` | Elimina boleta (ADMIN). |
| GET/PATCH/DELETE | `/api/v1/usuarios` | Gestión de usuarios (ADMIN). |

## Reglas de negocio

- El total de la boleta se calcula en el backend.
- El stock se descuenta solo si hay disponibilidad y el producto está activo.
- La creación de boleta y el descuento de stock son transaccionales.
- El borrado de productos es lógico (`activo = false`).
- Una categoría con productos no puede eliminarse.
- Un cliente solo puede consultar sus propias boletas.
- Solo un administrador cambia estados o elimina boletas.

## Pruebas

```powershell
.\mvnw.cmd test
```

Resultado verificado: **15 pruebas aprobadas**, 0 fallos.

- `AuthControllerTest`: 5.
- `BoletaControllerTest`: 5.
- `ProductoControllerTest`: 4.
- `BackendApplicationTests`: 1.

## Estructura

```text
src/main/java/com/athlex/backend/
├── config/       SecurityConfig, OpenApiConfig, DataSeeder
├── controller/   Auth, Categoria, Producto, Boleta, Usuario
├── dto/          Contratos de entrada y salida
├── exception/    ApiException, ErrorResponse, GlobalExceptionHandler
├── model/        Entidades JPA y enums
├── repository/   Repositorios Spring Data
├── security/     JWT, filtro y manejadores
└── service/      Reglas de negocio y transacciones
```

## Docker Compose

`docker-compose.yml` define un contenedor PostgreSQL 15-alpine llamado `athlex_postgres`, con volumen persistente `athlex_pgdata`, puerto `5433:5432` y credenciales de desarrollo.

## Documentación del proyecto

La documentación completa (ERS, manual de usuario, documentación de APIs e integración y planilla de endpoints) se encuentra en la carpeta `documentacion/` del repositorio principal.
