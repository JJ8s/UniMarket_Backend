package cl.duoc.unimarket.service;

import cl.duoc.unimarket.dto.AuthResponse;
import cl.duoc.unimarket.dto.LoginRequest;
import cl.duoc.unimarket.dto.RegistroRequest;
import cl.duoc.unimarket.dto.UsuarioResponse;
import cl.duoc.unimarket.exception.ApiException;
import cl.duoc.unimarket.model.Rol;
import cl.duoc.unimarket.model.Usuario;
import cl.duoc.unimarket.repository.UsuarioRepository;
import cl.duoc.unimarket.security.JwtService;
import cl.duoc.unimarket.security.SesionActual;
import cl.duoc.unimarket.security.UsuarioPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authManager;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final SesionActual sesion;

    public AuthService(AuthenticationManager authManager, UsuarioRepository usuarios, PasswordEncoder encoder,
                       JwtService jwt, SesionActual sesion) {
        this.authManager = authManager;
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
        this.sesion = sesion;
    }

    /** Verifica correo y contraseña con Spring Security y entrega un token JWT. */
    public AuthResponse login(LoginRequest datos) {
        Authentication auth;
        try {
            auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(Textos.correo(datos.correo()), datos.contrasena()));
        } catch (AuthenticationException e) {
            throw ApiException.noAutorizado("Correo o contraseña incorrectos.");
        }
        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();
        Usuario usuario = usuarios.findById(principal.getId())
                .orElseThrow(() -> ApiException.noAutorizado("Correo o contraseña incorrectos."));
        return respuesta(usuario);
    }

    /** Registro publico: siempre crea cuentas con rol cliente. */
    @Transactional
    public AuthResponse registrar(RegistroRequest datos) {
        String correo = Textos.correo(datos.correo());
        if (usuarios.existsByCorreoIgnoreCase(correo)) {
            throw ApiException.conflicto("Ya existe una cuenta con ese correo.");
        }
        Usuario nuevo = new Usuario();
        nuevo.setNombre(Textos.limpio(datos.nombre()));
        nuevo.setNombreUsuario(Textos.limpio(datos.nombreUsuario()));
        nuevo.setCorreo(correo);
        nuevo.setContrasena(encoder.encode(datos.contrasena()));
        nuevo.setUniversidad(Textos.limpio(datos.universidad()));
        nuevo.setRol(Rol.CLIENTE);
        return respuesta(usuarios.save(nuevo));
    }

    public UsuarioResponse yo() {
        return UsuarioResponse.desde(sesion.usuario());
    }

    private AuthResponse respuesta(Usuario usuario) {
        String token = jwt.generarToken(new UsuarioPrincipal(usuario));
        return new AuthResponse(token, "Bearer", jwt.getDuracionMilis(), UsuarioResponse.desde(usuario));
    }
}
