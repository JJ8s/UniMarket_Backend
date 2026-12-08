package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/** Compra: el servidor toma precios y stock de la base, no del cliente. */
public record BoletaRequest(
        @NotEmpty(message = "La bolsa está vacía.") List<@Valid LineaCompraRequest> lineas,
        @Schema(example = "Crédito") String metodoPago,
        @Schema(example = "4242") String ultimosDigitos,
        @Schema(example = "AUT123") String autorizacion) {}
