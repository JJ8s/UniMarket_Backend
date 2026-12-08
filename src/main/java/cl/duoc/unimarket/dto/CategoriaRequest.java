package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CategoriaRequest(
        @Schema(example = "Deportes") @NotBlank(message = "El nombre de la categoría no puede quedar vacío.") String etiqueta,
        @Schema(example = "Artículos deportivos y de entrenamiento.") String descripcion) {}
