package model;

import bean.ClienteBean;
import utils.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class ClienteModel {

    public boolean inserir(ClienteBean cliente) {

        if (cliente == null
                || cliente.getNome() == null || cliente.getNome().trim().isEmpty()
                || cliente.getEmail() == null || cliente.getEmail().trim().isEmpty()) {

            System.out.println("Nome e email do cliente são obrigatórios.");
            return false;
        }

        if (existeClienteNome(cliente.getNome())) {

            System.out.println("Já existe um cliente com esse nome!");
            return false;
        }

        if (existeCliente(cliente.getEmail())) {

            System.out.println("Cliente já cadastrado!");
            return false;
        }

        String sql = "INSERT INTO cliente(nome,email,telefone) VALUES (?,?,?)";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getEmail());
            stmt.setString(3, cliente.getTelefone());

            stmt.executeUpdate();

            return true;

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public ArrayList<ClienteBean> listar() {

        ArrayList<ClienteBean> lista = new ArrayList<>();

        String sql = "SELECT * FROM cliente";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                ClienteBean cliente = new ClienteBean();

                cliente.setIdCliente(rs.getInt("id_cliente"));
                cliente.setNome(rs.getString("nome"));
                cliente.setEmail(rs.getString("email"));
                cliente.setTelefone(rs.getString("telefone"));

                lista.add(cliente);
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        return lista;
    }

    public boolean remover(int id) {

        // A mensagem original já citava pedidos e empréstimos, mas só os
        // empréstimos eram verificados: remover um cliente com comanda
        // estourava a FK fk_pedido_cliente.
        if (possuiEmprestimo(id) || possuiPedido(id)) {

            System.out.println("Não é possível remover este cliente porque existem registros vinculados (pedidos ou empréstimos).");

            return false;
        }

        String sql = "DELETE FROM cliente WHERE id_cliente = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);

            if (stmt.executeUpdate() > 0) {
                return true;
            }

            System.out.println("Cliente não encontrado.");
            return false;

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean existeCliente(String email) {

        return existe("SELECT 1 FROM cliente WHERE email = ?", email);
    }

    public boolean existeClienteNome(String nome) {

        return existe("SELECT 1 FROM cliente WHERE nome = ?", nome);
    }

    public boolean possuiEmprestimo(int idCliente) {

        return existe("SELECT 1 FROM emprestimo WHERE id_cliente = ?", idCliente);
    }

    public boolean possuiPedido(int idCliente) {

        return existe("SELECT 1 FROM pedido WHERE id_cliente = ?", idCliente);
    }

    private boolean existe(String sql, Object parametro) {

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            if (parametro instanceof Integer) {
                stmt.setInt(1, (Integer) parametro);
            } else {
                stmt.setString(1, (String) parametro);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
            return false;
        }
    }
}
