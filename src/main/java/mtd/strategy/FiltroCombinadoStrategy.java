package mtd.strategy;

import mtd.model.Produto;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * <<Controle / Strategy Concreto>> Combina múltiplas estratégias de filtro (RF10).
 *
 * Aplica sequencialmente todas as estratégias informadas, retornando apenas os
 * produtos que atendem simultaneamente a todos os critérios.
 */
public class FiltroCombinadoStrategy implements FiltroProdutoStrategy {

    private final List<FiltroProdutoStrategy> estrategias;

    public FiltroCombinadoStrategy(FiltroProdutoStrategy... estrategias) {
        this(estrategias == null ? Collections.emptyList() : Arrays.asList(estrategias));
    }

    public FiltroCombinadoStrategy(List<FiltroProdutoStrategy> estrategias) {
        this.estrategias = estrategias == null
                ? Collections.emptyList()
                : estrategias.stream().filter(Objects::nonNull).toList();
    }

    @Override
    public List<Produto> filtrar(List<Produto> produtos) {
        if (produtos == null || produtos.isEmpty()) {
            return Collections.emptyList();
        }

        List<Produto> resultado = List.copyOf(produtos);
        for (FiltroProdutoStrategy estrategia : estrategias) {
            resultado = estrategia.filtrar(resultado);
        }
        return resultado;
    }
}
