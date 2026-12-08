package cl.duoc.unimarket.service;

import java.text.Normalizer;
import java.util.regex.Pattern;

/** Utilidades de texto compartidas por los servicios. */
public final class Textos {

    private static final Pattern CORREO = Pattern.compile("^\\S+@\\S+\\.\\S+$");

    private Textos() {}

    public static String limpio(String texto) {
        return texto == null ? "" : texto.trim();
    }

    public static String correo(String correo) {
        return limpio(correo).toLowerCase();
    }

    public static boolean correoValido(String correo) {
        return CORREO.matcher(limpio(correo)).matches();
    }

    public static String vacioSiNulo(String texto, String porDefecto) {
        String t = limpio(texto);
        return t.isEmpty() ? porDefecto : t;
    }

    /** "Tecnología & Más" -> "tecnologia-mas" (igual que generarValorCategoria del frontend). */
    public static String slug(String texto) {
        String sinTildes = Normalizer.normalize(limpio(texto).toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
    }
}
