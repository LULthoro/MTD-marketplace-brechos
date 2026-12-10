package mtd.state;

/** <<Controle / State Concreto>> Pagamento confirmado; aceita envio ou cancelamento. */
public class AguardandoEnvio implements EstadoPedido {

    @Override
    public String getNome() {
        return "Aguardando Envio";
    }

    @Override
    public EstadoPedido enviar() {
        return new Enviado();
    }

    @Override
    public EstadoPedido cancelar() {
        return new Cancelado();
    }
}
