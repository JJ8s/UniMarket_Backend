package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record FotoRequest(
        @Schema(description = "Imagen como data URL", example = "data:image/png;base64,iVBORw0KGgo...")
        @NotBlank(message = "Falta la imagen.") String foto) {}
