package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CalificacionRequest(
        @Schema(example = "5") @NotNull(message = "Elige entre 1 y 5 estrellas.")
        @Min(value = 1, message = "Elige entre 1 y 5 estrellas.")
        @Max(value = 5, message = "Elige entre 1 y 5 estrellas.") Integer puntaje) {}
