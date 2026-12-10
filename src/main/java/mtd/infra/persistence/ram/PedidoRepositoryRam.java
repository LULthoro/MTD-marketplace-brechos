package mtd.infra.persistence.ram;

import mtd.model.Pedido;
import mtd.repository.PedidoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class PedidoRepositoryRam implements PedidoRepository {

    private final Map<Long, Pedido> pedidos = new ConcurrentHashMap<>();
    private final AtomicLong geradorId = new AtomicLong(1);

    @Override
    public Pedido salvar(Pedido pedido) {
        if (pedido.getId() == null) {
            pedido.setId(geradorId.getAndIncrement());
        } else {
            geradorId.updateAndGet(atual -> Math.max(atual, pedido.getId() + 1));
        }
        pedidos.put(pedido.getId(), pedido);
        return pedido;
    }

    @Override
    public Optional<Pedido> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(pedidos.get(id));
    }

    @Override
    public List<Pedido> listarTodos() {
        return new ArrayList<>(pedidos.values());
    }

    @Override
    public void atualizar(Pedido pedido) {
        if (pedido.getId() != null && pedidos.containsKey(pedido.getId())) {
            pedidos.put(pedido.getId(), pedido);
        }
    }

    @Override
    public int contar() {
        return pedidos.size();
    }
}
