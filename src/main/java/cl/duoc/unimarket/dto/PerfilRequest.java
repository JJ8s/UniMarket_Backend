package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** Cambios que cada usuario puede hacer a su propia cuenta. */
public record PerfilRequest(
        @Schema(example = "Ana Pérez") @NotBlank(message = "El nombre no puede quedar vacío.") String nombre,
        @Schema(example = "@anaperez") String nombreUsuario,
        @Schema(example = "Instituto Profesional DUOC UC - Sede Alameda") String universidad) {}
