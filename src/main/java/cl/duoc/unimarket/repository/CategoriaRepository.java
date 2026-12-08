package cl.duoc.unimarket.repository;

import cl.duoc.unimarket.model.Categoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, String> {
    List<Categoria> findAllByOrderByEtiquetaAsc();
    boolean existsByEtiquetaIgnoreCase(String etiqueta);
    boolean existsByEtiquetaIgnoreCaseAndValorNot(String etiqueta, String valor);
}
