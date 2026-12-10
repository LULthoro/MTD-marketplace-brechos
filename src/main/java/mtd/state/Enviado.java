package mtd.state;

/** <<Controle / State Concreto>> Pedido a caminho; so pode ser entregue. */
public class Enviado implements EstadoPedido {

    @Override
    public String getNome() {
        return "Enviado";
    }

    @Override
    public EstadoPedido entregar() {
        return new Entregue();
    }
}
