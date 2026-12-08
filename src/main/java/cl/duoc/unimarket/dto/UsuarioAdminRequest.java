package cl.duoc.unimarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** Alta o edicion de una cuenta desde el panel. Al editar, la contraseña vacia no se cambia. */
public record UsuarioAdminRequest(
        @Schema(example = "Pedro Soto") @NotBlank(message = "El nombre no puede quedar vacío.") String nombre,
        @Schema(example = "@psoto") String nombreUsuario,
        @Schema(example = "pedro@correo.cl") String correo,
        @Schema(example = "clave123") String contrasena,
        @Schema(example = "Pontificia Universidad Católica de Chile") String universidad,
        @Schema(example = "vendedor", allowableValues = {"admin", "vendedor", "cliente"}) String rol) {}
