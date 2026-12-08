package cl.duoc.unimarket.controller;

import cl.duoc.unimarket.dto.AuthResponse;
import cl.duoc.unimarket.dto.LoginRequest;
import cl.duoc.unimarket.dto.RegistroRequest;
import cl.duoc.unimarket.dto.UsuarioResponse;
import cl.duoc.unimarket.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login, registro y datos de la sesión (JWT)")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Iniciar sesión", description = "Devuelve un token JWT y los datos del usuario.")
    @ApiResponse(responseCode = "200", description = "Login correcto")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return auth.login(datos);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements
    @Operation(summary = "Registrar cliente", description = "Crea una cuenta con rol cliente e inicia sesión.")
    @ApiResponse(responseCode = "201", description = "Cuenta creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado")
    public AuthResponse registro(@Valid @RequestBody RegistroRequest datos) {
        return auth.registrar(datos);
    }

    @GetMapping("/yo")
    @Operation(summary = "Usuario de la sesión", description = "Datos del usuario dueño del token.")
    @ApiResponse(responseCode = "200", description = "Éxito")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado")
    public UsuarioResponse yo() {
        return auth.yo();
    }
}
