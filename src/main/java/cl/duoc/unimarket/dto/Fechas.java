package cl.duoc.unimarket.dto;

import java.time.LocalDateTime;
import java.time.ZoneId;

/** Las fechas viajan como milisegundos desde 1970 (lo que usa Date en JavaScript). */
final class Fechas {
    private Fechas() {}

    static Long aMilis(LocalDateTime fecha) {
        return fecha == null ? null : fecha.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
}
