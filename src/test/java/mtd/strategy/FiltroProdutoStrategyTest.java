package mtd.strategy;

import mtd.exception.ValidationException;
import mtd.factory.RepositoryFactory;
import mtd.model.Produto;
import mtd.service.ProdutoService;
import mtd.validator.ProdutoValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Strategy de Filtragem de Produtos (RF09 e RF10)")
class FiltroProdutoStrategyTest {

    private List<Produto> catalogo;
    private ProdutoService produtoService;

    @BeforeEach
    void setUp() {
        Produto p1 = new Produto(1L, "Jaqueta Jeans Vintage", "Jaqueta anos 90 conservada",
                new BigDecimal("120.00"), "M", 1L);
        Produto p2 = new Produto(2L, "Camisa Flanelada Xadrez", "100% algodao seminova",
                new BigDecimal("65.50"), "G", 1L);
        Produto p3 = new Produto(3L, "Vestido Floral Retro", "Estampa exclusiva vintage",
                new BigDecimal("89.90"), "P", 2L);
        Produto p4 = new Produto(4L, "Calca Jeans Reta", "Cintura alta tamanho M",
                new BigDecimal("75.00"), "M", 2L);

        catalogo = List.of(p1, p2, p3, p4);

        produtoService = new ProdutoService(
                RepositoryFactory.selecionarFactory("ram").criarProdutoRepository(),
                new ProdutoValidator());
        catalogo.forEach(produtoService::cadastrarProduto);
    }

    // =========================================================================
    // FiltroPorPalavraChaveStrategy (RF09)
    // =========================================================================

    @Nested
    @DisplayName("FiltroPorPalavraChaveStrategy")
    class PalavraChaveTest {

        @Test
        @DisplayName("deveBuscarPorTermoNoTituloIgnorandoMaiusculas")
        void deveBuscarPorTermoNoTitulo() {
            FiltroProdutoStrategy strategy = new FiltroPorPalavraChaveStrategy("jeans");
            List<Produto> resultado = strategy.filtrar(catalogo);

            assertEquals(2, resultado.size());
            assertTrue(resultado.stream().allMatch(p -> p.getTitulo().contains("Jeans")));
        }

        @Test
        @DisplayName("deveBuscarPorTermoNaDescricao")
        void deveBuscarPorTermoNaDescricao() {
            FiltroProdutoStrategy strategy = new FiltroPorPalavraChaveStrategy("vintage");
            List<Produto> resultado = strategy.filtrar(catalogo);

            assertEquals(2, resultado.size());
        }

        @Test
        @DisplayName("deveRetornarTodosQuandoTermoVazioOuNulo")
        void deveRetornarTodosQuandoTermoVazio() {
            assertEquals(4, new FiltroPorPalavraChaveStrategy("   ").filtrar(catalogo).size());
            assertEquals(4, new FiltroPorPalavraChaveStrategy(null).filtrar(catalogo).size());
        }

        @Test
        @DisplayName("deveRetornarListaVaziaQuandoNenhumProdutoCorresponder")
        void deveRetornarVazioQuandoSemCorrespondencia() {
            List<Produto> resultado = new FiltroPorPalavraChaveStrategy("Sapato").filtrar(catalogo);
            assertTrue(resultado.isEmpty());
        }
    }

    // =========================================================================
    // FiltroPorTamanhoStrategy (RF10)
    // =========================================================================

    @Nested
    @DisplayName("FiltroPorTamanhoStrategy")
    class TamanhoTest {

        @Test
        @DisplayName("deveFiltrarPorTamanhoIgnorandoCaseEEspacos")
        void deveFiltrarPorTamanho() {
            FiltroProdutoStrategy strategy = new FiltroPorTamanhoStrategy(" m ");
            List<Produto> resultado = strategy.filtrar(catalogo);

            assertEquals(2, resultado.size());
            assertTrue(resultado.stream().allMatch(p -> "M".equals(p.getTamanho())));
        }

        @Test
        @DisplayName("deveRetornarTodosQuandoTamanhoNuloOuVazio")
        void deveRetornarTodosQuandoTamanhoNulo() {
            assertEquals(4, new FiltroPorTamanhoStrategy(null).filtrar(catalogo).size());
            assertEquals(4, new FiltroPorTamanhoStrategy("").filtrar(catalogo).size());
        }
    }

