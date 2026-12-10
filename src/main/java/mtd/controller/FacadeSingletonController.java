package mtd.controller;

import mtd.command.CommandInvoker;
import mtd.command.produto.AtualizarProdutoCommand;
import mtd.command.produto.CadastrarProdutoCommand;
import mtd.command.produto.DeletarProdutoCommand;
import mtd.command.usuario.AdicionarUsuarioCommand;
import mtd.command.usuario.AtualizarUsuarioCommand;
import mtd.command.usuario.DeletarUsuarioCommand;
import mtd.memento.ProdutoCaretaker;
import mtd.memento.ProdutoMemento;
import mtd.factory.RepositoryFactory;
import mtd.model.Pedido;
import mtd.model.Produto;
import mtd.model.Usuario;
import mtd.repository.PedidoRepository;
import mtd.repository.ProdutoRepository;
import mtd.repository.UsuarioRepository;
import mtd.service.PedidoService;
import mtd.service.ProdutoService;
import mtd.service.UsuarioService;
import mtd.service.relatorio.RelatorioAcessoHTML;
import mtd.service.relatorio.RelatorioAcessoPDF;
import mtd.service.relatorio.RelatorioEstatisticaAcessoTemplate;
import mtd.strategy.FiltroProdutoStrategy;
import mtd.validator.PedidoValidator;
import mtd.validator.ProdutoValidator;
import mtd.validator.UsuarioValidator;

import java.util.List;
import java.util.Optional;

/**
 * <<Controle / Facade + Singleton + Invoker>>
 *
 * Ponto único de acesso à camada de negócio. Integra três padrões:
 *
 * <ul>
 *   <li><b>Singleton</b> (double-checked locking): garante instância única.</li>
 *   <li><b>Facade</b>: simplifica o acesso aos serviços e repositórios.</li>
 *   <li><b>Command</b>: todas as operações de mutação são encapsuladas em
 *       objetos Command e despachadas pelo {@link CommandInvoker}, desacoplando
 *       o chamador da lógica concreta de cada operação.</li>
 * </ul>
 *
 * O padrão <b>Memento</b> está integrado à operação {@link #atualizarProduto(Produto)}:
 * o estado anterior é salvo pelo {@link ProdutoCaretaker} antes da execução do
 * Command, permitindo desfazê-lo via {@link #desfazerUltimaAtualizacaoProduto()}.
 */
public class FacadeSingletonController {

    private static volatile FacadeSingletonController instance;

    private final UsuarioService usuarioService;
    private final ProdutoService produtoService;
    private final PedidoService pedidoService;

    /** Invoker do padrão Command — executa e registra cada operação. */
    private final CommandInvoker invoker = new CommandInvoker();

    /** Caretaker do padrão Memento — custodia o último estado de Produto. */
    private final ProdutoCaretaker produtoCaretaker = new ProdutoCaretaker();

    private FacadeSingletonController(UsuarioService usuarioService, ProdutoService produtoService,
                                      PedidoService pedidoService) {
        this.usuarioService = usuarioService;
        this.produtoService = produtoService;
        this.pedidoService = pedidoService;
    }

    public static FacadeSingletonController getInstance(UsuarioService usuarioService, ProdutoService produtoService,
                                                        PedidoService pedidoService) {
        if (instance == null) {
            synchronized (FacadeSingletonController.class) {
                if (instance == null) {
                    instance = new FacadeSingletonController(usuarioService, produtoService, pedidoService);
                }
            }
        }
        return instance;
    }

    public static FacadeSingletonController getInstance(RepositoryFactory repositoryFactory) {
        if (instance == null) {
            synchronized (FacadeSingletonController.class) {
                if (instance == null) {
                    UsuarioRepository usuarioRepo = repositoryFactory.criarUsuarioRepository();
                    ProdutoRepository produtoRepo = repositoryFactory.criarProdutoRepository();
                    PedidoRepository pedidoRepo = repositoryFactory.criarPedidoRepository();

                    UsuarioService uService = new UsuarioService(usuarioRepo, new UsuarioValidator());
                    ProdutoService pService = new ProdutoService(produtoRepo, new ProdutoValidator());

                    PedidoService pedService = new PedidoService(pedidoRepo, new PedidoValidator());

                    instance = new FacadeSingletonController(uService, pService, pedService);
                }
            }
        }
        return instance;
    }

    public static FacadeSingletonController getInstance(String modo) {
        return getInstance(RepositoryFactory.selecionarFactory(modo));
    }

    public static FacadeSingletonController getInstance() {
        return getInstance("ram");
    }

    // -------------------------------------------------------------------------
    // Operacoes CRUD de Usuario — via Command
    // -------------------------------------------------------------------------

    /** Encapsula a adição em {@link AdicionarUsuarioCommand} e despacha ao Invoker. */
    public void adicionarUsuario(Usuario usuario) {
        invoker.executar(new AdicionarUsuarioCommand(usuarioService, usuario));
    }

    public Optional<Usuario> buscarUsuarioPorId(int id) {
        return usuarioService.buscarPorId(id);
    }

    public List<Usuario> listarTodosUsuarios() {
        return usuarioService.listarTodosUsuarios();
    }

