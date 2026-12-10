package mtd.state;

import mtd.exception.TransicaoInvalidaException;

/**
 * <<Controle / State>> Interface do padrao State para o Pedido.
 *
 * Cada acao devolve o PROXIMO estado. Por padrao toda acao e invalida;
 * cada estado concreto sobrescreve apenas as transicoes que permite.
 */
public interface EstadoPedido {

    String getNome();

    /**
     * Reconstroi o estado a partir do nome salvo (ex.: lido do banco de dados).
     * Mesmo estilo de fabrica estatica usado em RepositoryFactory.selecionarFactory.
     */
    static EstadoPedido deNome(String nome) {
        if (nome == null) {
            throw new IllegalArgumentException("O nome do estado nao pode ser nulo.");
        }
        return switch (nome) {
            case "Aguardando Pagamento" -> new AguardandoPagamento();
            case "Aguardando Envio" -> new AguardandoEnvio();
            case "Enviado" -> new Enviado();
            case "Entregue" -> new Entregue();
            case "Cancelado" -> new Cancelado();
            default -> throw new IllegalArgumentException("Estado de pedido desconhecido: " + nome);
        };
    }

    default EstadoPedido pagar() {
        throw transicaoInvalida("pagar");
    }

    default EstadoPedido enviar() {
        throw transicaoInvalida("enviar");
    }

    default EstadoPedido entregar() {
        throw transicaoInvalida("entregar");
    }

    default EstadoPedido cancelar() {
        throw transicaoInvalida("cancelar");
    }

    private TransicaoInvalidaException transicaoInvalida(String acao) {
        return new TransicaoInvalidaException(
                "Nao e possivel " + acao + " um pedido no estado '" + getNome() + "'.");
    }
}
