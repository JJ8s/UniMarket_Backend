package cl.duoc.unimarket.service;

import cl.duoc.unimarket.dto.EstadoCalificacionResponse;
import cl.duoc.unimarket.dto.ProductoResponse;
import cl.duoc.unimarket.exception.ApiException;
import cl.duoc.unimarket.model.Calificacion;
import cl.duoc.unimarket.model.EstadoBoleta;
import cl.duoc.unimarket.model.Producto;
import cl.duoc.unimarket.model.Usuario;
import cl.duoc.unimarket.repository.BoletaRepository;
import cl.duoc.unimarket.repository.CalificacionRepository;
import cl.duoc.unimarket.repository.ProductoRepository;
import cl.duoc.unimarket.security.SesionActual;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CalificacionService {

    private final CalificacionRepository calificaciones;
    private final ProductoRepository productos;
    private final BoletaRepository boletas;
    private final SesionActual sesion;

    public CalificacionService(CalificacionRepository calificaciones, ProductoRepository productos,
                               BoletaRepository boletas, SesionActual sesion) {
        this.calificaciones = calificaciones;
        this.productos = productos;
        this.boletas = boletas;
        this.sesion = sesion;
    }

    @Transactional(readOnly = true)
    public EstadoCalificacionResponse estado(Long productoId) {
        Usuario usuario = sesion.usuario();
        String motivo = motivoNoCalificar(usuario, productoId);
        Integer puntaje = calificaciones.findByProductoIdAndUsuarioId(productoId, usuario.getId())
                .map(Calificacion::getPuntaje).orElse(null);
        return new EstadoCalificacionResponse(motivo, puntaje);
    }

    /** Guarda (o cambia) la calificacion y recalcula el promedio del producto. */
    @Transactional
    public ProductoResponse calificar(Long productoId, int puntaje) {
        if (puntaje < 1 || puntaje > 5) throw ApiException.datosInvalidos("Elige entre 1 y 5 estrellas.");
        Usuario usuario = sesion.usuario();
        String motivo = motivoNoCalificar(usuario, productoId);
        if (motivo != null) throw ApiException.prohibido(motivo);

        Producto producto = productos.findById(productoId)
                .orElseThrow(() -> ApiException.noEncontrado("El artículo ya no existe."));
        Calificacion c = calificaciones.findByProductoIdAndUsuarioId(productoId, usuario.getId())
                .orElseGet(Calificacion::new);
        c.setProducto(producto);
        c.setUsuario(usuario);
        c.setPuntaje(puntaje);
        c.setCreadaEn(LocalDateTime.now());
        calificaciones.saveAndFlush(c);

        double promedio = calificaciones.promedioDeProducto(productoId);
        producto.setCalificacion(BigDecimal.valueOf(promedio).setScale(1, RoundingMode.HALF_UP));
        producto.setCalificacionesCantidad((int) calificaciones.countByProductoId(productoId));
        return ProductoResponse.desde(productos.save(producto));
    }

    /** Devuelve por que el usuario no puede calificar, o null si puede. */
    String motivoNoCalificar(Usuario usuario, Long productoId) {
        Producto producto = productos.findById(productoId).orElse(null);
        if (producto == null) return "El artículo ya no existe.";
        if (producto.getVendedorUsuario() != null && producto.getVendedorUsuario().getId().equals(usuario.getId())) {
            return "No puedes calificar tu propio artículo.";
        }
        long compras = boletas.contarCompras(usuario.getId(), usuario.getCorreo(), productoId, EstadoBoleta.Pagada);
        if (compras == 0) return "Solo puedes calificar artículos que compraste.";
        return null;
    }
}
