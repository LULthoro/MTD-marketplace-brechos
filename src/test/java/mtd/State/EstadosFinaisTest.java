package mtd.state;

import mtd.exception.TransicaoInvalidaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Estados finais (Entregue e Cancelado)")
class EstadosFinaisTest {

    @Test
    @DisplayName("deveExporONomeDeCadaEstado")
    void deveExporONomeDeCadaEstado() {
        assertEquals("Entregue", new Entregue().getNome());
        assertEquals("Cancelado", new Cancelado().getNome());
    }

    @Test
    @DisplayName("entregueNaoDeveAceitarNenhumaAcao")
    void entregueNaoDeveAceitarNenhumaAcao() {
        EstadoPedido estado = new Entregue();
        assertThrows(TransicaoInvalidaException.class, estado::pagar);
        assertThrows(TransicaoInvalidaException.class, estado::enviar);
        assertThrows(TransicaoInvalidaException.class, estado::entregar);
        assertThrows(TransicaoInvalidaException.class, estado::cancelar);
    }

    @Test
    @DisplayName("canceladoNaoDeveAceitarNenhumaAcao")
    void canceladoNaoDeveAceitarNenhumaAcao() {
        EstadoPedido estado = new Cancelado();
        assertThrows(TransicaoInvalidaException.class, estado::pagar);
        assertThrows(TransicaoInvalidaException.class, estado::enviar);
        assertThrows(TransicaoInvalidaException.class, estado::entregar);
        assertThrows(TransicaoInvalidaException.class, estado::cancelar);
    }
}
