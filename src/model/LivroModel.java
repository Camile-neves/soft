package model;

import bean.AutorBean;
import bean.LivroBean;
import utils.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

public class LivroModel {

    private LivroAutorModel livroAutorModel = new LivroAutorModel();

    public boolean inserir(LivroBean livro) {

        if (livro == null
                || livro.getTitulo() == null
                || livro.getTitulo().trim().isEmpty()) {

            System.out.println("O título não pode ficar vazio.");
            return false;
        }

        if (livro.getPreco() < 0) {

            System.out.println("Preço inválido.");
            return false;
        }

        // Regra do sistema: todo livro deve possuir pelo menos um autor.
        if (livro.getAutores() == null || livro.getAutores().isEmpty()) {

            System.out.println("Todo livro deve possuir pelo menos um autor.");
            return false;
        }

        if (existeLivro(livro.getTitulo())) {

            System.out.println("Livro já cadastrado!");
            return false;
        }

        String sql = "INSERT INTO livro(titulo,preco) VALUES (?,?)";

        // Livro e vínculos com autores entram na mesma transação:
        // antes, uma falha no meio deixava o livro salvo sem autor.
        try (Connection con = Conexao.conectar()) {

            con.setAutoCommit(false);

            try {

                int idLivro = 0;

                try (PreparedStatement stmt = con.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setString(1, livro.getTitulo());
                    stmt.setDouble(2, livro.getPreco());

                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {

                        if (rs.next()) {
                            idLivro = rs.getInt(1);
                        }
                    }
                }

                for (AutorBean autor : livro.getAutores()) {

                    livroAutorModel.inserir(con, idLivro, autor.getIdAutor());
                }

                livro.setIdLivro(idLivro);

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

    public ArrayList<LivroBean> listar() {

        ArrayList<LivroBean> lista = new ArrayList<>();

        String sql = "SELECT * FROM livro ORDER BY titulo";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                LivroBean livro = new LivroBean();

                livro.setIdLivro(rs.getInt("id_livro"));
                livro.setTitulo(rs.getString("titulo"));
                livro.setPreco(rs.getDouble("preco"));

                lista.add(livro);
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        // Os autores são carregados depois de fechar a consulta principal,
        // para não manter uma conexão aberta enquanto abre outras.
        for (LivroBean livro : lista) {

            livro.setAutores(
                livroAutorModel.listarAutoresLivro(livro.getIdLivro()));
        }

        return lista;
    }

    public boolean existeLivro(String titulo) {

        String sql = "SELECT 1 FROM livro WHERE titulo = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, titulo);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean remover(int id) {

        String clienteAtivo = livroEmprestadoPara(id);

        if (clienteAtivo != null) {

            System.out.println(
                "Livro sendo emprestado para "
                + clienteAtivo
                + ". Não é possível removê-lo.");

            return false;
        }

        String clienteHistorico = possuiHistoricoEmprestimo(id);

        if (clienteHistorico != null) {

            System.out.println(
                "Livro possui histórico de empréstimos para "
                + clienteHistorico
                + ". Não é possível removê-lo.");

            return false;
        }

        String sql = "DELETE FROM livro WHERE id_livro = ?";

        try (Connection con = Conexao.conectar()) {

            con.setAutoCommit(false);

            try {

                livroAutorModel.excluirAutoresLivro(con, id);

                try (PreparedStatement stmt = con.prepareStatement(sql)) {

                    stmt.setInt(1, id);

                    if (stmt.executeUpdate() == 0) {

                        con.rollback();
                        System.out.println("Livro não encontrado.");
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

    /** Nome do cliente que está com o livro emprestado agora, ou null. */
    public String livroEmprestadoPara(int idLivro) {

        String sql =
            "SELECT c.nome " +
            "FROM emprestimo e " +
            "JOIN cliente c ON e.id_cliente = c.id_cliente " +
            "WHERE e.id_livro = ? " +
            "AND (e.data_devolucao IS NULL OR e.data_devolucao >= CURRENT_DATE)";

        return primeiroNome(sql, idLivro);
    }

    /** Nome do primeiro cliente que já pegou o livro emprestado, ou null. */
    public String possuiHistoricoEmprestimo(int idLivro) {

        String sql =
            "SELECT c.nome " +
            "FROM emprestimo e " +
            "JOIN cliente c ON e.id_cliente = c.id_cliente " +
            "WHERE e.id_livro = ?";

        return primeiroNome(sql, idLivro);
    }

    private String primeiroNome(String sql, int idLivro) {

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idLivro);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("nome");
                }
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        return null;
    }

    // Retorna o id do último livro cadastrado
    public int buscarUltimoLivro() {

        String sql = "SELECT MAX(id_livro) AS ultimo FROM livro";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("ultimo");
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        return 0;
    }
}
