package cl.duoc.unimarket.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Lee "Authorization: Bearer <token>" y, si es valido, deja al usuario autenticado para esta peticion. */
@Component
public class JwtFiltro extends OncePerRequestFilter {

    private final JwtService jwt;
    private final UsuarioDetallesService detalles;

    public JwtFiltro(JwtService jwt, UsuarioDetallesService detalles) {
        this.jwt = jwt;
        this.detalles = detalles;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
            throws ServletException, IOException {
        String cabecera = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecera != null && cabecera.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String correo = jwt.correoValido(cabecera.substring(7));
            if (correo != null) {
                try {
                    UserDetails usuario = detalles.loadUserByUsername(correo);
                    var autenticacion = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
                    autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(autenticacion);
                } catch (UsernameNotFoundException e) {
                    // La cuenta fue eliminada: se sigue como anonimo
                }
            }
        }
        cadena.doFilter(request, response);
    }
}
