package model;

import bean.ItemPedidoBean;
import utils.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class ItemPedidoModel {

    public boolean inserir(ItemPedidoBean item) {

        if (item == null || item.getQuantidade() <= 0) {

            System.out.println("A quantidade deve ser maior que zero.");
            return false;
        }

        String sqlInsert =
            "INSERT INTO item_pedido " +
            "(id_pedido,id_produto,quantidade,subtotal) " +
            "VALUES (?,?,?,?)";

        // Atualiza o valor total do pedido, somando o subtotal ao valor já existente.
        // COALESCE evita que um valor_total NULL (permitido pelo schema) anule a soma.
        String sqlAtualiza =
            "UPDATE pedido " +
            "SET valor_total = COALESCE(valor_total, 0) + ? " +
            "WHERE id_pedido = ?";

        // Item e total do pedido são gravados na mesma transação:
        // ou os dois entram, ou nenhum.
        try (Connection con = Conexao.conectar()) {

            con.setAutoCommit(false);

            try (PreparedStatement stmt = con.prepareStatement(sqlInsert);
                 PreparedStatement stmtAtualiza = con.prepareStatement(sqlAtualiza)) {

                stmt.setInt(1, item.getIdPedido());
                stmt.setInt(2, item.getIdProduto());
                stmt.setInt(3, item.getQuantidade());
                stmt.setDouble(4, item.getSubtotal());
                stmt.executeUpdate();

                stmtAtualiza.setDouble(1, item.getSubtotal());
                stmtAtualiza.setInt(2, item.getIdPedido());

                if (stmtAtualiza.executeUpdate() == 0) {

                    con.rollback();
                    System.out.println("Comanda não encontrada.");
                    return false;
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

    public ArrayList<ItemPedidoBean> listar() {

        ArrayList<ItemPedidoBean> lista = new ArrayList<>();

        String sql = "SELECT * FROM item_pedido";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                ItemPedidoBean item = new ItemPedidoBean();

                item.setIdItem(rs.getInt("id_item"));
                item.setIdPedido(rs.getInt("id_pedido"));
                item.setIdProduto(rs.getInt("id_produto"));
                item.setQuantidade(rs.getInt("quantidade"));
                item.setSubtotal(rs.getDouble("subtotal"));

                lista.add(item);
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        return lista;
    }

    public boolean remover(int id) {

        String sqlBusca =
            "SELECT id_pedido, subtotal FROM item_pedido WHERE id_item = ?";

        String sqlDelete = "DELETE FROM item_pedido WHERE id_item = ?";

        // Atualiza o valor total do pedido, subtraindo o subtotal, sem permitir que fique negativo.
        String sqlAtualiza =
            "UPDATE pedido " +
            "SET valor_total = GREATEST(COALESCE(valor_total, 0) - ?, 0) " +
            "WHERE id_pedido = ?";

        try (Connection con = Conexao.conectar()) {

            con.setAutoCommit(false);

            try {

                int idPedido;
                double subtotal;

                try (PreparedStatement stmtBusca = con.prepareStatement(sqlBusca)) {

                    stmtBusca.setInt(1, id);

                    try (ResultSet rs = stmtBusca.executeQuery()) {

                        if (!rs.next()) {

                            con.rollback();
                            System.out.println("Item não encontrado.");
                            return false;
                        }

                        idPedido = rs.getInt("id_pedido");
                        subtotal = rs.getDouble("subtotal");
                    }
                }

                try (PreparedStatement stmtDelete = con.prepareStatement(sqlDelete)) {

                    stmtDelete.setInt(1, id);

                    if (stmtDelete.executeUpdate() == 0) {

                        con.rollback();
                        System.out.println("Item não encontrado.");
                        return false;
                    }
                }

                try (PreparedStatement stmtAtualiza = con.prepareStatement(sqlAtualiza)) {

                    stmtAtualiza.setDouble(1, subtotal);
                    stmtAtualiza.setInt(2, idPedido);
                    stmtAtualiza.executeUpdate();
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

    public void listarDetalhado() {

        String sql =
            "SELECT ip.id_item, " +
            "ip.id_pedido, " +
            "pr.nome AS produto, " +
            "ip.quantidade, " +
            "ip.subtotal " +
            "FROM item_pedido ip " +
            "JOIN produto pr " +
            "ON ip.id_produto = pr.id_produto";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n==========================================================================");
            System.out.printf("%-10s %-10s %-20s %-12s %-10s\n",
                    "ID",
                    "COMANDA",
                    "PRODUTO",
                    "QUANTIDADE",
                    "SUBTOTAL");
            System.out.println("==========================================================================");

            while (rs.next()) {

                System.out.printf(
                    "%-10d %-10d %-20s %-12d R$ %-10.2f\n",
                    rs.getInt("id_item"),
                    rs.getInt("id_pedido"),
                    rs.getString("produto"),
                    rs.getInt("quantidade"),
                    rs.getDouble("subtotal"));
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public void listarParaRemocao() {

        String sql =
            "SELECT ip.id_item, " +
            "ip.id_pedido, " +
            "p.nome AS produto " +
            "FROM item_pedido ip " +
            "JOIN produto p " +
            "ON ip.id_produto = p.id_produto";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n==============================================================");
            System.out.printf("%-5s %-10s %-20s\n",
                    "ID",
                    "COMANDA",
                    "PRODUTO");
            System.out.println("==============================================================");

            while (rs.next()) {

                System.out.printf(
                    "%-5d %-10d %-20s\n",
                    rs.getInt("id_item"),
                    rs.getInt("id_pedido"),
                    rs.getString("produto"));
            }

            System.out.println("==============================================================");

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }
}
