package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record EstadoBoletaRequest(
        @Schema(example = "Anulada", allowableValues = {"Pagada", "Pendiente", "Anulada"})
        @NotBlank(message = "Estado no válido.") String estado) {}
