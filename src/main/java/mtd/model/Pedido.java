package mtd.model;

import mtd.state.AguardandoPagamento;
import mtd.state.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <<Entidade / Contexto do State>> Pedido do marketplace.
 *
 * Os dados da compra (comprador e valor) sao finais (RNF06); o id e atribuido pelo repositorio. So o estado
 * muda, e cada mudanca fica registrada no historico de auditoria.
 */
public class Pedido {

    private Long id;
    private final Long compradorId;
    private final BigDecimal valorTotal;
    private EstadoPedido estado;
    private final List<String> historico = new ArrayList<>();

    public Pedido(Long id, Long compradorId, BigDecimal valorTotal) {
        this.id = id;
        this.compradorId = compradorId;
        this.valorTotal = valorTotal;
        this.estado = new AguardandoPagamento();
        registrar("Pedido criado em '" + estado.getNome() + "'");
    }

    public void pagar()    { transitar(estado.pagar()); }
    public void enviar()   { transitar(estado.enviar()); }
    public void entregar() { transitar(estado.entregar()); }
    public void cancelar() { transitar(estado.cancelar()); }

    /**
     * Reconstroi um Pedido ja existente (ex.: lido do banco de dados), mantendo
     * o estado e o historico salvos. Nao registra novo evento de criacao.
     */
    public Pedido(Long id, Long compradorId, BigDecimal valorTotal,
                  EstadoPedido estado, List<String> historico) {
        this.id = id;
        this.compradorId = compradorId;
        this.valorTotal = valorTotal;
        this.estado = estado;
        this.historico.addAll(historico);
    }

    private void transitar(EstadoPedido novo) {
        String anterior = estado.getNome();
        this.estado = novo;
        registrar("'" + anterior + "' -> '" + novo.getNome() + "'");
    }

    private void registrar(String mensagem) {
        historico.add(LocalDateTime.now() + " | " + mensagem);
    }

    public Long getId()               { return id; }
    /** Usado pelo repositorio para atribuir o id gerado ao salvar. */
    public void setId(Long id)        { this.id = id; }
    public Long getCompradorId()      { return compradorId; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public String getStatus()         { return estado.getNome(); }
    public List<String> getHistorico() { return Collections.unmodifiableList(historico); }

    @Override
    public String toString() {
        return "Pedido{id=" + id + ", compradorId=" + compradorId
                + ", valorTotal=" + valorTotal + ", status='" + getStatus() + "'}";
    }
}
