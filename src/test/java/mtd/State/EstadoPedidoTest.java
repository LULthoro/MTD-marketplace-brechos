package mtd.state;

import mtd.exception.TransicaoInvalidaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EstadoPedido (comportamento padrao da interface)")
class EstadoPedidoTest {

    // Estado "vazio": so implementa getNome(). Todas as acoes usam o padrao da interface.
    private final EstadoPedido neutro = () -> "Neutro";

    @Test
    @DisplayName("acoesNaoSobrescritasDevemLancarTransicaoInvalida")
    void acoesNaoSobrescritasDevemLancarTransicaoInvalida() {
        assertThrows(TransicaoInvalidaException.class, neutro::pagar);
        assertThrows(TransicaoInvalidaException.class, neutro::enviar);
        assertThrows(TransicaoInvalidaException.class, neutro::entregar);
        assertThrows(TransicaoInvalidaException.class, neutro::cancelar);
    }

    @Test
    @DisplayName("mensagemDeveCitarAcaoENomeDoEstado")
    void mensagemDeveCitarAcaoENomeDoEstado() {
        TransicaoInvalidaException e =
                assertThrows(TransicaoInvalidaException.class, neutro::pagar);
        assertEquals("Nao e possivel pagar um pedido no estado 'Neutro'.", e.getMessage());
    }
}
