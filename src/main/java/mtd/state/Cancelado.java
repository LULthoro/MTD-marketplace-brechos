package mtd.state;

/** <<Controle / State Concreto>> Estado final: nenhuma transicao permitida. */
public class Cancelado implements EstadoPedido {

    @Override
    public String getNome() {
        return "Cancelado";
    }
    /** é só isso mesmo, pelo menos por enquanto */
}
