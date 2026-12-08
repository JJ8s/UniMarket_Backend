package cl.duoc.unimarket.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.unimarket.dto.CategoriaRequest;
import cl.duoc.unimarket.model.Categoria;
import cl.duoc.unimarket.repository.CategoriaRepository;
import cl.duoc.unimarket.repository.ProductoRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock CategoriaRepository categorias;
    @Mock ProductoRepository productos;
    @InjectMocks CategoriaService servicio;

    @Test
    void elIdentificadorSeGeneraSinTildesNiSimbolos() {
        assertThat(Textos.slug("Tecnología & Electrónica")).isEqualTo("tecnologia-electronica");
    }

    @Test
    void crearCategoriaNueva() {
        when(categorias.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        var r = servicio.crear(new CategoriaRequest("Deportes", "Balones"));

        assertThat(r.valor()).isEqualTo("deportes");
        assertThat(r.etiqueta()).isEqualTo("Deportes");
    }

    @Test
    void noSeEliminaUnaCategoriaConProductos() {
        when(categorias.findById("snacks")).thenReturn(Optional.of(new Categoria("snacks", "Snacks", "")));
        when(productos.countByCategoriaValor("snacks")).thenReturn(2L);

        assertThatThrownBy(() -> servicio.eliminar("snacks"))
                .hasMessage("No se puede eliminar: 2 artículo(s) usan esta categoría.");
        verify(categorias, never()).delete(any());
    }
}
