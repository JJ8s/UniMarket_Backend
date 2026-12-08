package cl.duoc.unimarket.service;

import cl.duoc.unimarket.dto.BoletaRequest;
import cl.duoc.unimarket.dto.BoletaResponse;
import cl.duoc.unimarket.dto.LineaCompraRequest;
import cl.duoc.unimarket.exception.ApiException;
import cl.duoc.unimarket.model.Boleta;
import cl.duoc.unimarket.model.DetalleBoleta;
import cl.duoc.unimarket.model.EstadoBoleta;
import cl.duoc.unimarket.model.Producto;
import cl.duoc.unimarket.model.Usuario;
import cl.duoc.unimarket.repository.BoletaRepository;
import cl.duoc.unimarket.repository.ProductoRepository;
import cl.duoc.unimarket.security.SesionActual;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BoletaService {

    static final long BASE_FOLIO = 100000;

    private final BoletaRepository boletas;
    private final ProductoRepository productos;
    private final SesionActual sesion;

    public BoletaService(BoletaRepository boletas, ProductoRepository productos, SesionActual sesion) {
        this.boletas = boletas;
        this.productos = productos;
        this.sesion = sesion;
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar() {
        return boletas.findAllByOrderByCreadaEnDesc().stream().map(BoletaResponse::desde).toList();
    }

    /** Admin y vendedor ven cualquier boleta; un cliente solo las suyas. */
    @Transactional(readOnly = true)
    public BoletaResponse obtener(String folio) {
        Boleta b = boletas.findByFolio(folio).orElseThrow(() -> ApiException.noEncontrado("No se encontró la orden."));
        if (!sesion.esAdminOVendedor() && !esDelUsuarioActual(b)) {
            throw ApiException.prohibido("No tienes permiso para ver esta orden.");
        }
        return BoletaResponse.desde(b);
    }

    /** Historial por correo: el admin ve el de cualquiera; los demas solo el propio. */
    @Transactional(readOnly = true)
    public List<BoletaResponse> deUsuario(String correo) {
        String buscado = Textos.correo(correo);
        if (!sesion.esAdmin() && !buscado.equalsIgnoreCase(sesion.principal().getUsername())) {
            throw ApiException.prohibido("Solo puedes ver tus propias compras.");
        }
        return boletas.findByClienteCorreoIgnoreCaseOrderByCreadaEnDesc(buscado).stream().map(BoletaResponse::desde).toList();
    }

    /**
     * Registra una compra en una sola transaccion: bloquea cada producto, valida stock,
     * descuenta, calcula el total con el precio de la base y genera el folio.
     */
    @Transactional
    public BoletaResponse crear(BoletaRequest datos) {
        Usuario cliente = sesion.usuario();
        if (datos.lineas() == null || datos.lineas().isEmpty()) {
            throw ApiException.datosInvalidos("La bolsa está vacía.");
        }

        Boleta boleta = new Boleta();
        boleta.setFolio("TMP-" + UUID.randomUUID().toString().substring(0, 12));
        boleta.setUsuario(cliente);
        boleta.setClienteNombre(cliente.getNombre());
        boleta.setClienteCorreo(cliente.getCorreo());
        boleta.setEstado(EstadoBoleta.Pagada);
        boleta.setMetodoPago(Textos.limpio(datos.metodoPago()));
        boleta.setUltimosDigitos(Textos.limpio(datos.ultimosDigitos()));
        boleta.setAutorizacion(Textos.limpio(datos.autorizacion()));

        BigDecimal total = BigDecimal.ZERO;
        for (LineaCompraRequest linea : datos.lineas()) {
            if (linea.cantidad() == null || linea.cantidad() < 1) throw ApiException.datosInvalidos("Cantidad no válida.");
            Producto p = productos.buscarParaCompra(linea.idArticulo())
                    .orElseThrow(() -> ApiException.conflicto("Un producto de tu bolsa ya no existe."));
            if (p.getStock() < linea.cantidad()) {
                throw ApiException.conflicto("Stock insuficiente de \"" + p.getNombre() + "\": quedan " + p.getStock() + ".");
            }
            p.setStock(p.getStock() - linea.cantidad());

            DetalleBoleta d = new DetalleBoleta();
            d.setProducto(p);
            d.setProductoIdOriginal(p.getId());
            d.setNombre(p.getNombre());
            d.setCategoria(p.getCategoria().getValor());
            d.setVendedor(p.getVendedor());
            d.setPrecio(p.getPrecio());
            d.setCantidad(linea.cantidad());
            boleta.agregarDetalle(d);
            total = total.add(d.subtotal());
        }
        boleta.setTotal(total);

        Boleta guardada = boletas.save(boleta);
        guardada.setFolio(folioPara(guardada.getId()));
        return BoletaResponse.desde(guardada);
    }

    @Transactional
    public BoletaResponse cambiarEstado(String folio, String estado) {
        if (!EstadoBoleta.esValido(estado)) throw ApiException.datosInvalidos("Estado no válido.");
        Boleta b = boletas.findByFolio(folio).orElseThrow(() -> ApiException.noEncontrado("No se encontró la orden."));
        b.setEstado(EstadoBoleta.valueOf(estado));
        return BoletaResponse.desde(boletas.save(b));
    }

    static String folioPara(Long id) {
        return "BOL-" + (BASE_FOLIO + id);
    }

    private boolean esDelUsuarioActual(Boleta b) {
        Long id = sesion.principal().getId();
        String correo = sesion.principal().getUsername();
        return (b.getUsuario() != null && b.getUsuario().getId().equals(id))
                || b.getClienteCorreo().equalsIgnoreCase(correo);
    }
}
