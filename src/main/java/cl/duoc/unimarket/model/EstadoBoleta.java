package cl.duoc.unimarket.model;

import java.util.Arrays;

/** Estados posibles de una boleta (se guardan con el texto que muestra el frontend). */
public enum EstadoBoleta {
    Pagada,
    Pendiente,
    Anulada;

    public static boolean esValido(String texto) {
        return Arrays.stream(values()).anyMatch(e -> e.name().equals(texto));
    }
}
