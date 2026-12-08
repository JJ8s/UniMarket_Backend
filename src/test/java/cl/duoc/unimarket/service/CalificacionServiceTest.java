package cl.duoc.unimarket.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cl.duoc.unimarket.model.Calificacion;
import cl.duoc.unimarket.model.Categoria;
import cl.duoc.unimarket.model.EstadoBoleta;
import cl.duoc.unimarket.model.Producto;
import cl.duoc.unimarket.model.Usuario;
import cl.duoc.unimarket.repository.BoletaRepository;
import cl.duoc.unimarket.repository.CalificacionRepository;
import cl.duoc.unimarket.repository.ProductoRepository;
import cl.duoc.unimarket.security.SesionActual;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalificacionServiceTest {

    @Mock CalificacionRepository calificaciones;
    @Mock ProductoRepository productos;
    @Mock BoletaRepository boletas;
    @Mock SesionActual sesion;
    @InjectMocks CalificacionService servicio;

    Usuario comprador;
    Usuario vendedora;
    Producto producto;

    @BeforeEach
    void preparar() {
        comprador = new Usuario();
        comprador.setId(3L);
        comprador.setCorreo("cliente@unimarket.cl");
        vendedora = new Usuario();
        vendedora.setId(4L);
        producto = new Producto();
        producto.setId(1L);
        producto.setVendedorUsuario(vendedora);
        producto.setCategoria(new Categoria("snacks", "Snacks", ""));
    }

    @Test
    void noPuedeCalificarSiNoLoCompro() {
        when(productos.findById(1L)).thenReturn(Optional.of(producto));
        when(boletas.contarCompras(3L, "cliente@unimarket.cl", 1L, EstadoBoleta.Pagada)).thenReturn(0L);

        assertThat(servicio.motivoNoCalificar(comprador, 1L)).isEqualTo("Solo puedes calificar artículos que compraste.");
    }

    @Test
    void noPuedeCalificarSuPropioProducto() {
        when(productos.findById(1L)).thenReturn(Optional.of(producto));

        assertThat(servicio.motivoNoCalificar(vendedora, 1L)).isEqualTo("No puedes calificar tu propio artículo.");
    }

    @Test
    void calificarRecalculaElPromedio() {
        when(sesion.usuario()).thenReturn(comprador);
        when(productos.findById(1L)).thenReturn(Optional.of(producto));
        when(boletas.contarCompras(anyLong(), anyString(), eq(1L), eq(EstadoBoleta.Pagada))).thenReturn(1L);
        when(calificaciones.findByProductoIdAndUsuarioId(1L, 3L)).thenReturn(Optional.empty());
        when(calificaciones.saveAndFlush(any(Calificacion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(calificaciones.promedioDeProducto(1L)).thenReturn(4.666);
        when(calificaciones.countByProductoId(1L)).thenReturn(3L);
        when(productos.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        var r = servicio.calificar(1L, 5);

        assertThat(r.calificacion()).isEqualByComparingTo("4.7");
        assertThat(r.calificacionesCantidad()).isEqualTo(3);
    }

    @Test
    void puntajeFueraDeRangoFalla() {
        assertThatThrownBy(() -> servicio.calificar(1L, 6)).hasMessage("Elige entre 1 y 5 estrellas.");
    }
}
