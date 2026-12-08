package cl.duoc.unimarket.dto;

import cl.duoc.unimarket.model.Usuario;

/** Datos publicos de un usuario (nunca incluye la contraseña). */
public record UsuarioResponse(
        Long id, String nombre, String nombreUsuario, String correo,
        String universidad, String rol, String foto, Long creadoEn) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getNombreUsuario(), u.getCorreo(),
                u.getUniversidad(), u.getRol().json(), u.getFoto(), Fechas.aMilis(u.getCreadoEn()));
    }
}
