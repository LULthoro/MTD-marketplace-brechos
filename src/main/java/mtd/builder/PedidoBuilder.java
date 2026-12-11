package mtd.builder;

import mtd.model.Pedido;
import mtd.state.EstadoPedido;

import java.math.BigDecimal;
import java.util.List;

/**
 * <<Controle / Builder>> Monta um {@link Pedido} passo a passo, com metodos encadeados.
 *
 * Dois usos:
 * <ul>
 *   <li><b>Criacao</b> (novo pedido): informe so comprador e valor. O build() usa o construtor
 *       de criacao, que define o estado inicial e registra "Pedido criado" no historico.</li>
 *   <li><b>Reconstrucao</b> (lido do banco): informe tambem estado E historico. O build() usa o
 *       construtor de reconstrucao, que mantem o que foi salvo.</li>
 * </ul>
 *
 * O Builder NAO valida regras de negocio: isso continua sendo papel do PedidoValidator.
 * Cada Builder guarda os valores informados; use um novo para cada Pedido.
 */
public class PedidoBuilder {

    private Long id;
    private Long compradorId;
    private BigDecimal valorTotal;
    private EstadoPedido estado;
    private List<String> historico;

    public PedidoBuilder id(Long id) {
        this.id = id;
        return this;
    }

    public PedidoBuilder compradorId(Long compradorId) {
        this.compradorId = compradorId;
        return this;
    }

    public PedidoBuilder valorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
        return this;
    }

    public PedidoBuilder estado(EstadoPedido estado) {
        this.estado = estado;
        return this;
    }

    public PedidoBuilder historico(List<String> historico) {
        this.historico = historico;
        return this;
    }

    /**
     * @throws IllegalStateException se apenas um entre estado e historico foi informado
     *         (reconstrucao incompleta deixaria o pedido inconsistente).
     */
    public Pedido build() {
        if (estado == null && historico == null) {
            return new Pedido(id, compradorId, valorTotal);
        }
        if (estado == null || historico == null) {
            throw new IllegalStateException(
                    "Para reconstruir um pedido informe estado e historico juntos; para criar um novo, nenhum dos dois.");
        }
        return new Pedido(id, compradorId, valorTotal, estado, historico);
    }
}
