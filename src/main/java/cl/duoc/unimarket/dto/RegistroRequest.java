package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @Schema(example = "Ana Pérez") @NotBlank(message = "El nombre no puede quedar vacío.") String nombre,
        @Schema(example = "@anaperez") String nombreUsuario,
        @Schema(example = "ana@correo.cl") @NotBlank(message = "Ingresa un correo válido.") @Email(message = "Ingresa un correo válido.") String correo,
        @Schema(example = "secreta123") @NotBlank(message = "La contraseña debe tener al menos 6 caracteres.")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres.") String contrasena,
        @Schema(example = "Instituto Profesional DUOC UC - Sede Alameda") String universidad) {}
