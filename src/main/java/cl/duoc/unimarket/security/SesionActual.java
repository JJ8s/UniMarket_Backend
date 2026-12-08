package cl.duoc.unimarket.security;

import cl.duoc.unimarket.exception.ApiException;
import cl.duoc.unimarket.model.Rol;
import cl.duoc.unimarket.model.Usuario;
import cl.duoc.unimarket.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Acceso comodo al usuario que hizo la peticion. */
@Component
public class SesionActual {

    private final UsuarioRepository usuarios;

    public SesionActual(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public UsuarioPrincipal principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioPrincipal principal)) {
            throw ApiException.noAutorizado("Debes iniciar sesión.");
        }
        return principal;
    }

    public Usuario usuario() {
        return usuarios.findById(principal().getId())
                .orElseThrow(() -> ApiException.noAutorizado("Tu sesión ya no es válida. Vuelve a iniciar sesión."));
    }

    public boolean esAdmin() {
        return principal().getRol() == Rol.ADMIN;
    }

    public boolean esAdminOVendedor() {
        Rol rol = principal().getRol();
        return rol == Rol.ADMIN || rol == Rol.VENDEDOR;
    }
}
