package model;

import bean.AutorBean;
import utils.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class LivroAutorModel {

    // =====================================================
    // INSERIR RELAÇÃO LIVRO x AUTOR (N:N)
    // =====================================================
    public boolean inserir(int idLivro, int idAutor) {

        try (Connection con = Conexao.conectar()) {

            inserir(con, idLivro, idAutor);

            return true;

        } catch (Exception erro) {

            System.out.println("Erro ao inserir autor do livro: " + erro.getMessage());
            return false;
        }
    }

    /** Variante que usa uma conexão já aberta (para participar de uma transação). */
    void inserir(Connection con, int idLivro, int idAutor) throws SQLException {

        String sql =
            "INSERT INTO livro_autor (id_livro, id_autor) VALUES (?, ?)";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idLivro);
            stmt.setInt(2, idAutor);

            stmt.executeUpdate();
        }
    }

    // =====================================================
    // EXCLUIR TODOS OS AUTORES DE UM LIVRO
    // =====================================================
    public boolean excluirAutoresLivro(int idLivro) {

        try (Connection con = Conexao.conectar()) {

            excluirAutoresLivro(con, idLivro);

            return true;

        } catch (Exception erro) {

            System.out.println("Erro ao excluir autores do livro: " + erro.getMessage());
            return false;
        }
    }

    /** Variante que usa uma conexão já aberta (para participar de uma transação). */
    void excluirAutoresLivro(Connection con, int idLivro) throws SQLException {

        String sql = "DELETE FROM livro_autor WHERE id_livro = ?";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idLivro);

            stmt.executeUpdate();
        }
    }

    public ArrayList<AutorBean> listarAutoresLivro(int idLivro) {

        ArrayList<AutorBean> lista = new ArrayList<>();

        String sql =
            "SELECT a.id_autor, a.nome " +
            "FROM autor a " +
            "JOIN livro_autor la ON a.id_autor = la.id_autor " +
            "WHERE la.id_livro = ? " +
            "ORDER BY a.nome";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idLivro);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    AutorBean autor = new AutorBean();

                    autor.setIdAutor(rs.getInt("id_autor"));
                    autor.setNome(rs.getString("nome"));

                    lista.add(autor);
                }
            }

        } catch (Exception erro) {

            System.out.println("Erro ao listar autores do livro: " + erro.getMessage());
        }

        return lista;
    }

    public boolean existeRelacao(int idLivro, int idAutor) {

        String sql =
            "SELECT 1 FROM livro_autor WHERE id_livro = ? AND id_autor = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idLivro);
            stmt.setInt(2, idAutor);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (Exception erro) {

            System.out.println("Erro ao verificar relacionamento: " + erro.getMessage());
            return false;
        }
    }
}
