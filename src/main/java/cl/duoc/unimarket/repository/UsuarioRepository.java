package cl.duoc.unimarket.repository;

import cl.duoc.unimarket.model.Rol;
import cl.duoc.unimarket.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
    long countByRol(Rol rol);
    List<Usuario> findAllByOrderByCreadoEnAsc();
}
