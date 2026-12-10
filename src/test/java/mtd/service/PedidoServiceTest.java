package mtd.service;

import mtd.exception.TransicaoInvalidaException;
import mtd.exception.ValidationException;
import mtd.infra.persistence.ram.PedidoRepositoryRam;
import mtd.model.Pedido;
import mtd.validator.PedidoValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PedidoService")
class PedidoServiceTest {

    private PedidoService service;

    @BeforeEach
    void setUp() {
        service = new PedidoService(new PedidoRepositoryRam(), new PedidoValidator());
    }

    private Pedido criarPedidoValido() {
        return service.criarPedido(new Pedido(null, 1L, new BigDecimal("120.00")));
    }

    @Test
    @DisplayName("deveCriarPedidoComIdEStatusInicial")
    void deveCriarPedidoComIdEStatusInicial() {
        Pedido p = criarPedidoValido();
        assertNotNull(p.getId());
        assertEquals("Aguardando Pagamento", p.getStatus());
    }

    @Test
    @DisplayName("deveRejeitarPedidoInvalidoENaoPersistir")
    void deveRejeitarPedidoInvalidoENaoPersistir() {
        assertThrows(ValidationException.class,
                () -> service.criarPedido(new Pedido(null, 1L, new BigDecimal("-1.00"))));
        assertEquals(0, service.contarPedidos());
    }

    @Test
    @DisplayName("devePersistirTransicoesDoFluxoCompleto")
    void devePersistirTransicoesDoFluxoCompleto() {
        Long id = criarPedidoValido().getId();

        service.pagarPedido(id);
        assertEquals("Aguardando Envio", service.buscarPorId(id).get().getStatus());
        service.enviarPedido(id);
        assertEquals("Enviado", service.buscarPorId(id).get().getStatus());
        service.entregarPedido(id);
        assertEquals("Entregue", service.buscarPorId(id).get().getStatus());
    }

    @Test
    @DisplayName("devePermitirCancelarPedidoPago")
    void devePermitirCancelarPedidoPago() {
        Long id = criarPedidoValido().getId();
        service.pagarPedido(id);
        service.cancelarPedido(id);
        assertEquals("Cancelado", service.buscarPorId(id).get().getStatus());
    }

    @Test
    @DisplayName("transicaoInvalidaDeveLancarEManterOEstado")
    void transicaoInvalidaDeveLancarEManterOEstado() {
        Long id = criarPedidoValido().getId();
        assertThrows(TransicaoInvalidaException.class, () -> service.enviarPedido(id));
        assertEquals("Aguardando Pagamento", service.buscarPorId(id).get().getStatus());
    }

    @Test
    @DisplayName("deveRejeitarTransicaoDePedidoInexistente")
    void deveRejeitarTransicaoDePedidoInexistente() {
        assertThrows(ValidationException.class, () -> service.pagarPedido(99L));
    }

    @Test
    @DisplayName("deveListarEContarPedidos")
    void deveListarEContarPedidos() {
        criarPedidoValido();
        criarPedidoValido();
        assertEquals(2, service.listarTodosPedidos().size());
        assertEquals(2, service.contarPedidos());
    }
}
