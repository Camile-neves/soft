package model;

import bean.PedidoBean;
import utils.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class PedidoModel {

    public boolean inserir(PedidoBean pedido) {

        if (pedido == null || pedido.getDataPedido() == null) {

            System.out.println("Data do pedido é obrigatória.");
            return false;
        }

        if (possuiComanda(pedido.getIdCliente())) {

            System.out.println("Este cliente já possui uma comanda aberta!");
            return false;
        }

        String sql =
            "INSERT INTO pedido(data_pedido, valor_total, id_cliente) VALUES (?,?,?)";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setDate(1, pedido.getDataPedido());
            stmt.setDouble(2, pedido.getValorTotal());
            stmt.setInt(3, pedido.getIdCliente());

            stmt.executeUpdate();

            return true;

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public ArrayList<PedidoBean> listar() {

        ArrayList<PedidoBean> lista = new ArrayList<>();

        String sql = "SELECT * FROM pedido";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                PedidoBean pedido = new PedidoBean();

                pedido.setIdPedido(rs.getInt("id_pedido"));
                pedido.setDataPedido(rs.getDate("data_pedido"));
                pedido.setValorTotal(rs.getDouble("valor_total"));
                pedido.setIdCliente(rs.getInt("id_cliente"));

                lista.add(pedido);
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        return lista;
    }

    public boolean remover(int id) {

        // Os itens referenciam o pedido (fk_item_pedido, sem ON DELETE CASCADE):
        // antes, remover uma comanda com itens falhava com erro de FK.
        // Agora itens e pedido são removidos na mesma transação.
        String sqlItens = "DELETE FROM item_pedido WHERE id_pedido = ?";
        String sqlPedido = "DELETE FROM pedido WHERE id_pedido = ?";

        try (Connection con = Conexao.conectar()) {

            con.setAutoCommit(false);

            try {

                try (PreparedStatement stmt = con.prepareStatement(sqlItens)) {

                    stmt.setInt(1, id);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = con.prepareStatement(sqlPedido)) {

                    stmt.setInt(1, id);

                    if (stmt.executeUpdate() == 0) {

                        con.rollback();
                        System.out.println("Comanda não encontrada.");
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (Exception e) {

                con.rollback();
                throw e;
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean possuiComanda(int idCliente) {

        String sql = "SELECT 1 FROM pedido WHERE id_cliente = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public void listarPedidosComProdutos() {

        String sql =
            "SELECT c.nome AS cliente, " +
            "p.id_pedido, " +
            "pr.nome AS produto, " +
            "ip.quantidade, " +
            "ip.subtotal " +
            "FROM cliente c " +
            "JOIN pedido p ON c.id_cliente = p.id_cliente " +
            "JOIN item_pedido ip ON p.id_pedido = ip.id_pedido " +
            "JOIN produto pr ON ip.id_produto = pr.id_produto";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                System.out.printf(
                    "%-20s %-10d %-20s %-12d R$ %-12.2f\n",
                    rs.getString("cliente"),
                    rs.getInt("id_pedido"),
                    rs.getString("produto"),
                    rs.getInt("quantidade"),
                    rs.getDouble("subtotal")
                );
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public void clientesAcimaDaMedia() {

        // Lista os clientes cujo total gasto em pedidos é maior que a média do valor dos pedidos.
        String sql =
            "SELECT c.nome, " +
            "SUM(p.valor_total) AS total_gasto " +
            "FROM cliente c " +
            "JOIN pedido p " +
            "ON c.id_cliente = p.id_cliente " +
            "GROUP BY c.id_cliente, c.nome " +
            "HAVING SUM(p.valor_total) > " +
            "(SELECT AVG(valor_total) FROM pedido)";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                System.out.println(
                    rs.getString("nome")
                    + " gastou R$ "
                    + rs.getDouble("total_gasto"));
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public void listarComandasComCliente() {

        String sql =
            "SELECT p.id_pedido, c.nome " +
            "FROM pedido p " +
            "JOIN cliente c " +
            "ON p.id_cliente = c.id_cliente";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n========================================");
            System.out.println("COMANDAS DISPONÍVEIS");
            System.out.println("========================================");

            while (rs.next()) {

                System.out.println(
                    "Comanda "
                    + rs.getInt("id_pedido")
                    + " - "
                    + rs.getString("nome"));
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public void listarComandasDetalhado() {

        String sql =
            "SELECT p.id_pedido, " +
            "p.data_pedido, " +
            "p.valor_total, " +
            "c.nome AS cliente " +
            "FROM pedido p " +
            "JOIN cliente c " +
            "ON p.id_cliente = c.id_cliente";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n==============================================================");
            System.out.printf("%-5s %-15s %-15s %-20s%n",
                    "ID",
                    "DATA",
                    "VALOR TOTAL",
                    "CLIENTE");
            System.out.println("==============================================================");

            while (rs.next()) {

                System.out.printf(
                    "%-5d %-15s R$ %-12.2f %-20s%n",
                    rs.getInt("id_pedido"),
                    rs.getDate("data_pedido"),
                    rs.getDouble("valor_total"),
                    rs.getString("cliente"));
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public double buscarValorComanda(int idPedido) {

        String sql = "SELECT valor_total FROM pedido WHERE id_pedido = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idPedido);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble("valor_total");
                }
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        return 0;
    }

    public void listarPedidosParaSelecao() {

        String sql =
            "SELECT p.id_pedido, " +
            "c.nome AS cliente, " +
            "p.data_pedido " +
            "FROM pedido p " +
            "JOIN cliente c " +
            "ON p.id_cliente = c.id_cliente";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\nCOMANDAS CADASTRADAS:");
            System.out.println("====================================================");

            while (rs.next()) {

                System.out.printf(
                    "%-5d Cliente: %-20s Data: %s%n",
                    rs.getInt("id_pedido"),
                    rs.getString("cliente"),
                    rs.getDate("data_pedido"));
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }
}
