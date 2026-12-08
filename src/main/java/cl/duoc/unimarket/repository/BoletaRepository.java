package cl.duoc.unimarket.repository;

import cl.duoc.unimarket.model.Boleta;
import cl.duoc.unimarket.model.EstadoBoleta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    Optional<Boleta> findByFolio(String folio);

    List<Boleta> findAllByOrderByCreadaEnDesc();

    List<Boleta> findByClienteCorreoIgnoreCaseOrderByCreadaEnDesc(String correo);

    /** Cuantas lineas de boletas (con ese estado) del usuario incluyen el producto. */
    @Query("""
           select count(d) from DetalleBoleta d
             join d.boleta b
             left join b.usuario u
           where d.productoIdOriginal = :productoId
             and b.estado = :estado
             and (u.id = :usuarioId or lower(b.clienteCorreo) = lower(:correo))
           """)
    long contarCompras(@Param("usuarioId") Long usuarioId,
                                  @Param("correo") String correo,
                                  @Param("productoId") Long productoId,
                                  @Param("estado") EstadoBoleta estado);

    @Modifying
    @Query("update Boleta b set b.usuario = null where b.usuario.id = :usuarioId")
    int desvincularUsuario(@Param("usuarioId") Long usuarioId);

    @Modifying
    @Query("update DetalleBoleta d set d.producto = null where d.producto.id = :productoId")
    int desvincularProducto(@Param("productoId") Long productoId);

    @Query("select coalesce(max(b.id), 0) from Boleta b")
    long ultimoId();
}
