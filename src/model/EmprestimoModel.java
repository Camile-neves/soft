package model;

import bean.EmprestimoBean;
import utils.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class EmprestimoModel {

    // Um empréstimo está ativo enquanto não tem data de devolução
    // ou enquanto a data de devolução ainda não passou.
    private static final String CONDICAO_ATIVO =
            "(data_devolucao IS NULL OR data_devolucao >= CURRENT_DATE)";

    public boolean inserir(EmprestimoBean e) {

        if (e == null || e.getDataEmprestimo() == null) {

            System.out.println("Data do empréstimo é obrigatória.");
            return false;
        }

        if (e.getDataDevolucao() != null
                && e.getDataDevolucao().before(e.getDataEmprestimo())) {

            System.out.println(
                "A data de devolução não pode ser anterior à data do empréstimo.");
            return false;
        }

        if (clienteJaPossuiLivro(e.getIdCliente(), e.getIdLivro())) {

            System.out.println("O cliente já possui este livro emprestado.");
            return false;
        }

        if (livroEmprestado(e.getIdLivro())) {

            System.out.println("Livro já está emprestado.");
            return false;
        }

        String sql =
            "INSERT INTO emprestimo(data_emprestimo,data_devolucao,id_cliente,id_livro) VALUES (?,?,?,?)";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setDate(1, e.getDataEmprestimo());
            stmt.setDate(2, e.getDataDevolucao());
            stmt.setInt(3, e.getIdCliente());
            stmt.setInt(4, e.getIdLivro());

            stmt.executeUpdate();

            return true;

        } catch (Exception ex) {

            System.out.println(ex.getMessage());
            return false;
        }
    }

    public ArrayList<EmprestimoBean> listar() {

        ArrayList<EmprestimoBean> lista = new ArrayList<>();

        String sql = "SELECT * FROM emprestimo";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                EmprestimoBean e = new EmprestimoBean();

                e.setIdEmprestimo(rs.getInt("id_emprestimo"));
                e.setDataEmprestimo(rs.getDate("data_emprestimo"));
                e.setDataDevolucao(rs.getDate("data_devolucao"));
                e.setIdCliente(rs.getInt("id_cliente"));
                e.setIdLivro(rs.getInt("id_livro"));

                lista.add(e);
            }

        } catch (Exception ex) {

            System.out.println(ex.getMessage());
        }

        return lista;
    }

    public boolean remover(int id) {

        String sql = "DELETE FROM emprestimo WHERE id_emprestimo = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);

            if (stmt.executeUpdate() > 0) {
                return true;
            }

            System.out.println("Empréstimo não encontrado.");
            return false;

        } catch (Exception ex) {

            System.out.println(ex.getMessage());
            return false;
        }
    }

    public void listarEmprestimosDetalhados() {

        // Consulta os empréstimos, trazendo as datas, o nome do cliente e o título do livro relacionado.
        String sql =
            "SELECT e.id_emprestimo, " +
            "e.data_emprestimo, " +
            "e.data_devolucao, " +
            "c.nome AS cliente, " +
            "l.titulo AS livro " +
            "FROM emprestimo e " +
            "JOIN cliente c ON e.id_cliente = c.id_cliente " +
            "JOIN livro l ON e.id_livro = l.id_livro";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n=============================================================================");
            System.out.printf("%-5s %-15s %-15s %-20s %-30s\n",
                    "ID",
                    "EMPRÉSTIMO",
                    "DEVOLUÇÃO",
                    "CLIENTE",
                    "LIVRO");
            System.out.println("=============================================================================");

            while (rs.next()) {

                System.out.printf("%-5d %-15s %-15s %-20s %-30s\n",
                        rs.getInt("id_emprestimo"),
                        rs.getDate("data_emprestimo"),
                        rs.getDate("data_devolucao"),
                        rs.getString("cliente"),
                        rs.getString("livro"));
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public boolean livroEmprestado(int idLivro) {

        String sql =
            "SELECT 1 FROM emprestimo WHERE id_livro = ? AND " + CONDICAO_ATIVO;

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idLivro);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean clienteJaPossuiLivro(int idCliente, int idLivro) {

        String sql =
            "SELECT 1 FROM emprestimo " +
            "WHERE id_cliente = ? AND id_livro = ? AND " + CONDICAO_ATIVO;

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);
            stmt.setInt(2, idLivro);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public void listarParaRemocao() {

        String sql =
            "SELECT e.id_emprestimo, " +
            "c.nome AS cliente, " +
            "l.titulo AS livro, " +
            "e.data_emprestimo, " +
            "e.data_devolucao " +
            "FROM emprestimo e " +
            "JOIN cliente c ON e.id_cliente = c.id_cliente " +
            "JOIN livro l ON e.id_livro = l.id_livro";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n===================================================================================");
            System.out.printf(
                "%-5s %-20s %-25s %-15s %-15s%n",
                "ID",
                "CLIENTE",
                "LIVRO",
                "EMPRÉSTIMO",
                "DEVOLUÇÃO");
            System.out.println("===================================================================================");

            while (rs.next()) {

                System.out.printf(
                    "%-5d %-20s %-25s %-15s %-15s%n",
                    rs.getInt("id_emprestimo"),
                    rs.getString("cliente"),
                    rs.getString("livro"),
                    rs.getDate("data_emprestimo"),
                    rs.getDate("data_devolucao"));
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }
}
