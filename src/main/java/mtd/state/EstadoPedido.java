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
