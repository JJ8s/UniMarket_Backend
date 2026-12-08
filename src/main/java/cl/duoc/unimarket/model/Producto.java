package cl.duoc.unimarket.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length = 1000)
    private String descripcion = "";

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio = BigDecimal.ZERO;

    /** Promedio de calificaciones (0 a 5). Solo lo cambia CalificacionService. */
    @Column(nullable = false, precision = 2, scale = 1)
    private BigDecimal calificacion = BigDecimal.ZERO;

    @Column(name = "calificaciones_cantidad", nullable = false)
    private int calificacionesCantidad = 0;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_valor", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 150)
    private String universidad = "";

    /** Nombre visible del vendedor (se copia del usuario). */
    @Column(nullable = false, length = 120)
    private String vendedor = "UniMarket";

    /** Usuario que publico el producto (puede quedar nulo si se elimina la cuenta). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendedor_id")
    private Usuario vendedorUsuario;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal distancia = BigDecimal.ZERO;

    @Column(nullable = false, length = 60)
    private String condicion = "Nuevo (Sellado)";

    @Column(nullable = false)
    private int stock = 0;

    /** Stock guardado cuando el vendedor pausa la publicacion. */
    @Column(name = "stock_guardado")
    private Integer stockGuardado;

    @Column(nullable = false, length = 60)
    private String sku = "";

    @Column(nullable = false, length = 255)
    private String entrega = "A convenir";

    @ElementCollection
    @CollectionTable(name = "producto_universidad_venta", joinColumns = @JoinColumn(name = "producto_id"))
    @Column(name = "universidad", length = 150)
    @OrderColumn(name = "orden")
    private List<String> universidadesVenta = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "producto_foto", joinColumns = @JoinColumn(name = "producto_id"))
    @Column(name = "foto", columnDefinition = "LONGTEXT")
    @OrderColumn(name = "orden")
    private List<String> fotos = new ArrayList<>();

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public BigDecimal getCalificacion() { return calificacion; }
    public void setCalificacion(BigDecimal calificacion) { this.calificacion = calificacion; }
    public int getCalificacionesCantidad() { return calificacionesCantidad; }
    public void setCalificacionesCantidad(int calificacionesCantidad) { this.calificacionesCantidad = calificacionesCantidad; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getUniversidad() { return universidad; }
    public void setUniversidad(String universidad) { this.universidad = universidad; }
    public String getVendedor() { return vendedor; }
    public void setVendedor(String vendedor) { this.vendedor = vendedor; }
    public Usuario getVendedorUsuario() { return vendedorUsuario; }
    public void setVendedorUsuario(Usuario vendedorUsuario) { this.vendedorUsuario = vendedorUsuario; }
    public BigDecimal getDistancia() { return distancia; }
    public void setDistancia(BigDecimal distancia) { this.distancia = distancia; }
    public String getCondicion() { return condicion; }
    public void setCondicion(String condicion) { this.condicion = condicion; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public Integer getStockGuardado() { return stockGuardado; }
    public void setStockGuardado(Integer stockGuardado) { this.stockGuardado = stockGuardado; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getEntrega() { return entrega; }
    public void setEntrega(String entrega) { this.entrega = entrega; }
    public List<String> getUniversidadesVenta() { return universidadesVenta; }
    public void setUniversidadesVenta(List<String> universidadesVenta) { this.universidadesVenta = universidadesVenta; }
    public List<String> getFotos() { return fotos; }
    public void setFotos(List<String> fotos) { this.fotos = fotos; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
