package cl.duoc.unimarket.model;

/** Roles del sistema. En JSON viajan en minuscula: admin, vendedor, cliente. */
public enum Rol {
    ADMIN,
    VENDEDOR,
    CLIENTE;

    public String json() {
        return name().toLowerCase();
    }

    public static Rol desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) return CLIENTE;
        try {
            return Rol.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return CLIENTE;
        }
    }
}
