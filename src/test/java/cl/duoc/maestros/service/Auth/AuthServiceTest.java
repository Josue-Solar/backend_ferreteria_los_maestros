package cl.duoc.maestros.service.Auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.duoc.maestros.dto.LoginRequest;
import cl.duoc.maestros.dto.LoginResponse;
import cl.duoc.maestros.dto.RegistroRequest;
import cl.duoc.maestros.dto.UsuarioRequest;
import cl.duoc.maestros.model.Usuarios.Cliente.Cliente;
import cl.duoc.maestros.model.Usuarios.Usuario;
import cl.duoc.maestros.repository.Usuarios.Admin.AdminRespository;
import cl.duoc.maestros.repository.Usuarios.Cliente.ClienteRepository;
import cl.duoc.maestros.repository.Usuarios.Cliente.TipoClienteRepository;
import cl.duoc.maestros.repository.Usuarios.UsuarioRepository;
import cl.duoc.maestros.security.JwtService;
import cl.duoc.maestros.service.Usuarios.UsuarioService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String HASH_BCRYPT = "$2a$10$abcdefghijklmnopqrstuuabcdefghijklmnopqrstuvwxyz01234";

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private AdminRespository adminRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private TipoClienteRepository tipoClienteRepository;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    // Usuario de prueba con la contraseña ya guardada (hash o texto)
    private Usuario usuario(Long id, String nombreUsuario, String correo, String contrasenia) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombreUsuario(nombreUsuario);
        u.setCorreo(correo);
        u.setContrasenia(contrasenia);
        return u;
    }

    private RegistroRequest registroValido(Long idTipoCliente) {
        return new RegistroRequest(null, null, "Prueba", null, "Maestros", null,
                "+56912345678", "prueba.maestros@gmail.com", "Maestros2026", null,
                idTipoCliente, "Región Metropolitana de Santiago", "Puente Alto");
    }

    // ---------- login ----------

    @Test
    void login_clienteConCorreoYClaveCorrecta_devuelveTokenConRolUser() {
        Usuario u = usuario(7L, null, "cliente@gmail.com", HASH_BCRYPT);
        when(usuarioRepository.findByCorreo("cliente@gmail.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("Clave1234", HASH_BCRYPT)).thenReturn(true);
        when(adminRepository.existsById(7L)).thenReturn(false);
        when(clienteRepository.existsById(7L)).thenReturn(true);
        when(jwtService.generarToken(u, "USER")).thenReturn("token-falso");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        Optional<LoginResponse> resultado = authService.login(new LoginRequest("cliente@gmail.com", "Clave1234"));

        assertTrue(resultado.isPresent());
        assertEquals("token-falso", resultado.get().token());
        assertEquals("Bearer", resultado.get().tipo());
        assertEquals("USER", resultado.get().rol());
        assertEquals(7L, resultado.get().id());
    }

    @Test
    void login_adminConNombreDeUsuario_devuelveRolAdmin() {
        Usuario u = usuario(1L, "admin", "admin@gmail.com", HASH_BCRYPT);
        when(usuarioRepository.findByCorreo("admin")).thenReturn(Optional.empty());
        when(usuarioRepository.findByNombreUsuario("admin")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("maestros2026", HASH_BCRYPT)).thenReturn(true);
        when(adminRepository.existsById(1L)).thenReturn(true);
        when(jwtService.generarToken(u, "ADMIN")).thenReturn("token-admin");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        Optional<LoginResponse> resultado = authService.login(new LoginRequest("admin", "maestros2026"));

        assertTrue(resultado.isPresent());
        assertEquals("ADMIN", resultado.get().rol());
        assertEquals("admin", resultado.get().nombreUsuario());
    }

    @Test
    void login_claveIncorrecta_devuelveVacioYNoGeneraToken() {
        Usuario u = usuario(7L, null, "cliente@gmail.com", HASH_BCRYPT);
        when(usuarioRepository.findByCorreo("cliente@gmail.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("ClaveMala1", HASH_BCRYPT)).thenReturn(false);

        Optional<LoginResponse> resultado = authService.login(new LoginRequest("cliente@gmail.com", "ClaveMala1"));

        assertFalse(resultado.isPresent());
        verify(jwtService, never()).generarToken(any(), any());
    }

    @Test
    void login_usuarioInexistente_devuelveVacio() {
        when(usuarioRepository.findByCorreo("nadie@gmail.com")).thenReturn(Optional.empty());
        when(usuarioRepository.findByNombreUsuario("nadie@gmail.com")).thenReturn(Optional.empty());

        Optional<LoginResponse> resultado = authService.login(new LoginRequest("nadie@gmail.com", "Clave1234"));

        assertFalse(resultado.isPresent());
        verify(jwtService, never()).generarToken(any(), any());
    }

    @Test
    void login_claveGuardadaEnTextoPlano_secomparaSinBcrypt() {
        Usuario u = usuario(1L, "admin", "admin@gmail.com", "maestros");
        when(usuarioRepository.findByCorreo("admin")).thenReturn(Optional.of(u));
        when(adminRepository.existsById(1L)).thenReturn(true);
        when(jwtService.generarToken(u, "ADMIN")).thenReturn("token-admin");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        Optional<LoginResponse> resultado = authService.login(new LoginRequest("admin", "maestros"));

        assertTrue(resultado.isPresent());
        verify(passwordEncoder, never()).matches(any(), any());
    }

    // ---------- registrar ----------

    @Test
    void registrar_tipoDeClienteInexistente_lanzaExcepcionYNoCreaUsuario() {
        when(tipoClienteRepository.existsById(99L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> authService.registrar(registroValido(99L)));

        verify(usuarioService, never()).crear(any());
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void registrar_datosValidos_creaUsuarioYClienteYDevuelveRolUser() {
        Usuario creado = usuario(7L, null, "prueba.maestros@gmail.com", HASH_BCRYPT);
        when(tipoClienteRepository.existsById(1L)).thenReturn(true);
        when(usuarioService.crear(any(UsuarioRequest.class))).thenReturn(creado);
        when(adminRepository.existsById(7L)).thenReturn(false);
        when(clienteRepository.existsById(7L)).thenReturn(true);
        when(jwtService.generarToken(creado, "USER")).thenReturn("token-nuevo");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        LoginResponse respuesta = authService.registrar(registroValido(1L));

        assertEquals("USER", respuesta.rol());
        assertEquals("token-nuevo", respuesta.token());

        // la ficha de cliente se guarda con el mismo id del usuario
        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepository).save(captor.capture());
        assertEquals(7L, captor.getValue().getId());
        assertEquals(1L, captor.getValue().getIdTipoCliente());
        assertEquals("Puente Alto", captor.getValue().getComuna());
    }
}