package mtd.strategy;

import mtd.model.Produto;

import java.util.List;

/**
 * <<Controle / Strategy>> Interface do padrão Strategy para filtragem de produtos.
 *
 * Define o contrato para algoritmos intercambiáveis de busca e filtragem
 * do catálogo (RF09 e RF10), permitindo adicionar novos critérios sem
 * alterar {@code ProdutoService} ou {@code FacadeSingletonController}.
 */
public interface FiltroProdutoStrategy {

    /**
     * Filtra a lista de produtos de acordo com o critério da estratégia.
     *
     * @param produtos Lista de produtos disponíveis no catálogo.
     * @return Nova lista contendo apenas os produtos que atendem ao critério.
     */
    List<Produto> filtrar(List<Produto> produtos);
}
