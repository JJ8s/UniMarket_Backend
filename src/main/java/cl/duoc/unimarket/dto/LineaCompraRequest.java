package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record LineaCompraRequest(
        @Schema(example = "1") @NotNull(message = "Falta el producto.") Long idArticulo,
        @Schema(example = "2") @NotNull(message = "Cantidad no válida.") @Min(value = 1, message = "Cantidad no válida.") Integer cantidad) {}
