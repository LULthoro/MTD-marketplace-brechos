package mtd.state;

/** <<Controle / State Concreto>> Estado final: nenhuma transicao permitida. */
public class Entregue implements EstadoPedido {

    @Override
    public String getNome() {
        return "Entregue";
    }
}
