# Athlex Store — Backend Spring Boot

API REST para la tienda deportiva Athlex, desarrollada con Spring Boot, Spring Security, JWT y Spring Data JPA. Para la ejecución local se usa H2 y la documentación interactiva está disponible con Swagger.

## Tecnologías

- Java 21+ (proyecto compilado con JDK 25).
- Spring Boot 4.1.3.
- Spring Security 7 + JWT (jjwt 0.12.6).
- Spring Data JPA + Hibernate.
- H2 (runtime local y tests); PostgreSQL 15 opcional como base externa.
- Springdoc OpenAPI 3.2.0.
- Lombok.
- Maven Wrapper.

## Requisitos

- Java 21 o superior.
- No se requiere Maven instalado: se usa `mvnw` / `mvnw.cmd`.

## Ejecución

### H2 en memoria

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

También puede compilarse y ejecutarse el JAR:

```powershell
.\mvnw.cmd -DskipTests package
java -jar target\backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2
```

La API queda en `http://localhost:4040`.

Al iniciar, el backend imprime en consola los enlaces disponibles:

```text
 API:          http://localhost:4040/api/v1
 Swagger UI:   http://localhost:4040/swagger-ui.html
 OpenAPI JSON: http://localhost:4040/v3/api-docs
 Frontend:     http://localhost:3000 (si está iniciado)
```

## Documentación

- Swagger UI: `http://localhost:4040/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:4040/v3/api-docs`
- Prefijo versionado: `/api/v1`

## Configuración

`src/main/resources/application.properties`:

```properties
server.port=4040
app.jwt.secret=...
app.jwt.expiration-ms=3600000
```

`src/main/resources/application-h2.properties` define el perfil local con H2 en memoria y `create-drop`.

Si se cuenta con un servidor PostgreSQL externo, se puede configurar su conexión en `application.properties`; no es necesario para ejecutar la demostración local.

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

## Documentación del proyecto

La documentación completa (ERS, manual de usuario, documentación de APIs e integración y planilla de endpoints) se encuentra en la carpeta `documentacion/` del repositorio principal.
