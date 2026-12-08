package cl.duoc.unimarket.repository;

import cl.duoc.unimarket.model.Calificacion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    Optional<Calificacion> findByProductoIdAndUsuarioId(Long productoId, Long usuarioId);

    long countByProductoId(Long productoId);

    @Query("select coalesce(avg(c.puntaje), 0.0) from Calificacion c where c.producto.id = :productoId")
    double promedioDeProducto(@Param("productoId") Long productoId);

    @Modifying
    @Query("delete from Calificacion c where c.usuario.id = :usuarioId")
    int borrarDeUsuario(@Param("usuarioId") Long usuarioId);

    @Modifying
    @Query("delete from Calificacion c where c.producto.id = :productoId")
    int borrarDeProducto(@Param("productoId") Long productoId);
}
