package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "admin@unimarket.cl") @NotBlank(message = "Ingresa tu correo.") String correo,
        @Schema(example = "admin123") @NotBlank(message = "Ingresa tu contraseña.") String contrasena) {}
