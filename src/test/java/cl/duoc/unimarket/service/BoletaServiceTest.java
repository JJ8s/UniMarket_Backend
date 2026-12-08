package cl.duoc.unimarket.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.unimarket.dto.BoletaRequest;
import cl.duoc.unimarket.dto.BoletaResponse;
import cl.duoc.unimarket.dto.LineaCompraRequest;
import cl.duoc.unimarket.exception.ApiException;
import cl.duoc.unimarket.model.*;
import cl.duoc.unimarket.repository.BoletaRepository;
import cl.duoc.unimarket.repository.ProductoRepository;
import cl.duoc.unimarket.security.SesionActual;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock BoletaRepository boletas;
    @Mock ProductoRepository productos;
    @Mock SesionActual sesion;
    @InjectMocks BoletaService servicio;

    Usuario cliente;
    Producto brownies;

    @BeforeEach
    void preparar() {
        cliente = new Usuario();
        cliente.setId(3L);
        cliente.setNombre("Juan Pérez");
        cliente.setCorreo("cliente@unimarket.cl");

        brownies = new Producto();
        brownies.setId(1L);
        brownies.setNombre("Brownies");
        brownies.setPrecio(new BigDecimal("2.50"));
        brownies.setStock(10);
        brownies.setVendedor("María");
        brownies.setCategoria(new Categoria("snacks", "Snacks", ""));
    }

    @Test
    void comprarDescuentaStockYCalculaElTotalConElPrecioDeLaBase() {
        when(sesion.usuario()).thenReturn(cliente);
        when(productos.buscarParaCompra(1L)).thenReturn(Optional.of(brownies));
        when(boletas.save(any(Boleta.class))).thenAnswer(inv -> {
            Boleta b = inv.getArgument(0);
            b.setId(7L);
            return b;
        });

        BoletaResponse r = servicio.crear(new BoletaRequest(List.of(new LineaCompraRequest(1L, 4)), "Débito", "1111", "A1"));

        assertThat(brownies.getStock()).isEqualTo(6);
        assertThat(r.total()).isEqualByComparingTo("10.00");
        assertThat(r.folio()).isEqualTo("BOL-100007");
        assertThat(r.cliente().correo()).isEqualTo("cliente@unimarket.cl");
        assertThat(r.lineas()).hasSize(1);
        assertThat(r.estado()).isEqualTo("Pagada");
    }

    @Test
    void comprarConStockInsuficienteFallaYNoGuarda() {
        when(sesion.usuario()).thenReturn(cliente);
        when(productos.buscarParaCompra(1L)).thenReturn(Optional.of(brownies));

        BoletaRequest pedido = new BoletaRequest(List.of(new LineaCompraRequest(1L, 50)), "Débito", "1111", "A1");

        assertThatThrownBy(() -> servicio.crear(pedido))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Stock insuficiente");
        verify(boletas, never()).save(any());
    }

    @Test
    void comprarUnProductoQueNoExisteFalla() {
        when(sesion.usuario()).thenReturn(cliente);
        when(productos.buscarParaCompra(99L)).thenReturn(Optional.empty());

        BoletaRequest pedido = new BoletaRequest(List.of(new LineaCompraRequest(99L, 1)), "Débito", "1111", "A1");

        assertThatThrownBy(() -> servicio.crear(pedido)).hasMessage("Un producto de tu bolsa ya no existe.");
    }

    @Test
    void cambiarEstadoRechazaEstadosDesconocidos() {
        assertThatThrownBy(() -> servicio.cambiarEstado("BOL-100001", "Regalada"))
                .isInstanceOf(ApiException.class)
                .hasMessage("Estado no válido.");
    }

    @Test
    void elFolioSeArmaDesdeElId() {
        assertThat(BoletaService.folioPara(1L)).isEqualTo("BOL-100001");
    }
}
