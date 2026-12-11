package mtd.strategy;

import mtd.model.Produto;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * <<Controle / Strategy Concreto>> Filtra produtos por palavra-chave (RF09).
 *
 * Verifica se o termo informado está presente no título ou na descrição
 * do produto, ignorando diferenças entre maiúsculas e minúsculas.
 */
public class FiltroPorPalavraChaveStrategy implements FiltroProdutoStrategy {

    private final String termo;

    public FiltroPorPalavraChaveStrategy(String termo) {
        this.termo = termo;
    }

    @Override
    public List<Produto> filtrar(List<Produto> produtos) {
        if (produtos == null || produtos.isEmpty()) {
            return Collections.emptyList();
        }
        if (termo == null || termo.isBlank()) {
            return List.copyOf(produtos);
        }

        String termoNormalizado = termo.trim().toLowerCase(Locale.ROOT);
        return produtos.stream()
                .filter(p -> contemTermo(p.getTitulo(), termoNormalizado)
                        || contemTermo(p.getDescricao(), termoNormalizado))
                .toList();
    }

    private boolean contemTermo(String texto, String termoNormalizado) {
        return texto != null && texto.toLowerCase(Locale.ROOT).contains(termoNormalizado);
    }
}
