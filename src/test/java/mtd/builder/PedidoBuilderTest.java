package mtd.builder;

import mtd.exception.ValidationException;
import mtd.model.Pedido;
import mtd.state.EstadoPedido;
import mtd.validator.PedidoValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PedidoBuilder")
class PedidoBuilderTest {

    @Test
    @DisplayName("criacaoDeveUsarEstadoInicialEHistorico")
    void criacaoDeveUsarEstadoInicialEHistorico() {
        Pedido p = new PedidoBuilder()
                .compradorId(1L)
                .valorTotal(new BigDecimal("99.90"))
                .build();

        assertNull(p.getId());
        assertEquals(1L, p.getCompradorId());
        assertEquals(new BigDecimal("99.90"), p.getValorTotal());
        assertEquals("Aguardando Pagamento", p.getStatus());
        assertEquals(1, p.getHistorico().size());
    }

    @Test
    @DisplayName("devePermitirInformarId")
    void devePermitirInformarId() {
        Pedido p = new PedidoBuilder().id(5L).compradorId(1L).valorTotal(BigDecimal.TEN).build();
        assertEquals(5L, p.getId());
    }

    @Test
    @DisplayName("reconstrucaoDeveManterEstadoEHistorico")
    void reconstrucaoDeveManterEstadoEHistorico() {
        Pedido p = new PedidoBuilder()
                .id(7L)
                .compradorId(2L)
                .valorTotal(BigDecimal.TEN)
                .estado(EstadoPedido.deNome("Enviado"))
                .historico(List.of("evento 1", "evento 2"))
                .build();

        assertEquals("Enviado", p.getStatus());
        assertEquals(2, p.getHistorico().size());
    }

    @Test
    @DisplayName("deveRejeitarReconstrucaoSoComEstado")
    void deveRejeitarReconstrucaoSoComEstado() {
        PedidoBuilder builder = new PedidoBuilder()
                .compradorId(1L)
                .valorTotal(BigDecimal.TEN)
                .estado(EstadoPedido.deNome("Enviado"));

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    @DisplayName("deveRejeitarReconstrucaoSoComHistorico")
    void deveRejeitarReconstrucaoSoComHistorico() {
        PedidoBuilder builder = new PedidoBuilder()
                .compradorId(1L)
                .valorTotal(BigDecimal.TEN)
                .historico(List.of("evento"));

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    @DisplayName("naoDeveValidarRegrasDeNegocio_issoEPapelDoValidator")
    void naoDeveValidarRegrasDeNegocio_issoEPapelDoValidator() {
        Pedido semComprador = new PedidoBuilder().valorTotal(BigDecimal.TEN).build();

        assertNull(semComprador.getCompradorId());
        assertThrows(ValidationException.class, () -> new PedidoValidator().validar(semComprador));
    }
}
