package model;

import static org.junit.jupiter.api.Assertions.*;
import static suporte.FakeJdbc.linha;

import bean.ProdutoBean;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import suporte.Console;
import suporte.FakeJdbc;

public class ProdutoModelTest {

    private FakeJdbc db;
    private ProdutoModel model;

    @BeforeEach
    public void preparar() {
        db = new FakeJdbc();
        db.instalar();
        model = new ProdutoModel();
    }

    @AfterEach
    public void limpar() {
        db.desinstalar();
        db.verificarSemVazamentos();
    }

    // ------------------------------------------------------------ inserir



    // Testes essenciais: inserção, validação, listagem, exclusão e erro.

    @Test
    public void inserirGravaProdutoValido() {
        assertTrue(model.inserir(new ProdutoBean("Café Expresso", "Bebida", 6.0)));

        FakeJdbc.Chamada c = db.primeira("INSERT INTO produto");
        assertNotNull(c);
        assertEquals("Café Expresso", c.params.get(1));
        assertEquals("Bebida", c.params.get(2));
        assertEquals(6.0, (Double) c.params.get(3), 0.0001);
    }

    @Test
    public void inserirRecusaDadosInvalidosSemTocarNoBanco() {
        Console.capturar(() -> {
            assertFalse(model.inserir(null));
            assertFalse(model.inserir(new ProdutoBean(null, "Bebida", 5.0)));
            assertFalse(model.inserir(new ProdutoBean("   ", "Bebida", 5.0)));
            assertFalse(model.inserir(new ProdutoBean("Café", "Bebida", 0.0)));
            assertFalse(model.inserir(new ProdutoBean("Café", "Bebida", -1.0)));
        });

        assertEquals(0, db.conexoesAbertas);
    }

    @Test
    public void listarMontaOsProdutos() {
        db.consulta("SELECT * FROM produto",
                linha("id_produto", 1, "nome", "Café Expresso", "categoria", "Bebida", "preco", 6.0),
                linha("id_produto", 2, "nome", "Pão de Queijo", "categoria", "Comida", "preco", 5.0));

        ArrayList<ProdutoBean> lista = model.listar();

        assertEquals(2, lista.size());
        assertEquals(1, lista.get(0).getIdProduto());
        assertEquals("Café Expresso", lista.get(0).getNome());
        assertEquals("Bebida", lista.get(0).getCategoria());
        assertEquals(6.0, lista.get(0).getPreco(), 0.0001);
        assertEquals("Pão de Queijo", lista.get(1).getNome());
    }

    @Test
    public void removerApagaProdutoSemVendas() {
        assertTrue(model.remover(3));

        assertEquals(3, db.primeira("DELETE FROM produto").params.get(1));
    }

    @Test
    public void inserirRetornaFalsoQuandoOBancoFalha() {
        db.falharEm("INSERT INTO produto", "falha");

        Console.capturar(() -> assertFalse(model.inserir(new ProdutoBean("Café", "Bebida", 5.0))));
    }
}
