package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/** Datos de un producto para crear (POST) o reemplazar (PUT). */
public record ProductoRequest(
        @Schema(example = "Calculadora Casio fx-82") @NotBlank(message = "El nombre del producto no puede quedar vacío.") String nombre,
        @Schema(example = "Poco uso, con tapa.") String descripcion,
        @Schema(example = "12990") @NotNull(message = "Ingresa un precio válido (0 o mayor).")
        @DecimalMin(value = "0", message = "Ingresa un precio válido (0 o mayor).") BigDecimal precio,
        @Schema(example = "3") @NotNull(message = "El stock debe ser un número entero (0 o mayor).")
        @Min(value = 0, message = "El stock debe ser un número entero (0 o mayor).") Integer stock,
        @Schema(example = "tecnologia") @NotBlank(message = "Elige una categoría.") String categoria,
        @Schema(example = "Instituto Profesional DUOC UC - Sede Alameda") String universidad,
        @Schema(example = "Ana Pérez") String vendedor,
        @Schema(description = "Solo el administrador puede asignar otro vendedor", example = "2") Long vendedorId,
        @Schema(example = "Usado") String condicion,
        @Schema(example = "CALC-82") String sku,
        @Schema(example = "Biblioteca, entrada principal") String entrega,
        @Schema(example = "0.5") BigDecimal distancia,
        @Schema(description = "Stock guardado al pausar la publicación") Integer stockGuardado,
        List<String> universidadesVenta,
        List<String> fotos) {}
