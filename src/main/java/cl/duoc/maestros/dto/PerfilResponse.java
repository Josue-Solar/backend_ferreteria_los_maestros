package cl.duoc.maestros.dto;

import java.sql.Date;

// Datos del usuario con sesión iniciada (sin contraseña). Los campos de cliente o de
// administrador vienen en null cuando no corresponden al rol.
public record PerfilResponse(
        Long id,
        String nombreUsuario,
        String primerNombre,
        String apePaterno,
        String telefono,
        String correo,
        Date fechaNacimiento,
        String rol,
        String tipoCliente,
        String region,
        String comuna,
        String cargo,
        String sucursal) {
}
