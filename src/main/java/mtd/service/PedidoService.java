package mtd.service;

import mtd.exception.TransicaoInvalidaException;
import mtd.exception.ValidationException;
import mtd.infra.log.JavaUtilLoggerAdapter;
import mtd.model.Pedido;
import mtd.repository.PedidoRepository;
import mtd.service.log.AppLogger;
import mtd.validator.PedidoValidator;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PedidoValidator pedidoValidator;
    private final AppLogger logger;

    public PedidoService(PedidoRepository pedidoRepository, PedidoValidator pedidoValidator, AppLogger logger) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoValidator = pedidoValidator;
        this.logger = logger;
    }

    public PedidoService(PedidoRepository pedidoRepository, PedidoValidator pedidoValidator) {
        this(pedidoRepository, pedidoValidator, new JavaUtilLoggerAdapter("PedidoService"));
    }

    public Pedido criarPedido(Pedido pedido) {
        try {
            pedidoValidator.validar(pedido);
            Pedido salvo = pedidoRepository.salvar(pedido);
            logger.info("CRIAR_PEDIDO", "Pedido criado (ID=" + salvo.getId() + ", status='" + salvo.getStatus() + "')");
            return salvo;
        } catch (RuntimeException e) {
            logger.aviso("VALIDACAO_PEDIDO", "Falha ao criar pedido: " + e.getMessage());
            throw e;
        }
    }

    public Optional<Pedido> buscarPorId(Long id) {
        return pedidoRepository.buscarPorId(id);
    }

    public List<Pedido> listarTodosPedidos() {
        return pedidoRepository.listarTodos();
    }

    public int contarPedidos() {
        return pedidoRepository.contar();
    }

    public void pagarPedido(Long id) {
        transitar(id, "PAGAR_PEDIDO", Pedido::pagar);
    }

    public void enviarPedido(Long id) {
        transitar(id, "ENVIAR_PEDIDO", Pedido::enviar);
    }

    public void entregarPedido(Long id) {
        transitar(id, "ENTREGAR_PEDIDO", Pedido::entregar);
    }

    public void cancelarPedido(Long id) {
        transitar(id, "CANCELAR_PEDIDO", Pedido::cancelar);
    }

    /**
     * Passo comum das quatro transicoes: busca o pedido, aplica a acao (que o
     * State pode recusar), persiste e registra em log.
     */
    private void transitar(Long id, String operacao, Consumer<Pedido> acao) {
        Pedido pedido = pedidoRepository.buscarPorId(id)
                .orElseThrow(() -> new ValidationException("Pedido nao encontrado: " + id));
        try {
            acao.accept(pedido);
        } catch (TransicaoInvalidaException e) {
            logger.aviso(operacao, e.getMessage());
            throw e;
        }
        pedidoRepository.atualizar(pedido);
        logger.info(operacao, "Pedido ID " + id + " agora esta '" + pedido.getStatus() + "'.");
    }
}
