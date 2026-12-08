package cl.duoc.unimarket.controller;

import cl.duoc.unimarket.dto.BoletaRequest;
import cl.duoc.unimarket.dto.BoletaResponse;
import cl.duoc.unimarket.dto.EstadoBoletaRequest;
import cl.duoc.unimarket.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas (órdenes)", description = "Compras y gestión de órdenes")
public class BoletaController {

    private final BoletaService boletas;

    public BoletaController(BoletaService boletas) {
        this.boletas = boletas;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    @Operation(summary = "Listar todas las órdenes", description = "Administrador y vendedor.")
    public List<BoletaResponse> listar() {
        return boletas.listar();
    }

    @GetMapping("/{folio}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Detalle de una orden", description = "Administrador y vendedor ven todas; el cliente solo las suyas.")
    @ApiResponse(responseCode = "403", description = "La orden no es del usuario")
    @ApiResponse(responseCode = "404", description = "No encontrada")
    public BoletaResponse obtener(@PathVariable String folio) {
        return boletas.obtener(folio);
    }

    @GetMapping("/usuario")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Órdenes de un cliente por correo", description = "El administrador consulta cualquiera; el resto solo las propias.")
    public List<BoletaResponse> deUsuario(@RequestParam String correo) {
        return boletas.deUsuario(correo);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Comprar (crear boleta)", description = "Valida y descuenta stock en una transacción.")
    @ApiResponse(responseCode = "201", description = "Compra registrada")
    @ApiResponse(responseCode = "409", description = "Stock insuficiente o producto inexistente")
    public BoletaResponse crear(@Valid @RequestBody BoletaRequest datos) {
        return boletas.crear(datos);
    }

    @PatchMapping("/{folio}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambiar estado de una orden", description = "Solo administrador: Pagada, Pendiente o Anulada.")
    @ApiResponse(responseCode = "400", description = "Estado no válido")
    public BoletaResponse cambiarEstado(@PathVariable String folio, @Valid @RequestBody EstadoBoletaRequest datos) {
        return boletas.cambiarEstado(folio, datos.estado());
    }
}
