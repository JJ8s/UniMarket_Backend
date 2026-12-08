package cl.duoc.unimarket.controller;

import cl.duoc.unimarket.dto.FotoRequest;
import cl.duoc.unimarket.dto.PerfilRequest;
import cl.duoc.unimarket.dto.UsuarioAdminRequest;
import cl.duoc.unimarket.dto.UsuarioResponse;
import cl.duoc.unimarket.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Gestión de cuentas (admin) y perfil propio")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar usuarios", description = "Solo administrador.")
    public List<UsuarioResponse> listar() {
        return usuarios.listar();
    }

    @GetMapping("/buscar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Buscar usuario por correo", description = "Solo administrador.")
    @ApiResponse(responseCode = "404", description = "No encontrado")
    public UsuarioResponse buscarPorCorreo(@RequestParam String correo) {
        return usuarios.obtenerPorCorreo(correo);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Detalle de un usuario", description = "Solo administrador.")
    @ApiResponse(responseCode = "404", description = "No encontrado")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return usuarios.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear usuario", description = "Solo administrador. Puede asignar rol admin, vendedor o cliente.")
    @ApiResponse(responseCode = "201", description = "Creado")
    @ApiResponse(responseCode = "409", description = "Correo ya registrado")
    public UsuarioResponse crear(@Valid @RequestBody UsuarioAdminRequest datos) {
        return usuarios.crear(datos);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar usuario", description = "Solo administrador. Contraseña vacía = no se cambia.")
    @ApiResponse(responseCode = "409", description = "No se puede quitar el rol al único administrador")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioAdminRequest datos) {
        return usuarios.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar usuario", description = "Solo administrador. No permite borrar al único administrador.")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    public void eliminar(@PathVariable Long id) {
        usuarios.eliminar(id);
    }

    @PutMapping("/yo")
    @Operation(summary = "Editar mi perfil", description = "Cualquier usuario con sesión.")
    public UsuarioResponse actualizarPerfil(@Valid @RequestBody PerfilRequest datos) {
        return usuarios.actualizarPerfil(datos);
    }

    @PutMapping("/yo/foto")
    @Operation(summary = "Cambiar mi foto de perfil")
    public UsuarioResponse cambiarFoto(@Valid @RequestBody FotoRequest datos) {
        return usuarios.cambiarFoto(datos.foto());
    }

    @DeleteMapping("/yo/foto")
    @Operation(summary = "Quitar mi foto de perfil")
    public UsuarioResponse borrarFoto() {
        return usuarios.cambiarFoto(null);
    }
}
