package mtd.exception;

/**
 * Lancada quando se tenta uma transicao de estado que o estado atual
 * do pedido nao permite (ex.: enviar um pedido ainda nao pago).
 */
public class TransicaoInvalidaException extends RuntimeException {

    public TransicaoInvalidaException(String message) {
        super(message);
    }
    /* O problema provavelmente não vai ta nunca aqui, é integração */
}
