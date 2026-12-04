package model;

import bean.AutorBean;
import utils.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class AutorModel {

    public boolean inserir(AutorBean autor) {

        if (autor == null || autor.getNome() == null || autor.getNome().trim().isEmpty()) {

            System.out.println("O nome do autor não pode ficar vazio.");
            return false;
        }

        if (existeAutor(autor.getNome())) {

            System.out.println("Autor já cadastrado.");
            return false;
        }

        String sql = "INSERT INTO autor(nome) VALUES (?)";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, autor.getNome());
            stmt.executeUpdate();

            return true;

        } catch (Exception erro) {

            System.out.println("Erro ao inserir autor: " + erro.getMessage());
            return false;
        }
    }

    public ArrayList<AutorBean> listar() {

        ArrayList<AutorBean> lista = new ArrayList<>();

        String sql = "SELECT * FROM autor ORDER BY nome";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                AutorBean a = new AutorBean();
                a.setIdAutor(rs.getInt("id_autor"));
                a.setNome(rs.getString("nome"));

                lista.add(a);
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        return lista;
    }

    public AutorBean buscar(int idAutor) {

        String sql = "SELECT * FROM autor WHERE id_autor = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idAutor);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return montar(rs);
                }
            }

        } catch (Exception erro) {

            System.out.println("Erro ao buscar autor: " + erro.getMessage());
        }

        return null;
    }

    public AutorBean buscarPorNome(String nome) {

        String sql = "SELECT * FROM autor WHERE nome = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, nome);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return montar(rs);
                }
            }

        } catch (Exception erro) {

            System.out.println("Erro ao buscar autor: " + erro.getMessage());
        }

        return null;
    }

    private AutorBean montar(ResultSet rs) throws java.sql.SQLException {

        AutorBean autor = new AutorBean();
        autor.setIdAutor(rs.getInt("id_autor"));
        autor.setNome(rs.getString("nome"));
        return autor;
    }

    public boolean alterar(AutorBean autor) {

        String sql = "UPDATE autor SET nome=? WHERE id_autor=?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, autor.getNome());
            stmt.setInt(2, autor.getIdAutor());

            if (stmt.executeUpdate() > 0) {
                return true;
            }

            System.out.println("Autor não encontrado.");
            return false;

        } catch (Exception erro) {

            System.out.println("Erro ao alterar autor: " + erro.getMessage());
            return false;
        }
    }

    public boolean excluir(int idAutor) {

        if (possuiLivros(idAutor)) {

            System.out.println(
                "Autor está vinculado a um ou mais livros e não pode ser removido.");

            return false;
        }

        String sql = "DELETE FROM autor WHERE id_autor=?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idAutor);

            if (stmt.executeUpdate() > 0) {
                return true;
            }

            System.out.println("Autor não encontrado.");
            return false;

        } catch (Exception erro) {

            System.out.println("Erro ao excluir autor: " + erro.getMessage());
            return false;
        }
    }

    public boolean possuiLivros(int idAutor) {

        String sql = "SELECT 1 FROM livro_autor WHERE id_autor = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idAutor);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean existeAutor(String nome) {

        // UPPER nos dois lados para comparar sem diferenciar maiúsculas/minúsculas
        String sql = "SELECT 1 FROM autor WHERE UPPER(nome) = UPPER(?)";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, nome);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }
}
