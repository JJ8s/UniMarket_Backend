package cl.duoc.unimarket.config;

import cl.duoc.unimarket.model.*;
import cl.duoc.unimarket.repository.BoletaRepository;
import cl.duoc.unimarket.repository.CategoriaRepository;
import cl.duoc.unimarket.repository.ProductoRepository;
import cl.duoc.unimarket.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga datos de prueba la primera vez que se levanta la API (si la tabla usuario esta vacia).
 * Cuentas: admin@unimarket.cl / admin123, vendedor@unimarket.cl / vendedor123, cliente@unimarket.cl / cliente123
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final BoletaRepository boletas;
    private final PasswordEncoder encoder;

    public DatosIniciales(UsuarioRepository usuarios, CategoriaRepository categorias, ProductoRepository productos,
                          BoletaRepository boletas, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.productos = productos;
        this.boletas = boletas;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarios.count() > 0) return;
        log.info("Base vacía: cargando datos de ejemplo de UniMarket...");

        Usuario admin = usuario("Administrador UniMarket", "@admin", "admin@unimarket.cl", "admin123", Rol.ADMIN);
        usuario("Vendedor UniMarket", "@vendedor", "vendedor@unimarket.cl", "vendedor123", Rol.VENDEDOR);
        Usuario cliente = usuario("Juan Pérez", "@juanperez", "cliente@unimarket.cl", "cliente123", Rol.CLIENTE);
        Usuario maria = usuario("María González", "@mariag", "maria@unimarket.cl", "maria123", Rol.CLIENTE);

        Categoria snacks = categorias.save(new Categoria("snacks", "Snacks & Comida", "Comida casera, dulces y bebidas."));
        Categoria ropa = categorias.save(new Categoria("ropa", "Ropa & Accesorios", "Ropa de segunda mano y accesorios."));
        Categoria tecno = categorias.save(new Categoria("tecnologia", "Tecnología & Electrónica", "Calculadoras, audífonos, cables y más."));
        categorias.save(new Categoria("libros", "Libros & Material de Estudio", "Textos, apuntes y útiles."));
        categorias.save(new Categoria("otros", "Otros", "Todo lo que no entra en otra categoría."));

        Producto brownies = producto("Brownies de Chocolate Caseros", "Brownies con chispas de chocolate, hechos en casa.",
                2.5, snacks, maria, "Casero", 10, "Entrada de la sede");
        Producto calculadora = producto("Calculadora Científica Casio fx-991LA X", "Como nueva, con estuche.",
                15, tecno, maria, "Usado", 1, "Biblioteca - Entrada");
        Producto chaqueta = producto("Chaqueta Denim Vintage", "Talla M, excelente estado, estilo retro.",
                20, ropa, admin, "2da Mano", 3, "A convenir por chat");
        producto("Bebida Energética 473ml", "Lata fría, directo del kiosco.", 3, snacks, admin, "Nuevo", 25, "Kiosco Central");

        boleta(cliente, List.of(new Linea(chaqueta, 1)), EstadoBoleta.Pagada, 12);
        boleta(cliente, List.of(new Linea(brownies, 4), new Linea(calculadora, 1)), EstadoBoleta.Pagada, 5);
        boleta(cliente, List.of(new Linea(brownies, 2)), EstadoBoleta.Pendiente, 1);
        log.info("Datos de ejemplo listos.");
    }

    private Usuario usuario(String nombre, String alias, String correo, String clave, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setNombreUsuario(alias);
        u.setCorreo(correo);
        u.setContrasena(encoder.encode(clave));
        u.setUniversidad("Instituto Profesional DUOC UC - Sede Alameda");
        u.setRol(rol);
        return usuarios.save(u);
    }

    private Producto producto(String nombre, String descripcion, double precio, Categoria categoria, Usuario vendedor,
                              String condicion, int stock, String entrega) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(BigDecimal.valueOf(precio));
        p.setCategoria(categoria);
        p.setVendedorUsuario(vendedor);
        p.setVendedor(vendedor.getNombre());
        p.setUniversidad(vendedor.getUniversidad());
        p.setCondicion(condicion);
        p.setStock(stock);
        p.setSku("SKU-" + nombre.substring(0, 4).toUpperCase().replace(' ', '-'));
        p.setEntrega(entrega);
        return productos.save(p);
    }

    private record Linea(Producto producto, int cantidad) {}

    private void boleta(Usuario cliente, List<Linea> lineas, EstadoBoleta estado, int haceDias) {
        Boleta b = new Boleta();
        b.setFolio("TMP-" + System.nanoTime() % 1_000_000_000L);
        b.setUsuario(cliente);
        b.setClienteNombre(cliente.getNombre());
        b.setClienteCorreo(cliente.getCorreo());
        b.setEstado(estado);
        b.setMetodoPago("Débito");
        b.setUltimosDigitos("4242");
        b.setAutorizacion("EJ" + haceDias);
        b.setCreadaEn(LocalDateTime.now().minusDays(haceDias));
        BigDecimal total = BigDecimal.ZERO;
        for (Linea linea : lineas) {
            Producto p = linea.producto();
            int cantidad = linea.cantidad();
            DetalleBoleta d = new DetalleBoleta();
            d.setProducto(p);
            d.setProductoIdOriginal(p.getId());
            d.setNombre(p.getNombre());
            d.setCategoria(p.getCategoria().getValor());
            d.setVendedor(p.getVendedor());
            d.setPrecio(p.getPrecio());
            d.setCantidad(cantidad);
            b.agregarDetalle(d);
            total = total.add(d.subtotal());
        }
        b.setTotal(total);
        Boleta guardada = boletas.save(b);
        guardada.setFolio("BOL-" + (100000 + guardada.getId()));
    }
}
