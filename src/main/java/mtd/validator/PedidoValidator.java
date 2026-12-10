package mtd.validator;

import mtd.exception.ValidationException;
import mtd.model.Pedido;

import java.math.BigDecimal;

public class PedidoValidator {

    public void validar(Pedido pedido) {
        if (pedido == null) {
            throw new ValidationException("O pedido nao pode ser nulo.");
        }
        validarComprador(pedido.getCompradorId());
        validarValorTotal(pedido.getValorTotal());
    }

    public void validarComprador(Long compradorId) {
        if (compradorId == null) {
            throw new ValidationException("O pedido deve ter um comprador.");
        }
    }

    public void validarValorTotal(BigDecimal valorTotal) {
        if (valorTotal == null || valorTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("O valor total do pedido deve ser maior que zero.");
        }
    }
}
