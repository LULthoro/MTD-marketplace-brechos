package mtd.state;

import mtd.model.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pedido reconstruido a partir de dados salvos")
class PedidoReconstrucaoTest {

    @Test
    @DisplayName("deveManterEstadoEHistoricoSalvos")
    void deveManterEstadoEHistoricoSalvos() {
        Pedido p = new Pedido(7L, 2L, new BigDecimal("50.00"),
                EstadoPedido.deNome("Enviado"), List.of("linha 1", "linha 2"));

        assertEquals("Enviado", p.getStatus());
        assertEquals(2, p.getHistorico().size());
    }

    @Test
    @DisplayName("reconstruidoDeveContinuarOFluxoNormalmente")
    void reconstruidoDeveContinuarOFluxoNormalmente() {
        Pedido p = new Pedido(7L, 2L, new BigDecimal("50.00"),
                EstadoPedido.deNome("Enviado"), List.of("linha 1"));

        p.entregar();

        assertEquals("Entregue", p.getStatus());
        assertEquals(2, p.getHistorico().size());
    }

    @Test
    @DisplayName("devePermitirAtribuirId")
    void devePermitirAtribuirId() {
        Pedido p = new Pedido(null, 1L, new BigDecimal("10.00"));
        p.setId(5L);
        assertEquals(5L, p.getId());
    }
}
