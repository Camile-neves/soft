package model;

import static org.junit.jupiter.api.Assertions.*;
import static suporte.FakeJdbc.linha;

import bean.ItemPedidoBean;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import suporte.Console;
import suporte.FakeJdbc;

public class ItemPedidoModelTest {

    private FakeJdbc db;
    private ItemPedidoModel model;

    @BeforeEach
    public void preparar() {
        db = new FakeJdbc();
        db.instalar();
        model = new ItemPedidoModel();
    }

    @AfterEach
    public void limpar() {
        db.desinstalar();
        db.verificarSemVazamentos();
    }

    // ------------------------------------------------------------ inserir



    // Testes essenciais: inserção, validação, listagem, exclusão e erro.

    @Test
    public void inserirGravaItemEAtualizaTotalNaMesmaTransacao() {
        assertTrue(model.inserir(new ItemPedidoBean(2, 5, 3, 18.0)));

        List<String> sqls = db.sqls();
        assertEquals(2, sqls.size());
        assertTrue(sqls.get(0).contains("INSERT INTO item_pedido"));
        assertTrue(sqls.get(1).contains("UPDATE pedido"));

        FakeJdbc.Chamada insert = db.chamadas.get(0);
        assertEquals(2, insert.params.get(1));
        assertEquals(5, insert.params.get(2));
        assertEquals(3, insert.params.get(3));
        assertEquals(18.0, (Double) insert.params.get(4), 0.0001);

        FakeJdbc.Chamada update = db.chamadas.get(1);
        assertEquals(18.0, (Double) update.params.get(1), 0.0001);
        assertEquals(2, update.params.get(2));

        assertTrue(db.transacaoIniciada);
        assertEquals(1, db.commits);
        assertEquals(0, db.rollbacks);
        assertEquals(1, db.conexoesAbertas);
    }

    @Test
    public void inserirRecusaQuantidadeInvalidaSemTocarNoBanco() {
        Console.capturar(() -> {
            assertFalse(model.inserir(null));
            assertFalse(model.inserir(new ItemPedidoBean(1, 1, 0, 5.0)));
            assertFalse(model.inserir(new ItemPedidoBean(1, 1, -2, 5.0)));
        });

        assertEquals(0, db.conexoesAbertas);
    }

    @Test
    public void listarMontaOsItens() {
        db.consulta("SELECT * FROM item_pedido",
                linha("id_item", 1, "id_pedido", 2, "id_produto", 3, "quantidade", 4, "subtotal", 24.0));

        ArrayList<ItemPedidoBean> lista = model.listar();

        assertEquals(1, lista.size());
        ItemPedidoBean i = lista.get(0);
        assertEquals(1, i.getIdItem());
        assertEquals(2, i.getIdPedido());
        assertEquals(3, i.getIdProduto());
        assertEquals(4, i.getQuantidade());
        assertEquals(24.0, i.getSubtotal(), 0.0001);
    }

    @Test
    public void removerApagaItemEDescontaDoTotal() {
        db.consulta("SELECT id_pedido, subtotal", linha("id_pedido", 3, "subtotal", 12.5));

        assertTrue(model.remover(9));

        List<String> sqls = db.sqls();
        assertEquals(3, sqls.size());
        assertTrue(sqls.get(0).contains("SELECT id_pedido, subtotal"));
        assertTrue(sqls.get(1).contains("DELETE FROM item_pedido"));
        assertTrue(sqls.get(2).contains("UPDATE pedido"));

        assertEquals(9, db.chamadas.get(0).params.get(1));
        assertEquals(9, db.chamadas.get(1).params.get(1));
        assertEquals(12.5, (Double) db.chamadas.get(2).params.get(1), 0.0001);
        assertEquals(3, db.chamadas.get(2).params.get(2));

        assertEquals(1, db.commits);
        assertEquals(0, db.rollbacks);
    }

    @Test
    public void inserirDesfazTudoQuandoOInsertFalha() {
        db.falharEm("INSERT INTO item_pedido", "violação de FK");

        Console.capturar(() -> assertFalse(model.inserir(new ItemPedidoBean(2, 5, 1, 6.0))));

        assertEquals(1, db.rollbacks);
        assertEquals(0, db.commits);
        assertEquals(0, db.contar("UPDATE pedido"));
    }
}
