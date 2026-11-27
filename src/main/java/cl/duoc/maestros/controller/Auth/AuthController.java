package cl.duoc.maestros.controller.Auth;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.maestros.dto.LoginRequest;
import cl.duoc.maestros.dto.PerfilRequest;
import cl.duoc.maestros.dto.PerfilResponse;
import cl.duoc.maestros.dto.RegistroRequest;
import cl.duoc.maestros.service.Auth.AuthService;
import cl.duoc.maestros.service.Auth.PerfilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173") // front React (Vite)
@Tag(name = "Autenticación", description = "Login y datos de la sesión (JWT)")
public class AuthController {

    private final AuthService authService;
    private final PerfilService perfilService;

    public AuthController(AuthService authService, PerfilService perfilService) {
        this.authService = authService;
        this.perfilService = perfilService;
    }

    @Operation(summary = "Iniciar sesión y obtener token JWT")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("mensaje", "Credenciales inválidas")));
    }

    @Operation(summary = "Registrar un cliente nuevo (queda con sesión iniciada)")
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    // correo/usuario duplicado o tipo de cliente inexistente -> 400 con mensaje
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> datosInvalidos(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensaje", e.getMessage()));
    }

    @Operation(summary = "Datos del usuario autenticado (según el token)")
    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        String rol = authentication.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("");
        return Map.of("id", authentication.getName(), "rol", rol);
    }

    @Operation(summary = "Ver mi perfil (datos del usuario del token)")
    @GetMapping("/perfil")
    public ResponseEntity<PerfilResponse> perfil(Authentication authentication) {
        return perfilService.obtener(Long.valueOf(authentication.getName()))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar mi perfil (nombre, apellido y teléfono)")
    @PutMapping("/perfil")
    public ResponseEntity<PerfilResponse> actualizarPerfil(Authentication authentication,
                                                           @Valid @RequestBody PerfilRequest request) {
        return perfilService.actualizar(Long.valueOf(authentication.getName()), request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
