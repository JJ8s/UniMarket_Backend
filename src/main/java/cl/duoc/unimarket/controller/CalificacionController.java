package cl.duoc.unimarket.controller;

import cl.duoc.unimarket.dto.CalificacionRequest;
import cl.duoc.unimarket.dto.EstadoCalificacionResponse;
import cl.duoc.unimarket.dto.ProductoResponse;
import cl.duoc.unimarket.service.CalificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/calificaciones")
@Tag(name = "Calificaciones", description = "Estrellas de 1 a 5 para productos comprados")
public class CalificacionController {

    private final CalificacionService calificaciones;

    public CalificacionController(CalificacionService calificaciones) {
        this.calificaciones = calificaciones;
    }

    @GetMapping("/{productoId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "¿Puedo calificar?", description = "Devuelve el motivo si no puede (o null) y su puntaje actual.")
    public EstadoCalificacionResponse estado(@PathVariable Long productoId) {
        return calificaciones.estado(productoId);
    }

    @PutMapping("/{productoId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Calificar producto", description = "Solo si lo compró (boleta Pagada) y no es su propio producto.")
    @ApiResponse(responseCode = "200", description = "Calificación guardada; devuelve el producto con el nuevo promedio")
    @ApiResponse(responseCode = "403", description = "No puede calificar este producto")
    public ProductoResponse calificar(@PathVariable Long productoId, @Valid @RequestBody CalificacionRequest datos) {
        return calificaciones.calificar(productoId, datos.puntaje());
    }
}
