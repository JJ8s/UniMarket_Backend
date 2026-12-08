package cl.duoc.unimarket.service;

import cl.duoc.unimarket.dto.ProductoRequest;
import cl.duoc.unimarket.dto.ProductoResponse;
import cl.duoc.unimarket.exception.ApiException;
import cl.duoc.unimarket.model.Categoria;
import cl.duoc.unimarket.model.Producto;
import cl.duoc.unimarket.model.Usuario;
import cl.duoc.unimarket.repository.BoletaRepository;
import cl.duoc.unimarket.repository.CalificacionRepository;
import cl.duoc.unimarket.repository.CategoriaRepository;
import cl.duoc.unimarket.repository.ProductoRepository;
import cl.duoc.unimarket.repository.UsuarioRepository;
import cl.duoc.unimarket.security.SesionActual;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    public static final int UMBRAL_STOCK_CRITICO = 5;

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final UsuarioRepository usuarios;
    private final BoletaRepository boletas;
    private final CalificacionRepository calificaciones;
    private final SesionActual sesion;

    public ProductoService(ProductoRepository productos, CategoriaRepository categorias, UsuarioRepository usuarios,
                           BoletaRepository boletas, CalificacionRepository calificaciones, SesionActual sesion) {
        this.productos = productos;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.boletas = boletas;
        this.calificaciones = calificaciones;
        this.sesion = sesion;
    }

    /** Lista todo, o filtra por vendedor o por stock maximo (productos criticos). */
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long vendedorId, Integer stockMaximo) {
        List<Producto> lista;
        if (vendedorId != null) {
            lista = productos.findByVendedorUsuarioIdOrderByCreadoEnDesc(vendedorId);
        } else if (stockMaximo != null) {
            lista = productos.findByStockLessThanEqualOrderByStockAsc(stockMaximo);
        } else {
            lista = productos.findAllByOrderByCreadoEnDesc();
        }
        return lista.stream().map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscar(id));
    }

    /** Publica un producto. El vendedor es quien inicia sesion (el admin puede indicar otro vendedorId). */
    @Transactional
    public ProductoResponse crear(ProductoRequest datos) {
        Usuario actual = sesion.usuario();
        Usuario dueno = actual;
        if (datos.vendedorId() != null && sesion.esAdmin() && !datos.vendedorId().equals(actual.getId())) {
            dueno = usuarios.findById(datos.vendedorId())
                    .orElseThrow(() -> ApiException.noEncontrado("No se encontró el vendedor indicado."));
        }
        Producto p = new Producto();
        p.setVendedorUsuario(dueno);
        aplicar(p, datos);
        if (p.getSku().isEmpty()) {
            p.setSku("SKU-" + Long.toString(System.currentTimeMillis(), 36).toUpperCase());
        }
        return ProductoResponse.desde(productos.save(p));
    }

    /** Reemplaza los datos editables. Solo el dueño del producto o un administrador. */
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest datos) {
        Producto p = buscar(id);
        verificarDueno(p);
        aplicar(p, datos);
        return ProductoResponse.desde(productos.save(p));
    }

    /** Elimina el producto. Las boletas antiguas conservan una copia de sus datos. */
    @Transactional
    public void eliminar(Long id) {
        Producto p = buscar(id);
        verificarDueno(p);
        boletas.desvincularProducto(id);
        calificaciones.borrarDeProducto(id);
        productos.delete(p);
    }

    private void aplicar(Producto p, ProductoRequest d) {
        Categoria categoria = categorias.findById(Textos.limpio(d.categoria()))
                .orElseThrow(() -> ApiException.datosInvalidos("Elige una categoría válida."));
        p.setNombre(Textos.limpio(d.nombre()));
        p.setDescripcion(Textos.limpio(d.descripcion()));
        p.setPrecio(d.precio());
        p.setStock(d.stock());
        p.setStockGuardado(d.stockGuardado());
        p.setCategoria(categoria);
        p.setUniversidad(Textos.limpio(d.universidad()));
        String nombreVendedor = p.getVendedorUsuario() != null ? p.getVendedorUsuario().getNombre() : "UniMarket";
        p.setVendedor(Textos.vacioSiNulo(d.vendedor(), nombreVendedor));
        p.setCondicion(Textos.vacioSiNulo(d.condicion(), "Nuevo (Sellado)"));
        p.setSku(Textos.limpio(d.sku()));
        p.setEntrega(Textos.vacioSiNulo(d.entrega(), "A convenir"));
        p.setDistancia(d.distancia() == null ? BigDecimal.ZERO : d.distancia());
        p.setUniversidadesVenta(new ArrayList<>(d.universidadesVenta() == null ? List.of() : d.universidadesVenta()));
        p.setFotos(new ArrayList<>(d.fotos() == null ? List.of() : d.fotos()));
    }

    private void verificarDueno(Producto p) {
        if (sesion.esAdmin()) return;
        Long idActual = sesion.principal().getId();
        if (p.getVendedorUsuario() == null || !p.getVendedorUsuario().getId().equals(idActual)) {
            throw ApiException.prohibido("Solo puedes modificar tus propios productos.");
        }
    }

    private Producto buscar(Long id) {
        return productos.findById(id).orElseThrow(() -> ApiException.noEncontrado("No se encontró el producto."));
    }
}
