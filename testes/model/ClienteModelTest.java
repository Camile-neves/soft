package model;

import static org.junit.jupiter.api.Assertions.*;
import static suporte.FakeJdbc.linha;

import bean.ClienteBean;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import suporte.Console;
import suporte.FakeJdbc;

public class ClienteModelTest {

    private FakeJdbc db;
    private ClienteModel model;

    @BeforeEach
    public void preparar() {
        db = new FakeJdbc();
        db.instalar();
        model = new ClienteModel();
    }

    @AfterEach
    public void limpar() {
        db.desinstalar();
        db.verificarSemVazamentos();
    }

    // ------------------------------------------------------------ inserir



    // Testes essenciais: inserção, validação, listagem, exclusão e erro.

    @Test
    public void inserirGravaClienteNovo() {
        assertTrue(model.inserir(new ClienteBean("João Silva", "joao@email.com", "47988880002")));

        FakeJdbc.Chamada c = db.primeira("INSERT INTO cliente");
        assertNotNull(c);
        assertEquals("João Silva", c.params.get(1));
        assertEquals("joao@email.com", c.params.get(2));
        assertEquals("47988880002", c.params.get(3));
    }

    @Test
    public void inserirRecusaDadosObrigatoriosAusentes() {
        Console.capturar(() -> {
            assertFalse(model.inserir(null));
            assertFalse(model.inserir(new ClienteBean(null, "a@b.com", "1")));
            assertFalse(model.inserir(new ClienteBean("  ", "a@b.com", "1")));
            assertFalse(model.inserir(new ClienteBean("Ana", null, "1")));
            assertFalse(model.inserir(new ClienteBean("Ana", "", "1")));
        });

        assertEquals(0, db.conexoesAbertas);
    }

    @Test
    public void listarMontaOsClientes() {
        db.consulta("SELECT * FROM cliente",
                linha("id_cliente", 1, "nome", "João", "email", "j@e.com", "telefone", "111"),
                linha("id_cliente", 2, "nome", "Maria", "email", "m@e.com", "telefone", "222"));

        ArrayList<ClienteBean> lista = model.listar();

        assertEquals(2, lista.size());
        assertEquals(1, lista.get(0).getIdCliente());
        assertEquals("João", lista.get(0).getNome());
        assertEquals("j@e.com", lista.get(0).getEmail());
        assertEquals("111", lista.get(0).getTelefone());
        assertEquals("Maria", lista.get(1).getNome());
    }

    @Test
    public void removerApagaClienteSemVinculos() {
        assertTrue(model.remover(3));

        assertEquals(3, db.primeira("DELETE FROM cliente").params.get(1));
    }

    @Test
    public void inserirRetornaFalsoQuandoOBancoFalha() {
        db.falharEm("INSERT INTO cliente", "falha");

        Console.capturar(() ->
                assertFalse(model.inserir(new ClienteBean("Ana", "ana@email.com", "1"))));
    }
}
