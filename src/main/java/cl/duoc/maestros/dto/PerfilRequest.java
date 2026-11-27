package cl.duoc.maestros.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Lo que cada usuario puede editar de su propio perfil (el correo y el rol no cambian)
public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre admite hasta 50 caracteres") String primerNombre,
        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 50, message = "El apellido admite hasta 50 caracteres") String apePaterno,
        @Size(max = 12, message = "El teléfono admite hasta 12 caracteres") String telefono) {
}
