package mtd.repository;

import mtd.infra.persistence.ram.PedidoRepositoryRam;
import mtd.model.Pedido;
import mtd.state.EstadoPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PedidoRepositoryRam")
class PedidoRepositoryRamTest {

    private PedidoRepository repo;

    @BeforeEach
    void setUp() {
        repo = new PedidoRepositoryRam();
    }

    private Pedido novoPedido(Long id) {
        return new Pedido(id, 1L, new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("deveGerarIdQuandoNulo")
    void deveGerarIdQuandoNulo() {
        Pedido salvo = repo.salvar(novoPedido(null));
        assertEquals(1L, salvo.getId());
        assertEquals(2L, repo.salvar(novoPedido(null)).getId());
    }

    @Test
    @DisplayName("deveManterIdInformadoEAjustarOGerador")
    void deveManterIdInformadoEAjustarOGerador() {
        repo.salvar(novoPedido(10L));
        assertEquals(11L, repo.salvar(novoPedido(null)).getId());
    }

    @Test
    @DisplayName("deveBuscarPedidoPorId")
    void deveBuscarPedidoPorId() {
        repo.salvar(novoPedido(1L));
        assertTrue(repo.buscarPorId(1L).isPresent());
    }

    @Test
    @DisplayName("deveRetornarVazioParaIdInexistenteOuNulo")
    void deveRetornarVazioParaIdInexistenteOuNulo() {
        assertTrue(repo.buscarPorId(99L).isEmpty());
        assertTrue(repo.buscarPorId(null).isEmpty());
    }

    @Test
    @DisplayName("deveListarTodosOsPedidos")
    void deveListarTodosOsPedidos() {
        repo.salvar(novoPedido(1L));
        repo.salvar(novoPedido(2L));
        assertEquals(2, repo.listarTodos().size());
    }

    @Test
    @DisplayName("deveAtualizarPedidoExistente")
    void deveAtualizarPedidoExistente() {
        repo.salvar(novoPedido(1L));
        Pedido enviado = new Pedido(1L, 1L, new BigDecimal("100.00"),
                EstadoPedido.deNome("Enviado"), List.of("historico"));

        repo.atualizar(enviado);

        assertEquals("Enviado", repo.buscarPorId(1L).get().getStatus());
    }

    @Test
    @DisplayName("atualizarPedidoInexistenteNaoDeveCriarRegistro")
    void atualizarPedidoInexistenteNaoDeveCriarRegistro() {
        repo.atualizar(novoPedido(5L));
        assertEquals(0, repo.contar());
    }

    @Test
    @DisplayName("deveContarPedidos")
    void deveContarPedidos() {
        assertEquals(0, repo.contar());
        repo.salvar(novoPedido(null));
        assertEquals(1, repo.contar());
    }
}
