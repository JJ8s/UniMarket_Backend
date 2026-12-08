package cl.duoc.unimarket.dto;

import cl.duoc.unimarket.model.Producto;
import java.math.BigDecimal;
import java.util.List;

public record ProductoResponse(
        Long id, String nombre, String descripcion, BigDecimal precio,
        BigDecimal calificacion, int calificacionesCantidad, String categoria,
        String universidad, String vendedor, Long vendedorId, BigDecimal distancia,
        String condicion, int stock, Integer stockGuardado, String sku, String entrega,
        List<String> universidadesVenta, List<String> fotos, Long creadoEn) {

    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(
                p.getId(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                p.getCalificacion(), p.getCalificacionesCantidad(), p.getCategoria().getValor(),
                p.getUniversidad(), p.getVendedor(),
                p.getVendedorUsuario() == null ? null : p.getVendedorUsuario().getId(),
                p.getDistancia(), p.getCondicion(), p.getStock(), p.getStockGuardado(),
                p.getSku(), p.getEntrega(),
                List.copyOf(p.getUniversidadesVenta()), List.copyOf(p.getFotos()),
                Fechas.aMilis(p.getCreadoEn()));
    }
}
