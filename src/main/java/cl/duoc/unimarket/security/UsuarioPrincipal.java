package cl.duoc.unimarket.security;

import cl.duoc.unimarket.model.Rol;
import cl.duoc.unimarket.model.Usuario;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Usuario autenticado tal como lo ve Spring Security. El rol se expone como ROLE_ADMIN, ROLE_VENDEDOR o ROLE_CLIENTE. */
public class UsuarioPrincipal implements UserDetails {

    private final Long id;
    private final String correo;
    private final String contrasena;
    private final Rol rol;

    public UsuarioPrincipal(Usuario usuario) {
        this.id = usuario.getId();
        this.correo = usuario.getCorreo();
        this.contrasena = usuario.getContrasena();
        this.rol = usuario.getRol();
    }

    public Long getId() { return id; }
    public Rol getRol() { return rol; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override public String getPassword() { return contrasena; }
    @Override public String getUsername() { return correo; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