    // =========================================================================
    // FiltroPorFaixaPrecoStrategy (RF10)
    // =========================================================================

    @Nested
    @DisplayName("FiltroPorFaixaPrecoStrategy")
    class FaixaPrecoTest {

        @Test
        @DisplayName("deveFiltrarPorFaixaCompletaInclusiva")
        void deveFiltrarPorFaixaCompleta() {
            FiltroProdutoStrategy strategy = new FiltroPorFaixaPrecoStrategy(
                    new BigDecimal("65.50"), new BigDecimal("89.90"));
            List<Produto> resultado = strategy.filtrar(catalogo);

            assertEquals(3, resultado.size());
        }

        @Test
        @DisplayName("deveFiltrarApenasComLimiteMaximo")
        void deveFiltrarApenasComLimiteMaximo() {
            FiltroProdutoStrategy strategy = new FiltroPorFaixaPrecoStrategy(
                    null, new BigDecimal("80.00"));
            List<Produto> resultado = strategy.filtrar(catalogo);

            assertEquals(2, resultado.size());
        }

        @Test
        @DisplayName("deveFiltrarApenasComLimiteMinimo")
        void deveFiltrarApenasComLimiteMinimo() {
            FiltroProdutoStrategy strategy = new FiltroPorFaixaPrecoStrategy(
                    new BigDecimal("100.00"), null);
            List<Produto> resultado = strategy.filtrar(catalogo);

            assertEquals(1, resultado.size());
            assertEquals("Jaqueta Jeans Vintage", resultado.get(0).getTitulo());
        }

        @Test
        @DisplayName("deveLancarValidationExceptionQuandoMinimoMaiorQueMaximo")
        void deveRejeitarIntervaloInvalido() {
            assertThrows(ValidationException.class, () ->
                    new FiltroPorFaixaPrecoStrategy(
                            new BigDecimal("100.00"), new BigDecimal("50.00")));
        }
    }

    // =========================================================================
    // FiltroCombinadoStrategy (RF10)
    // =========================================================================

    @Nested
    @DisplayName("FiltroCombinadoStrategy")
    class CombinadoTest {

        @Test
        @DisplayName("deveAplicarMultiplosCriteriosSimultaneamente")
        void deveAplicarMultiplosCriterios() {
            FiltroProdutoStrategy strategy = new FiltroCombinadoStrategy(
                    new FiltroPorTamanhoStrategy("M"),
                    new FiltroPorFaixaPrecoStrategy(null, new BigDecimal("80.00")),
                    new FiltroPorPalavraChaveStrategy("Jeans")
            );
            List<Produto> resultado = strategy.filtrar(catalogo);

            assertEquals(1, resultado.size());
            assertEquals("Calca Jeans Reta", resultado.get(0).getTitulo());
        }

        @Test
        @DisplayName("deveLidarComListaVaziaOuNulaSemErro")
        void deveLidarComListaVaziaOuNula() {
            FiltroProdutoStrategy strategy = new FiltroCombinadoStrategy(new FiltroPorTamanhoStrategy("M"));
            assertTrue(strategy.filtrar(null).isEmpty());
            assertTrue(strategy.filtrar(List.of()).isEmpty());
        }
    }

    // =========================================================================
    // Integração com ProdutoService
    // =========================================================================

    @Nested
    @DisplayName("ProdutoService.filtrarProdutos")
    class ServiceIntegrationTest {

        @Test
        @DisplayName("deveFiltrarProdutosPeloService")
        void deveFiltrarPeloService() {
            List<Produto> resultado = produtoService.filtrarProdutos(new FiltroPorTamanhoStrategy("G"));
            assertEquals(1, resultado.size());
            assertEquals("Camisa Flanelada Xadrez", resultado.get(0).getTitulo());
        }

        @Test
        @DisplayName("deveRejeitarEstrategiaNula")
        void deveRejeitarEstrategiaNula() {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> produtoService.filtrarProdutos(null));
            assertTrue(ex.getMessage().contains("nula"));
        }
    }
}
