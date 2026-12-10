package mtd.state;

/** <<Controle / State Concreto>> Pedido criado; aceita pagamento ou cancelamento. */
public class AguardandoPagamento implements EstadoPedido {

    @Override
    public String getNome() {
        return "Aguardando Pagamento";
    }

    @Override
    public EstadoPedido pagar() {
        return new AguardandoEnvio();
    }

    @Override
    public EstadoPedido cancelar() {
        return new Cancelado();
    }
}
