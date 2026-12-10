package mtd.validator;

import mtd.exception.ValidationException;
import mtd.model.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PedidoValidator")
class PedidoValidatorTest {

    private final PedidoValidator validator = new PedidoValidator();

    @Test
    @DisplayName("deveAceitarPedidoValido")
    void deveAceitarPedidoValido() {
        assertDoesNotThrow(() -> validator.validar(new Pedido(null, 1L, new BigDecimal("10.00"))));
    }

    @Test
    @DisplayName("deveRejeitarPedidoNulo")
    void deveRejeitarPedidoNulo() {
        assertThrows(ValidationException.class, () -> validator.validar(null));
    }

    @Test
    @DisplayName("deveRejeitarPedidoSemComprador")
    void deveRejeitarPedidoSemComprador() {
        assertThrows(ValidationException.class,
                () -> validator.validar(new Pedido(null, null, new BigDecimal("10.00"))));
    }

    @Test
    @DisplayName("deveRejeitarValorZeroOuNegativo")
    void deveRejeitarValorZeroOuNegativo() {
        assertThrows(ValidationException.class,
                () -> validator.validar(new Pedido(null, 1L, BigDecimal.ZERO)));
        assertThrows(ValidationException.class,
                () -> validator.validar(new Pedido(null, 1L, new BigDecimal("-5.00"))));
    }

    @Test
    @DisplayName("deveRejeitarValorNulo")
    void deveRejeitarValorNulo() {
        assertThrows(ValidationException.class,
                () -> validator.validar(new Pedido(null, 1L, null)));
    }
}
