package model;

import bean.ProdutoBean;
import utils.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class ProdutoModel {

    public boolean inserir(ProdutoBean produto) {

        if (produto == null
                || produto.getNome() == null
                || produto.getNome().trim().isEmpty()) {

            System.out.println("O nome do produto não pode ficar vazio.");
            return false;
        }

        if (produto.getPreco() <= 0) {

            System.out.println("O preço deve ser maior que zero.");
            return false;
        }

        String sql = "INSERT INTO produto(nome,categoria,preco) VALUES (?,?,?)";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getCategoria());
            stmt.setDouble(3, produto.getPreco());

            stmt.executeUpdate();

            return true;

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public ArrayList<ProdutoBean> listar() {

        ArrayList<ProdutoBean> lista = new ArrayList<>();

        String sql = "SELECT * FROM produto";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                ProdutoBean p = new ProdutoBean();

                p.setIdProduto(rs.getInt("id_produto"));
                p.setNome(rs.getString("nome"));
                p.setCategoria(rs.getString("categoria"));
                p.setPreco(rs.getDouble("preco"));

                lista.add(p);
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        return lista;
    }

    public boolean remover(int id) {

        // item_pedido referencia produto (fk_item_produto): sem esta checagem
        // o usuário via apenas a mensagem crua do erro de FK do PostgreSQL.
        if (possuiVendas(id)) {

            System.out.println(
                "Não é possível remover este produto porque ele consta em uma ou mais comandas.");

            return false;
        }

        String sql = "DELETE FROM produto WHERE id_produto = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);

            if (stmt.executeUpdate() > 0) {
                return true;
            }

            System.out.println("Produto não encontrado.");
            return false;

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean possuiVendas(int idProduto) {

        String sql = "SELECT 1 FROM item_pedido WHERE id_produto = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idProduto);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public void produtoMaisVendido() {

        // Retorna o produto mais vendido, considerando a quantidade total vendida.
        String sql =
            "SELECT p.nome, SUM(ip.quantidade) AS total_vendido " +
            "FROM produto p " +
            "JOIN item_pedido ip ON p.id_produto = ip.id_produto " +
            "GROUP BY p.id_produto, p.nome " +
            "ORDER BY total_vendido DESC " +
            "LIMIT 1";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {

                System.out.println("\n========================================");
                System.out.println("         PRODUTO MAIS VENDIDO");
                System.out.println("========================================");

                System.out.println("Produto: " + rs.getString("nome"));

                System.out.println(
                    "Quantidade vendida: " + rs.getInt("total_vendido"));

            } else {

                System.out.println("Nenhum produto vendido até o momento.");
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public double buscarPreco(int idProduto) {

        String sql = "SELECT preco FROM produto WHERE id_produto = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idProduto);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble("preco");
                }
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        return 0;
    }
}
