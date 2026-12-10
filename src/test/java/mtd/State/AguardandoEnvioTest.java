package mtd.state;

import mtd.exception.TransicaoInvalidaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Estado AguardandoEnvio")
class AguardandoEnvioTest {

    private final EstadoPedido estado = new AguardandoEnvio();

    @Test
    @DisplayName("enviarDeveLevarAEnviado")
    void enviarDeveLevarAEnviado() {
        assertInstanceOf(Enviado.class, estado.enviar());
    }

    @Test
    @DisplayName("cancelarDeveLevarACancelado")
    void cancelarDeveLevarACancelado() {
        assertInstanceOf(Cancelado.class, estado.cancelar());
    }

    @Test
    @DisplayName("naoDevePermitirPagarOuEntregar")
    void naoDevePermitirPagarOuEntregar() {
        assertThrows(TransicaoInvalidaException.class, estado::pagar);
        assertThrows(TransicaoInvalidaException.class, estado::entregar);
    }
}
