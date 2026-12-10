package mtd.state;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EstadoPedido.deNome")
class EstadoPedidoDeNomeTest {

    @Test
    @DisplayName("deveReconstruirCadaEstadoPeloNome")
    void deveReconstruirCadaEstadoPeloNome() {
        assertInstanceOf(AguardandoPagamento.class, EstadoPedido.deNome("Aguardando Pagamento"));
        assertInstanceOf(AguardandoEnvio.class, EstadoPedido.deNome("Aguardando Envio"));
        assertInstanceOf(Enviado.class, EstadoPedido.deNome("Enviado"));
        assertInstanceOf(Entregue.class, EstadoPedido.deNome("Entregue"));
        assertInstanceOf(Cancelado.class, EstadoPedido.deNome("Cancelado"));
    }

    @Test
    @DisplayName("deveRejeitarNomeDesconhecido")
    void deveRejeitarNomeDesconhecido() {
        assertThrows(IllegalArgumentException.class, () -> EstadoPedido.deNome("Inexistente"));
    }

    @Test
    @DisplayName("deveRejeitarNomeNulo")
    void deveRejeitarNomeNulo() {
        assertThrows(IllegalArgumentException.class, () -> EstadoPedido.deNome(null));
    }
}
