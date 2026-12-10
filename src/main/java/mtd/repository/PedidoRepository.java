package mtd.repository;

import mtd.model.Pedido;

import java.util.List;
import java.util.Optional;

/**
 * <<Fronteira / Repository Interface>> Contrato de persistencia de Pedido.
 *
 * Nao ha metodo deletar: pedidos finalizados nao podem ser excluidos (RNF06).
 */
public interface PedidoRepository {

    Pedido salvar(Pedido pedido);

    Optional<Pedido> buscarPorId(Long id);

    List<Pedido> listarTodos();

    void atualizar(Pedido pedido);

    int contar();
}
