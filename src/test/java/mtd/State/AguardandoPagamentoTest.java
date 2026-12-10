package mtd.state;

import mtd.exception.TransicaoInvalidaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Estado AguardandoPagamento")
class AguardandoPagamentoTest {

    private final EstadoPedido estado = new AguardandoPagamento();

    @Test
    @DisplayName("pagarDeveLevarAAguardandoEnvio")
    void pagarDeveLevarAAguardandoEnvio() {
        assertInstanceOf(AguardandoEnvio.class, estado.pagar());
    }

    @Test
    @DisplayName("cancelarDeveLevarACancelado")
    void cancelarDeveLevarACancelado() {
        assertInstanceOf(Cancelado.class, estado.cancelar());
    }

    @Test
    @DisplayName("naoDevePermitirEnviarOuEntregar")
    void naoDevePermitirEnviarOuEntregar() {
        assertThrows(TransicaoInvalidaException.class, estado::enviar);
        assertThrows(TransicaoInvalidaException.class, estado::entregar);
    }
}