    /** Encapsula a atualização em {@link AtualizarUsuarioCommand} e despacha ao Invoker. */
    public void atualizarUsuario(Usuario usuario) {
        invoker.executar(new AtualizarUsuarioCommand(usuarioService, usuario));
    }

    /** Encapsula a remoção em {@link DeletarUsuarioCommand} e despacha ao Invoker. */
    public void deletarUsuario(int id) {
        invoker.executar(new DeletarUsuarioCommand(usuarioService, id));
    }

    public void registrarAcessoUsuario(int id) {
        usuarioService.registrarAcesso(id);
    }

    // -------------------------------------------------------------------------
    // Operacoes CRUD de Produto — via Command + Memento na atualização
    // -------------------------------------------------------------------------

    /**
     * Encapsula o cadastro em {@link CadastrarProdutoCommand}, executa via
     * Invoker e retorna o Produto com id preenchido.
     */
    public Produto cadastrarProduto(Produto produto) {
        CadastrarProdutoCommand cmd = new CadastrarProdutoCommand(produtoService, produto);
        invoker.executar(cmd);
        return cmd.getProdutoSalvo();
    }

    public Optional<Produto> buscarProdutoPorId(Long id) {
        return produtoService.buscarPorId(id);
    }

    public List<Produto> listarTodosProdutos() {
        return produtoService.listarTodosProdutos();
    }

    /**
     * Padrão <b>Strategy</b>: filtra os produtos do catálogo usando a
     * estratégia de busca ou filtragem informada (RF09 e RF10).
     */
    public List<Produto> filtrarProdutos(FiltroProdutoStrategy strategy) {
        return produtoService.filtrarProdutos(strategy);
    }

    /**
     * Padrão <b>Memento</b>: salva o estado atual do Produto no Caretaker
     * <em>antes</em> de executar o Command de atualização, viabilizando
     * o desfazer via {@link #desfazerUltimaAtualizacaoProduto()}.
     */
    public void atualizarProduto(Produto produto) {
        // Memento — captura estado anterior antes de alterar
        produtoService.buscarPorId(produto.getId())
                .ifPresent(atual -> produtoCaretaker.salvarMemento(atual.criarMemento()));

        invoker.executar(new AtualizarProdutoCommand(produtoService, produto));
    }

    /**
     * Padrão <b>Memento — Restaurar</b>: reconstrói o Produto a partir do último
     * Memento salvo pelo Caretaker e persiste o estado anterior no repositório.
     *
     * @throws IllegalStateException se não houver memento disponível para restauração.
     */
    public void desfazerUltimaAtualizacaoProduto() {
        if (!produtoCaretaker.temMemento()) {
            throw new IllegalStateException(
                    "Nao ha atualizacao de produto para desfazer.");
        }
        ProdutoMemento memento = produtoCaretaker.getUltimoMemento();
        Produto restaurado = Produto.fromMemento(memento);
        // Persiste diretamente via service para não sobrescrever o memento salvo
        produtoService.atualizarProduto(restaurado);
    }

    /** Encapsula a remoção em {@link DeletarProdutoCommand} e despacha ao Invoker. */
    public void deletarProduto(Long id) {
        invoker.executar(new DeletarProdutoCommand(produtoService, id));
    }

    // -------------------------------------------------------------------------
    // Pedidos — ciclo de vida controlado pelo padrao State (dentro de Pedido)
    // -------------------------------------------------------------------------

    public Pedido criarPedido(Pedido pedido) {
        return pedidoService.criarPedido(pedido);
    }

    public Optional<Pedido> buscarPedidoPorId(Long id) {
        return pedidoService.buscarPorId(id);
    }

    public List<Pedido> listarTodosPedidos() {
        return pedidoService.listarTodosPedidos();
    }

    public void pagarPedido(Long id) {
        pedidoService.pagarPedido(id);
    }

    public void enviarPedido(Long id) {
        pedidoService.enviarPedido(id);
    }

    public void entregarPedido(Long id) {
        pedidoService.entregarPedido(id);
    }

    public void cancelarPedido(Long id) {
        pedidoService.cancelarPedido(id);
    }

    // -------------------------------------------------------------------------
    // Metricas consolidadas e Relatorios (Template Method via Facade)
    // -------------------------------------------------------------------------

    public int getQuantidadeTotalEntidadesCadastradas() {
        return usuarioService.contarUsuarios() + produtoService.contarProdutos();
    }

    // -------------------------------------------------------------------------
    // Acesso ao Invoker (para testes e auditoria)
    // -------------------------------------------------------------------------

    /** Retorna o Invoker para inspeção do histórico de Commands em testes. */
    public CommandInvoker getInvoker() {
        return invoker;
    }
    public String gerarRelatorioEstatisticaAcesso(RelatorioEstatisticaAcessoTemplate template) {
        return template.gerarRelatorio(usuarioService.listarTodosUsuarios(), produtoService.contarProdutos());
    }

    public String gerarRelatorioAcessoHTML() {
        return gerarRelatorioEstatisticaAcesso(new RelatorioAcessoHTML());
    }

    public String gerarRelatorioAcessoPDF() {
        return gerarRelatorioEstatisticaAcesso(new RelatorioAcessoPDF());
    }
}
