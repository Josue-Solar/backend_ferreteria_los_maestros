# Plan de Pruebas Unitarias: Backend

**Nombre del Estudiante:** Fabián Estay, Matías Valdebenito, Josué Solar
<br />

**Componente / Módulo Principal:** AuthService, PerfilService, ProductoService, PedidoService, ClienteService.
<br />

**Fecha:** 27-11-2026
<br />

**Ejecución:** 40 de 40 pruebas pasan con `mvnw.cmd test` (JUnit 5 + Mockito + DataFaker). Los repositorios se simulan con `@Mock`, por lo que no se necesita MySQL.

| ID | Servicio | Caso de Prueba<br>_(método @Test)_ | Preparación<br>_(Arrange: mocks)_ | Acción<br>_(Act)_ | Resultado Esperado<br>_(Assert)_ | Estado |
| :-- | :-- | :-- | :-- | :-- | :-- | :-- |
| **PB-001** | `AuthService` | `login_clienteConCorreoYClaveCorrecta_devuelveTokenConRolUser` | `findByCorreo` devuelve un usuario con hash BCrypt; `matches` devuelve true; el usuario es cliente y no admin; `generarToken` devuelve "token-falso". | Llamar `login` con "cliente@gmail.com" y "Clave1234". | Resultado presente con token "token-falso", tipo "Bearer", rol "USER" e id 7. | Pasa |
| **PB-002** | `AuthService` | `login_adminConNombreDeUsuario_devuelveRolAdmin` | `findByCorreo("admin")` vacío; `findByNombreUsuario("admin")` devuelve el usuario; `matches` true; `adminRepository.existsById` true. | Llamar `login` con "admin" y "maestros2026". | Resultado presente con rol "ADMIN" y nombre de usuario "admin". | Pasa |
| **PB-003** | `AuthService` | `login_claveIncorrecta_devuelveVacioYNoGeneraToken` | `findByCorreo` devuelve el usuario; `matches` devuelve false. | Llamar `login` con una clave incorrecta. | Resultado vacío y `generarToken` nunca se llama. | Pasa |
| **PB-004** | `AuthService` | `login_usuarioInexistente_devuelveVacio` | `findByCorreo` y `findByNombreUsuario` devuelven vacío. | Llamar `login` con un usuario que no existe. | Resultado vacío y `generarToken` nunca se llama. | Pasa |
| **PB-005** | `AuthService` | `login_claveGuardadaEnTextoPlano_secomparaSinBcrypt` | Usuario con clave "maestros" sin hash; es admin. | Llamar `login` con "admin" y "maestros". | Resultado presente y `passwordEncoder.matches` nunca se llama. | Pasa |
| **PB-006** | `AuthService` | `registrar_tipoDeClienteInexistente_lanzaExcepcionYNoCreaUsuario` | `tipoClienteRepository.existsById(99)` devuelve false. | Llamar `registrar` con tipo de cliente 99. | Lanza `IllegalArgumentException`; `usuarioService.crear` y `clienteRepository.save` nunca se llaman. | Pasa |
| **PB-007** | `AuthService` | `registrar_datosValidos_creaUsuarioYClienteYDevuelveRolUser` | El tipo de cliente existe; `usuarioService.crear` devuelve un usuario con id 7; `generarToken` devuelve "token-nuevo". | Llamar `registrar` con datos válidos y tipo de cliente 1. | Rol "USER" y token "token-nuevo"; se guarda un `Cliente` con id 7, tipo 1 y comuna "Puente Alto". | Pasa |
| **PB-008** | `PerfilService` | `obtener_cliente_devuelvePerfilConRolUserYDatosDeCliente` | Usuario 7 existe; su ficha de cliente y su tipo "Particular" existen; no es admin. | Llamar `obtener(7)`. | Rol "USER", tipo de cliente "Particular", región y comuna del cliente; cargo y sucursal en null. | Pasa |
| **PB-009** | `PerfilService` | `obtener_admin_devuelvePerfilConRolAdminCargoYSucursal` | Usuario 1 existe y es admin, con cargo "Encargado de inventario" y sucursal "La Serena". | Llamar `obtener(1)`. | Rol "ADMIN", cargo y sucursal correctos; tipo de cliente, región y comuna en null. | Pasa |
| **PB-010** | `PerfilService` | `obtener_usuarioInexistente_devuelveVacio` | `findById(99)` devuelve vacío. | Llamar `obtener(99)`. | Resultado vacío. | Pasa |
| **PB-011** | `PerfilService` | `obtener_usuarioSinFichaDeAdminNiCliente_devuelveRolUsuario` | Usuario 5 existe, sin ficha de admin ni de cliente. | Llamar `obtener(5)`. | Rol "USUARIO". | Pasa |
| **PB-012** | `PerfilService` | `actualizar_datosValidos_guardaNombreApellidoYTelefonoSinEspacios` | Usuario 7 existe; `save` devuelve el mismo objeto recibido. | Llamar `actualizar(7)` con "  Ana  ", "  Pérez " y " +56911112222 ". | Nombre "Ana", apellido "Pérez" y teléfono "+56911112222" sin espacios; se llama a `save`. | Pasa |
| **PB-013** | `PerfilService` | `actualizar_telefonoEnBlanco_guardaNull` | Usuario 7 existe; `save` devuelve el mismo objeto. | Llamar `actualizar(7)` con teléfono "   ". | El teléfono queda en null. | Pasa |
| **PB-014** | `PerfilService` | `actualizar_usuarioInexistente_devuelveVacioYNoGuarda` | `findById(99)` devuelve vacío. | Llamar `actualizar(99)`. | Resultado vacío y `save` nunca se llama. | Pasa |
| **PB-015** | `ProductoService` | `obtenerTodos_devuelveLaListaDelRepositorio` | `findAll` devuelve 2 productos generados con DataFaker (`TestDataFactory`). | Llamar `obtenerTodos()`. | La lista tiene 2 elementos. | Pasa |
| **PB-016** | `ProductoService` | `buscarPorId_existente_devuelveElProducto` | `findById(1)` devuelve un producto. | Llamar `buscarPorId(1)`. | Resultado presente con el mismo nombre. | Pasa |
| **PB-017** | `ProductoService` | `buscarPorId_inexistente_devuelveVacio` | `findById(99)` devuelve vacío. | Llamar `buscarPorId(99)`. | Resultado vacío. | Pasa |
| **PB-018** | `ProductoService` | `guardar_devuelveElProductoGuardado` | `save` devuelve el producto recibido. | Llamar `guardar(nuevo)`. | Devuelve el producto con su SKU y `save` se llama una vez. | Pasa |
| **PB-019** | `ProductoService` | `actualizar_existente_cambiaLosCampos` | `findById(1)` devuelve el producto existente; `save` devuelve el objeto recibido. | Llamar `actualizar(1, datos)`. | Nombre, precio y stock cambian y el id sigue siendo 1. | Pasa |
| **PB-020** | `ProductoService` | `actualizar_inexistente_devuelveVacioYNoGuarda` | `findById(99)` devuelve vacío. | Llamar `actualizar(99, datos)`. | Resultado vacío y `save` nunca se llama. | Pasa |
| **PB-021** | `ProductoService` | `eliminar_existente_devuelveTrueYElimina` | `existsById(1)` devuelve true. | Llamar `eliminar(1)`. | Devuelve true y se llama `deleteById(1)`. | Pasa |
| **PB-022** | `ProductoService` | `eliminar_inexistente_devuelveFalseYNoElimina` | `existsById(99)` devuelve false. | Llamar `eliminar(99)`. | Devuelve false y `deleteById` nunca se llama. | Pasa |
| **PB-023** | `PedidoService` | `obtenerTodos_devuelveLaListaDelRepositorio` | `findAll` devuelve 2 pedidos generados con DataFaker. | Llamar `obtenerTodos()`. | La lista tiene 2 elementos. | Pasa |
| **PB-024** | `PedidoService` | `buscarPorId_existente_devuelveElPedido` | `findById(1)` devuelve un pedido. | Llamar `buscarPorId(1)`. | Resultado presente con el mismo total. | Pasa |
| **PB-025** | `PedidoService` | `buscarPorId_inexistente_devuelveVacio` | `findById(99)` devuelve vacío. | Llamar `buscarPorId(99)`. | Resultado vacío. | Pasa |
| **PB-026** | `PedidoService` | `guardar_conFecha_laConserva` | Pedido con fecha 2026-01-15; `save` devuelve el objeto recibido. | Llamar `guardar(nuevo)`. | La fecha sigue siendo 2026-01-15. | Pasa |
| **PB-027** | `PedidoService` | `guardar_sinFecha_asignaLaFechaDeHoy` | Pedido con fecha null; `save` devuelve el objeto recibido. | Llamar `guardar(nuevo)`. | El pedido guardado tiene una fecha (no es null). | Pasa |
| **PB-028** | `PedidoService` | `actualizar_existente_cambiaLosCampos` | `findById(1)` devuelve el pedido existente; `save` devuelve el objeto recibido. | Llamar `actualizar(1, datos)`. | Cliente y total cambian y el id sigue siendo 1. | Pasa |
| **PB-029** | `PedidoService` | `actualizar_sinFecha_mantieneLaFechaOriginal` | Pedido existente con fecha 2026-01-15; los datos nuevos traen fecha null. | Llamar `actualizar(1, datos)`. | La fecha original se mantiene. | Pasa |
| **PB-030** | `PedidoService` | `actualizar_inexistente_devuelveVacioYNoGuarda` | `findById(99)` devuelve vacío. | Llamar `actualizar(99, datos)`. | Resultado vacío y `save` nunca se llama. | Pasa |
| **PB-031** | `PedidoService` | `eliminar_existente_devuelveTrueYElimina` | `existsById(1)` devuelve true. | Llamar `eliminar(1)`. | Devuelve true y se llama `deleteById(1)`. | Pasa |
| **PB-032** | `PedidoService` | `eliminar_inexistente_devuelveFalseYNoElimina` | `existsById(99)` devuelve false. | Llamar `eliminar(99)`. | Devuelve false y `deleteById` nunca se llama. | Pasa |
| **PB-033** | `ClienteService` | `obtenerTodos_devuelveLaListaDelRepositorio` | `findAll` devuelve 2 clientes generados con DataFaker. | Llamar `obtenerTodos()`. | La lista tiene 2 elementos. | Pasa |
| **PB-034** | `ClienteService` | `buscarPorId_existente_devuelveElCliente` | `findById(5)` devuelve un cliente. | Llamar `buscarPorId(5)`. | Resultado presente con la misma comuna. | Pasa |
| **PB-035** | `ClienteService` | `buscarPorId_inexistente_devuelveVacio` | `findById(99)` devuelve vacío. | Llamar `buscarPorId(99)`. | Resultado vacío. | Pasa |
| **PB-036** | `ClienteService` | `guardar_devuelveElClienteGuardado` | `save` devuelve el cliente recibido. | Llamar `guardar(nuevo)`. | Devuelve el cliente con su región y `save` se llama una vez. | Pasa |
| **PB-037** | `ClienteService` | `actualizar_existente_cambiaLosCampos` | `findById(5)` devuelve el cliente existente; `save` devuelve el objeto recibido. | Llamar `actualizar(5, datos)`. | Región, comuna y tipo de cliente cambian y el id sigue siendo 5. | Pasa |
| **PB-038** | `ClienteService` | `actualizar_inexistente_devuelveVacioYNoGuarda` | `findById(99)` devuelve vacío. | Llamar `actualizar(99, datos)`. | Resultado vacío y `save` nunca se llama. | Pasa |
| **PB-039** | `ClienteService` | `eliminar_existente_devuelveTrueYElimina` | `existsById(5)` devuelve true. | Llamar `eliminar(5)`. | Devuelve true y se llama `deleteById(5)`. | Pasa |
| **PB-040** | `ClienteService` | `eliminar_inexistente_devuelveFalseYNoElimina` | `existsById(99)` devuelve false. | Llamar `eliminar(99)`. | Devuelve false y `deleteById` nunca se llama. | Pasa |