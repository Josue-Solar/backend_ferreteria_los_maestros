package cl.duoc.maestros.service.Auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.maestros.dto.PerfilRequest;
import cl.duoc.maestros.dto.PerfilResponse;
import cl.duoc.maestros.model.Usuarios.Admin.Admin;
import cl.duoc.maestros.model.Usuarios.Admin.Cargo;
import cl.duoc.maestros.model.Usuarios.Admin.Sucursal;
import cl.duoc.maestros.model.Usuarios.Cliente.Cliente;
import cl.duoc.maestros.model.Usuarios.Cliente.TipoCliente;
import cl.duoc.maestros.model.Usuarios.Usuario;
import cl.duoc.maestros.repository.Usuarios.Admin.AdminRespository;
import cl.duoc.maestros.repository.Usuarios.Admin.CargoRepository;
import cl.duoc.maestros.repository.Usuarios.Admin.SucursalRepository;
import cl.duoc.maestros.repository.Usuarios.Cliente.ClienteRepository;
import cl.duoc.maestros.repository.Usuarios.Cliente.TipoClienteRepository;
import cl.duoc.maestros.repository.Usuarios.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class PerfilServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private AdminRespository adminRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private TipoClienteRepository tipoClienteRepository;
    @Mock
    private CargoRepository cargoRepository;
    @Mock
    private SucursalRepository sucursalRepository;

    @InjectMocks
    private PerfilService perfilService;

    private Usuario usuario(Long id, String correo) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setCorreo(correo);
        u.setPrimerNombre("Nombre");
        u.setApePaterno("Apellido");
        u.setTelefono("+56912345678");
        return u;
    }

    // ---------- obtener ----------

    @Test
    void obtener_cliente_devuelvePerfilConRolUserYDatosDeCliente() {
        Usuario u = usuario(7L, "cliente@gmail.com");
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(u));
        when(clienteRepository.findById(7L))
                .thenReturn(Optional.of(new Cliente(7L, 1L, "Región Metropolitana de Santiago", "Puente Alto")));
        when(tipoClienteRepository.findById(1L))
                .thenReturn(Optional.of(new TipoCliente(1L, "Particular", "Compra para uso personal")));

        Optional<PerfilResponse> resultado = perfilService.obtener(7L);

        assertTrue(resultado.isPresent());
        PerfilResponse perfil = resultado.get();
        assertEquals("USER", perfil.rol());
        assertEquals("cliente@gmail.com", perfil.correo());
        assertEquals("Particular", perfil.tipoCliente());
        assertEquals("Región Metropolitana de Santiago", perfil.region());
        assertEquals("Puente Alto", perfil.comuna());
        assertNull(perfil.cargo());
        assertNull(perfil.sucursal());
    }

    @Test
    void obtener_admin_devuelvePerfilConRolAdminCargoYSucursal() {
        Usuario u = usuario(1L, "admin@gmail.com");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(u));
        when(adminRepository.findById(1L)).thenReturn(Optional.of(new Admin(1L, 1L, 2L, 3L)));
        when(cargoRepository.findById(2L))
                .thenReturn(Optional.of(new Cargo(2L, "Encargado de inventario", "Controla el stock")));
        when(sucursalRepository.findById(3L))
                .thenReturn(Optional.of(new Sucursal(3L, "La Serena", "Casa matriz")));

        Optional<PerfilResponse> resultado = perfilService.obtener(1L);

        assertTrue(resultado.isPresent());
        PerfilResponse perfil = resultado.get();
        assertEquals("ADMIN", perfil.rol());
        assertEquals("Encargado de inventario", perfil.cargo());
        assertEquals("La Serena", perfil.sucursal());
        assertNull(perfil.tipoCliente());
        assertNull(perfil.region());
        assertNull(perfil.comuna());
    }

    @Test
    void obtener_usuarioInexistente_devuelveVacio() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<PerfilResponse> resultado = perfilService.obtener(99L);

        assertFalse(resultado.isPresent());
    }

    @Test
    void obtener_usuarioSinFichaDeAdminNiCliente_devuelveRolUsuario() {
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(usuario(5L, "otro@gmail.com")));

        Optional<PerfilResponse> resultado = perfilService.obtener(5L);

        assertTrue(resultado.isPresent());
        assertEquals("USUARIO", resultado.get().rol());
    }

    // ---------- actualizar ----------

    @Test
    void actualizar_datosValidos_guardaNombreApellidoYTelefonoSinEspacios() {
        Usuario u = usuario(7L, "cliente@gmail.com");
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(u));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<PerfilResponse> resultado = perfilService
                .actualizar(7L, new PerfilRequest("  Ana  ", "  Pérez ", " +56911112222 "));

        assertTrue(resultado.isPresent());
        assertEquals("Ana", resultado.get().primerNombre());
        assertEquals("Pérez", resultado.get().apePaterno());
        assertEquals("+56911112222", resultado.get().telefono());
        verify(usuarioRepository).save(u);
    }

    @Test
    void actualizar_telefonoEnBlanco_guardaNull() {
        Usuario u = usuario(7L, "cliente@gmail.com");
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(u));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<PerfilResponse> resultado = perfilService
                .actualizar(7L, new PerfilRequest("Ana", "Pérez", "   "));

        assertTrue(resultado.isPresent());
        assertNull(resultado.get().telefono());
    }

    @Test
    void actualizar_usuarioInexistente_devuelveVacioYNoGuarda() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<PerfilResponse> resultado = perfilService
                .actualizar(99L, new PerfilRequest("Ana", "Pérez", null));

        assertFalse(resultado.isPresent());
        verify(usuarioRepository, never()).save(any());
    }
}