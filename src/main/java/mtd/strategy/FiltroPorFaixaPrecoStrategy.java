package mtd.strategy;

import mtd.exception.ValidationException;
import mtd.model.Produto;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * <<Controle / Strategy Concreto>> Filtra produtos por faixa de preço (RF10).
 *
 * Permite informar limite mínimo, limite máximo ou ambos (intervalo inclusivo).
 * Valores {@code null} indicam ausência daquele limite.
 */
public class FiltroPorFaixaPrecoStrategy implements FiltroProdutoStrategy {

    private final BigDecimal precoMinimo;
    private final BigDecimal precoMaximo;

    public FiltroPorFaixaPrecoStrategy(BigDecimal precoMinimo, BigDecimal precoMaximo) {
        if (precoMinimo != null && precoMaximo != null && precoMinimo.compareTo(precoMaximo) > 0) {
            throw new ValidationException("O preco minimo nao pode ser maior que o preco maximo.");
        }
        this.precoMinimo = precoMinimo;
        this.precoMaximo = precoMaximo;
    }

    @Override
    public List<Produto> filtrar(List<Produto> produtos) {
        if (produtos == null || produtos.isEmpty()) {
            return Collections.emptyList();
        }

        return produtos.stream()
                .filter(this::dentroDaFaixa)
                .toList();
    }

    private boolean dentroDaFaixa(Produto produto) {
        BigDecimal preco = produto.getPreco();
        if (preco == null) {
            return false;
        }
        boolean acimaMinimo = precoMinimo == null || preco.compareTo(precoMinimo) >= 0;
        boolean abaixoMaximo = precoMaximo == null || preco.compareTo(precoMaximo) <= 0;
        return acimaMinimo && abaixoMaximo;
    }
}
