package cl.duoc.unimarket.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Crea y valida los tokens JWT (firmados con HMAC-SHA256). */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long duracionMilis;

    public JwtService(@Value("${jwt.secreto}") String secretoBase64,
                      @Value("${jwt.expiracion-minutos}") long minutos) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.duracionMilis = minutos * 60_000L;
    }

    /** subject = correo; claims extra: id y rol (solo informativos, el rol real se lee de la BD en cada peticion). */
    public String generarToken(UsuarioPrincipal usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(usuario.getUsername())
                .claim("id", usuario.getId())
                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracionMilis))
                .signWith(clave)
                .compact();
    }

    public long getDuracionMilis() {
        return duracionMilis;
    }

    /** Devuelve el correo del token, o null si el token es invalido o expiro. */
    public String correoValido(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}
