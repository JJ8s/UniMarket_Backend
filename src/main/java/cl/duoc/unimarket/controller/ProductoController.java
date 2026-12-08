package cl.duoc.unimarket.controller;

import cl.duoc.unimarket.dto.ProductoRequest;
import cl.duoc.unimarket.dto.ProductoResponse;
import cl.duoc.unimarket.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Catálogo público; publicar requiere sesión; editar/borrar solo dueño o admin")
public class ProductoController {

    private final ProductoService productos;

    public ProductoController(ProductoService productos) {
        this.productos = productos;
    }

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Listar productos", description = "Público. Filtros opcionales: vendedorId o stockMaximo (críticos).")
    public List<ProductoResponse> listar(
            @Parameter(description = "Solo los productos de este vendedor") @RequestParam(required = false) Long vendedorId,
            @Parameter(description = "Solo productos con stock menor o igual") @RequestParam(required = false) Integer stockMaximo) {
        return productos.listar(vendedorId, stockMaximo);
    }

    @GetMapping("/{id}")
    @SecurityRequirements
    @Operation(summary = "Detalle de un producto", description = "Público.")
    @ApiResponse(responseCode = "404", description = "No encontrado")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productos.obtener(id);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Publicar producto", description = "Cualquier usuario con sesión. Queda a su nombre.")
    @ApiResponse(responseCode = "201", description = "Creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest datos) {
        return productos.crear(datos);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Actualizar producto", description = "Dueño del producto o administrador.")
    @ApiResponse(responseCode = "403", description = "No es su producto")
    @ApiResponse(responseCode = "404", description = "No encontrado")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest datos) {
        return productos.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar producto", description = "Dueño del producto o administrador.")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    @ApiResponse(responseCode = "403", description = "No es su producto")
    public void eliminar(@PathVariable Long id) {
        productos.eliminar(id);
    }
}
