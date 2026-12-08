package cl.duoc.unimarket.service;

import cl.duoc.unimarket.dto.CategoriaRequest;
import cl.duoc.unimarket.dto.CategoriaResponse;
import cl.duoc.unimarket.exception.ApiException;
import cl.duoc.unimarket.model.Categoria;
import cl.duoc.unimarket.repository.CategoriaRepository;
import cl.duoc.unimarket.repository.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    public List<CategoriaResponse> listar() {
        return categorias.findAllByOrderByEtiquetaAsc().stream().map(CategoriaResponse::desde).toList();
    }

    public CategoriaResponse obtener(String valor) {
        return CategoriaResponse.desde(buscar(valor));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest datos) {
        String etiqueta = Textos.limpio(datos.etiqueta());
        String valor = Textos.slug(etiqueta);
        if (valor.isEmpty()) throw ApiException.datosInvalidos("El nombre debe tener letras o números.");
        if (categorias.existsById(valor) || categorias.existsByEtiquetaIgnoreCase(etiqueta)) {
            throw ApiException.conflicto("Ya existe una categoría con ese nombre.");
        }
        Categoria nueva = new Categoria(valor, etiqueta, Textos.limpio(datos.descripcion()));
        return CategoriaResponse.desde(categorias.save(nueva));
    }

    /** El valor (identificador) no cambia; solo el nombre visible y la descripcion. */
    @Transactional
    public CategoriaResponse actualizar(String valor, CategoriaRequest datos) {
        Categoria categoria = buscar(valor);
        String etiqueta = Textos.limpio(datos.etiqueta());
        if (categorias.existsByEtiquetaIgnoreCaseAndValorNot(etiqueta, valor)) {
            throw ApiException.conflicto("Ya existe otra categoría con ese nombre.");
        }
        categoria.setEtiqueta(etiqueta);
        categoria.setDescripcion(Textos.limpio(datos.descripcion()));
        return CategoriaResponse.desde(categorias.save(categoria));
    }

    @Transactional
    public void eliminar(String valor) {
        Categoria categoria = buscar(valor);
        long enUso = productos.countByCategoriaValor(valor);
        if (enUso > 0) {
            throw ApiException.conflicto("No se puede eliminar: " + enUso + " artículo(s) usan esta categoría.");
        }
        categorias.delete(categoria);
    }

    private Categoria buscar(String valor) {
        return categorias.findById(valor).orElseThrow(() -> ApiException.noEncontrado("No se encontró la categoría."));
    }
}
