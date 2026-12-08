package cl.duoc.unimarket.controller;

import cl.duoc.unimarket.dto.CategoriaRequest;
import cl.duoc.unimarket.dto.CategoriaResponse;
import cl.duoc.unimarket.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorías", description = "Lectura pública; creación y edición solo administrador")
public class CategoriaController {

    private final CategoriaService categorias;

    public CategoriaController(CategoriaService categorias) {
        this.categorias = categorias;
    }

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Listar categorías", description = "Público.")
    public List<CategoriaResponse> listar() {
        return categorias.listar();
    }

    @GetMapping("/{valor}")
    @SecurityRequirements
    @Operation(summary = "Detalle de una categoría", description = "Público.")
    @ApiResponse(responseCode = "404", description = "No encontrada")
    public CategoriaResponse obtener(@PathVariable String valor) {
        return categorias.obtener(valor);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear categoría", description = "Solo administrador. El identificador se genera del nombre.")
    @ApiResponse(responseCode = "201", description = "Creada")
    @ApiResponse(responseCode = "409", description = "Ya existe")
    public CategoriaResponse crear(@Valid @RequestBody CategoriaRequest datos) {
        return categorias.crear(datos);
    }

    @PutMapping("/{valor}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar categoría", description = "Solo administrador.")
    public CategoriaResponse actualizar(@PathVariable String valor, @Valid @RequestBody CategoriaRequest datos) {
        return categorias.actualizar(valor, datos);
    }

    @DeleteMapping("/{valor}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar categoría", description = "Solo administrador. Falla si hay productos que la usan.")
    @ApiResponse(responseCode = "409", description = "Hay productos en la categoría")
    public void eliminar(@PathVariable String valor) {
        categorias.eliminar(valor);
    }
}
