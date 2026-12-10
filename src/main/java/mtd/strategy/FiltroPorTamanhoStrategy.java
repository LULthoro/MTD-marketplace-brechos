package mtd.strategy;

import mtd.model.Produto;

import java.util.Collections;
import java.util.List;

/**
 * <<Controle / Strategy Concreto>> Filtra produtos por tamanho (RF10).
 *
 * Compara o tamanho do produto ignorando maiúsculas/minúsculas e espaços extras.
 */
public class FiltroPorTamanhoStrategy implements FiltroProdutoStrategy {

    private final String tamanho;

    public FiltroPorTamanhoStrategy(String tamanho) {
        this.tamanho = tamanho;
    }

    @Override
    public List<Produto> filtrar(List<Produto> produtos) {
        if (produtos == null || produtos.isEmpty()) {
            return Collections.emptyList();
        }
        if (tamanho == null || tamanho.isBlank()) {
            return List.copyOf(produtos);
        }

        String tamanhoNormalizado = tamanho.trim();
        return produtos.stream()
                .filter(p -> p.getTamanho() != null
                        && p.getTamanho().trim().equalsIgnoreCase(tamanhoNormalizado))
                .toList();
    }
}
