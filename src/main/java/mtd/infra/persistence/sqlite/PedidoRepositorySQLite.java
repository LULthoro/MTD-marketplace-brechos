package mtd.infra.persistence.sqlite;

import mtd.exception.DatabaseOperationException;
import mtd.model.Pedido;
import mtd.repository.PedidoRepository;
import mtd.state.EstadoPedido;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Persistencia de Pedido em SQLite. O estado e salvo como texto (nome do estado)
 * e reconstruido com {@link EstadoPedido#deNome(String)}. O historico e salvo
 * como texto, uma linha por evento.
 */
public class PedidoRepositorySQLite implements PedidoRepository {

    private static final String URL = "jdbc:sqlite:marketplace.db";
    private static final String SEPARADOR_HISTORICO = "\n";

    public PedidoRepositorySQLite() {
        String sql = "CREATE TABLE IF NOT EXISTS pedidos (" +
                " id INTEGER PRIMARY KEY AUTOINCREMENT," +
                " comprador_id INTEGER NOT NULL," +
                " valor_total NUMERIC NOT NULL," +
                " status TEXT NOT NULL," +
                " historico TEXT" +
                ");";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new DatabaseOperationException("Falha ao inicializar a tabela de pedidos no SQLite.", e);
        }
    }

    @Override
    public Pedido salvar(Pedido pedido) {
        boolean possuiId = pedido.getId() != null;
        String sql = possuiId
                ? "INSERT OR REPLACE INTO pedidos (id, comprador_id, valor_total, status, historico) VALUES (?, ?, ?, ?, ?)"
                : "INSERT INTO pedidos (comprador_id, valor_total, status, historico) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            int idx = 1;
            if (possuiId) {
                pstmt.setLong(idx++, pedido.getId());
            }
            pstmt.setLong(idx++, pedido.getCompradorId());
            pstmt.setBigDecimal(idx++, pedido.getValorTotal());
            pstmt.setString(idx++, pedido.getStatus());
            pstmt.setString(idx, String.join(SEPARADOR_HISTORICO, pedido.getHistorico()));

            pstmt.executeUpdate();

            if (!possuiId) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        pedido.setId(keys.getLong(1));
                    }
                }
            }
            return pedido;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Erro ao salvar o pedido no banco de dados.", e);
        }
    }

    @Override
    public Optional<Pedido> buscarPorId(Long id) {
        String sql = "SELECT id, comprador_id, valor_total, status, historico FROM pedidos WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearPedido(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Erro ao buscar pedido por ID no banco de dados.", e);
        }
    }

    @Override
    public List<Pedido> listarTodos() {
        String sql = "SELECT id, comprador_id, valor_total, status, historico FROM pedidos";
        List<Pedido> pedidos = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                pedidos.add(mapearPedido(rs));
            }
            return pedidos;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Erro ao listar todos os pedidos do banco de dados.", e);
        }
    }

    @Override
    public void atualizar(Pedido pedido) {
        String sql = "UPDATE pedidos SET comprador_id = ?, valor_total = ?, status = ?, historico = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, pedido.getCompradorId());
            pstmt.setBigDecimal(2, pedido.getValorTotal());
            pstmt.setString(3, pedido.getStatus());
            pstmt.setString(4, String.join(SEPARADOR_HISTORICO, pedido.getHistorico()));
            pstmt.setLong(5, pedido.getId());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Erro ao atualizar o pedido no banco de dados.", e);
        }
    }

    @Override
    public int contar() {
        String sql = "SELECT COUNT(*) FROM pedidos";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Erro ao contar os pedidos no banco de dados.", e);
        }
    }

    private Pedido mapearPedido(ResultSet rs) throws SQLException {
        String textoHistorico = rs.getString("historico");
        List<String> historico = (textoHistorico == null || textoHistorico.isEmpty())
                ? List.of()
                : List.of(textoHistorico.split(SEPARADOR_HISTORICO));

        return new Pedido(
                rs.getLong("id"),
                rs.getLong("comprador_id"),
                rs.getBigDecimal("valor_total"),
                EstadoPedido.deNome(rs.getString("status")),
                historico
        );
    }
}
