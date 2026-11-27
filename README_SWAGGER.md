# API REST y Swagger

Con el backend corriendo: **http://localhost:8080/swagger-ui.html** (JSON OpenAPI en `/v3/api-docs`).

## Probar desde Swagger

1. `POST /api/auth/login` -> *Try it out* con `{"usuario":"admin","contrasenia":"maestros2026"}` -> *Execute*.
2. Copia el valor de `token` de la respuesta.
3. Botón **Authorize** (arriba a la derecha) -> pega el token (sin la palabra Bearer) -> *Authorize*.
4. Ya puedes ejecutar los endpoints protegidos. Sin token (o con rol distinto de ADMIN) responden 401 / 403.

## Endpoints CRUD

| Recurso | GET | POST | PUT | DELETE | Acceso |
| ------- | --- | ---- | --- | ------ | ------ |
| `/api/productos` | lista y `/{id}` | crear | `/{id}` | `/{id}` | GET público; resto ADMIN |
| `/api/categorias` | lista y `/{id}` | crear | `/{id}` | `/{id}` | GET público; resto ADMIN |
| `/api/clientes` | lista y `/{id}` | crear | `/{id}` | `/{id}` | ADMIN |
| `/api/usuarios` | lista y `/{id}` | crear | `/{id}` | `/{id}` | ADMIN |
| `/api/pedidos` | lista, `/{id}`, `/mis-pedidos` | crear | `/{id}` | `/{id}` | usuario autenticado |

Otros: `POST /api/auth/login`, `POST /api/auth/registro`, `GET/PUT /api/auth/perfil`,
`GET /api/tipos-cliente`, `GET /api/invitado/**`.

## Códigos de respuesta

`200` OK · `201` creado (con header `Location`) · `204` eliminado · `400` datos inválidos
(`{"mensaje":..., "errores":{campo: texto}}`) · `401` sin token · `403` rol insuficiente ·
`404` no existe · `409` valor repetido (SKU) o registro con datos relacionados.
