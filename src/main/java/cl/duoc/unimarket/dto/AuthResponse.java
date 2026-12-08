package cl.duoc.unimarket.dto;

/** Resultado de login/registro: token JWT + datos del usuario. */
public record AuthResponse(String token, String tipo, long expiraEn, UsuarioResponse usuario) {}
