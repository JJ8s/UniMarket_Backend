package cl.duoc.unimarket.dto;

/** motivo = por que no puede calificar (null si puede); puntaje = su calificacion actual (o null). */
public record EstadoCalificacionResponse(String motivo, Integer puntaje) {}
