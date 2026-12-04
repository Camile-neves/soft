package model;

import static org.junit.jupiter.api.Assertions.*;
import static suporte.FakeJdbc.linha;

import bean.PedidoBean;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import suporte.Console;
import suporte.FakeJdbc;

public class PedidoModelTest {

    private static final Date DATA = Date.valueOf("2026-12-02");

    private FakeJdbc db;
    private PedidoModel model;

    @BeforeEach
    public void preparar() {
        db = new FakeJdbc();
        db.instalar();
        model = new PedidoModel();
    }

    @AfterEach
    public void limpar() {
        db.desinstalar();
        db.verificarSemVazamentos();
    }

    // ------------------------------------------------------------ inserir



    // Testes essenciais: inserção, validação, listagem, exclusão e erro.

    @Test
    public void inserirCriaComandaParaClienteSemComanda() {
        assertTrue(model.inserir(new PedidoBean(DATA, 0, 3)));

        FakeJdbc.Chamada c = db.primeira("INSERT INTO pedido");
        assertNotNull(c);
        assertEquals(DATA, c.params.get(1));
        assertEquals(0.0, (Double) c.params.get(2), 0.0001);
        assertEquals(3, c.params.get(3));
    }

    @Test
    public void inserirRecusaPedidoNuloOuSemData() {
        Console.capturar(() -> {
            assertFalse(model.inserir(null));
            assertFalse(model.inserir(new PedidoBean(null, 0, 3)));
        });

        assertEquals(0, db.conexoesAbertas);
    }

    @Test
    public void listarMontaOsPedidos() {
        db.consulta("SELECT * FROM pedido",
                linha("id_pedido", 1, "data_pedido", DATA, "valor_total", 42.5, "id_cliente", 3));

        ArrayList<PedidoBean> lista = model.listar();

        assertEquals(1, lista.size());
        PedidoBean p = lista.get(0);
        assertEquals(1, p.getIdPedido());
        assertEquals(DATA, p.getDataPedido());
        assertEquals(42.5, p.getValorTotal(), 0.0001);
        assertEquals(3, p.getIdCliente());
    }

    @Test
    public void removerApagaItensEPedidoNaMesmaTransacao() {
        // antes o DELETE do pedido estourava a FK quando havia itens
        assertTrue(model.remover(5));

        List<String> sqls = db.sqls();
        assertEquals(2, sqls.size());
        assertTrue(sqls.get(0).contains("DELETE FROM item_pedido"));
        assertTrue(sqls.get(1).contains("DELETE FROM pedido"));
        assertEquals(5, db.chamadas.get(0).params.get(1));
        assertEquals(5, db.chamadas.get(1).params.get(1));

        assertTrue(db.transacaoIniciada);
        assertEquals(1, db.commits);
        assertEquals(0, db.rollbacks);
    }

    @Test
    public void inserirRetornaFalsoQuandoOBancoFalha() {
        db.falharEm("INSERT INTO pedido", "falha");

        Console.capturar(() -> assertFalse(model.inserir(new PedidoBean(DATA, 0, 3))));
    }
}
