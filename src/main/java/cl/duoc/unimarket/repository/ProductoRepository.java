package cl.duoc.unimarket.repository;

import cl.duoc.unimarket.model.Producto;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findAllByOrderByCreadoEnDesc();

    List<Producto> findByVendedorUsuarioIdOrderByCreadoEnDesc(Long vendedorId);

    List<Producto> findByStockLessThanEqualOrderByStockAsc(int umbral);

    long countByCategoriaValor(String valor);

    /** Bloquea la fila mientras se procesa una compra (evita vender mas stock del que hay). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> buscarParaCompra(@Param("id") Long id);

    @Modifying
    @Query("update Producto p set p.vendedor = :nombre where p.vendedorUsuario.id = :usuarioId")
    int actualizarNombreVendedor(@Param("usuarioId") Long usuarioId, @Param("nombre") String nombre);

    @Modifying
    @Query("update Producto p set p.vendedorUsuario = null where p.vendedorUsuario.id = :usuarioId")
    int desvincularVendedor(@Param("usuarioId") Long usuarioId);
}
