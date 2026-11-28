# Backend Ferretería Los Maestros (Spring Boot)

API REST de la Evaluación 3: **Spring Boot + MySQL + JWT + Swagger**, consumida por el frontend en React (`proyecto_ferreteria_LosMaestros`).

Stack: Java 21 · Spring Boot 4 · Spring Security (JWT) · Spring Data JPA · Flyway · MySQL · springdoc OpenAPI · JUnit 5 + Mockito.

## Cómo ejecutarlo

1. Abre XAMPP y presiona **Start** en MySQL (Apache no hace falta).
2. Desde esta carpeta, levanta el backend:

```bash
mvnw.cmd spring-boot:run     # Windows
./mvnw spring-boot:run       # Linux / Mac
```

También puedes darle Run a `MaestrosApplication` desde IntelliJ. Queda escuchando en **http://localhost:8080**.

La base de datos `maestros` se crea sola (`createDatabaseIfNotExist=true`) y Flyway crea las tablas y carga los datos iniciales (`db/migration/V1` y `V2`). No hay que crear nada a mano.

- Si `root` de MySQL tiene contraseña, defínela en la variable de entorno `DB_PASSWORD`. XAMPP trae `root` sin contraseña.
- Si ya tenías una base `maestros` de una versión anterior, bórrala antes de arrancar (`DROP DATABASE maestros;` en phpMyAdmin). Si queda una base vieja sin historial de Flyway, se salta las migraciones.
- El secreto del JWT se puede cambiar con la variable `JWT_SECRET`. El token dura 1 hora.
- CORS solo acepta peticiones desde `http://localhost:5173` (el frontend).

## Swagger

Con el backend corriendo: **http://localhost:8080/swagger-ui.html**. La guía para probar los endpoints está en `README_SWAGGER.md`.

## Credenciales de prueba

| Usuario | Contraseña | Rol |
| ------- | ---------- | --- |
| `admin` | `maestros2026` | `ADMIN` |

Los clientes se crean con `POST /api/auth/registro` (o desde `/registro` en el frontend) e inician sesión con su correo. Su rol es `USER`.

## Autenticación y roles

- `POST /api/auth/login` devuelve un token JWT. Las demás peticiones protegidas lo envían en el header `Authorization: Bearer <token>`.
- El rol (`ADMIN` o `USER`) va dentro del token y lo valida un filtro (`JwtAuthFilter`) en cada petición. La API no guarda sesiones.

| Acceso | Endpoints |
| ------ | --------- |
| Público | `POST /api/auth/login`, `POST /api/auth/registro`, Swagger, `GET /api/productos`, `GET /api/categorias`, `GET /api/tipos-cliente`, `GET /api/invitado/**` |
| Cualquier usuario con sesión | `GET /api/auth/me`, `GET/PUT /api/auth/perfil`, `/api/pedidos/**` |
| Solo `USER` | `GET /api/pedidos/mis-pedidos` |
| Solo `ADMIN` | Crear, editar y eliminar productos y categorías; `/api/clientes/**`; `/api/usuarios/**` |

Sin token la API responde `401`; con un rol que no corresponde, `403`.

## Pruebas

```bash
mvnw.cmd test
```

40 pruebas unitarias de los services (`AuthService`, `PerfilService`, `ProductoService`, `PedidoService` y `ClienteService`), con los repositorios simulados con Mockito. Detalle en `plan_de_pruebas_backend.md`. `MaestrosApplicationTests` solo comprueba que la aplicación arranca y necesita MySQL prendido.

## Estructura

```
src/main/java/cl/duoc/maestros/
├─ controller/   Auth, Productos, Usuarios (clientes), Pedidos, Invitado
├─ service/      Lógica de negocio (Auth, Productos, Usuarios, Pedidos)
├─ repository/   Acceso a MySQL con Spring Data JPA
├─ model/        Entidades
├─ dto/          Objetos de entrada y salida (login, registro, perfil)
├─ security/     JwtService, JwtAuthFilter, SecurityConfig, OpenApiConfig
└─ exception/    Manejo de errores (400, 404, 409)
src/main/resources/
├─ application.properties
└─ db/migration/ V1 (esquema) y V2 (datos iniciales)
```

## Equipo

Josue Solar · Matías Valdebenito · Fabian Estay — DuocUC.