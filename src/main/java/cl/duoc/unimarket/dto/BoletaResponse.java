package cl.duoc.unimarket.dto;

import cl.duoc.unimarket.model.Boleta;
import cl.duoc.unimarket.model.DetalleBoleta;
import java.math.BigDecimal;
import java.util.List;

public record BoletaResponse(
        String folio, Long userId, Long creadaEn, String estado, Cliente cliente,
        String metodoPago, String ultimosDigitos, String autorizacion,
        List<Linea> lineas, BigDecimal total) {

    public record Cliente(String nombre, String correo) {}

    public record Linea(Long idArticulo, String nombre, String categoria, String vendedor, BigDecimal precio, int cantidad) {
        static Linea desde(DetalleBoleta d) {
            return new Linea(d.getProductoIdOriginal(), d.getNombre(), d.getCategoria(), d.getVendedor(), d.getPrecio(), d.getCantidad());
        }
    }

    public static BoletaResponse desde(Boleta b) {
        return new BoletaResponse(
                b.getFolio(),
                b.getUsuario() == null ? null : b.getUsuario().getId(),
                Fechas.aMilis(b.getCreadaEn()),
                b.getEstado().name(),
                new Cliente(b.getClienteNombre(), b.getClienteCorreo()),
                b.getMetodoPago(), b.getUltimosDigitos(), b.getAutorizacion(),
                b.getDetalles().stream().map(Linea::desde).toList(),
                b.getTotal());
    }
}
