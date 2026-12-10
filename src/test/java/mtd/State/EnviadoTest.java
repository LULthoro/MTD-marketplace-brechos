package mtd.state;

import mtd.exception.TransicaoInvalidaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Estado Enviado")
class EnviadoTest {

    private final EstadoPedido estado = new Enviado();

    @Test
    @DisplayName("entregarDeveLevarAEntregue")
    void entregarDeveLevarAEntregue() {
        assertInstanceOf(Entregue.class, estado.entregar());
    }

    @Test
    @DisplayName("naoDevePermitirPagarEnviarOuCancelar")
    void naoDevePermitirPagarEnviarOuCancelar() {
        assertThrows(TransicaoInvalidaException.class, estado::pagar);
        assertThrows(TransicaoInvalidaException.class, estado::enviar);
        assertThrows(TransicaoInvalidaException.class, estado::cancelar);
    }
}
