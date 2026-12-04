package model;

import static org.junit.jupiter.api.Assertions.*;
import static suporte.FakeJdbc.linha;

import bean.EmprestimoBean;
import java.sql.Date;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import suporte.Console;
import suporte.FakeJdbc;

public class EmprestimoModelTest {

    private FakeJdbc db;
    private EmprestimoModel model;

    @BeforeEach
    public void preparar() {
        db = new FakeJdbc();
        db.instalar();
        model = new EmprestimoModel();
    }

    @AfterEach
    public void limpar() {
        db.desinstalar();
        db.verificarSemVazamentos();
    }

    private EmprestimoBean emprestimoValido() {
        return new EmprestimoBean(
                Date.valueOf("2026-12-01"),
                Date.valueOf("2026-12-15"),
                2,
                5);
    }

    @Test
    public void inserirGravaEmprestimoValido() {
        assertTrue(model.inserir(emprestimoValido()));

        FakeJdbc.Chamada c = db.primeira("INSERT INTO emprestimo");
        assertNotNull(c);
        assertEquals(Date.valueOf("2026-12-01"), c.params.get(1));
        assertEquals(Date.valueOf("2026-12-15"), c.params.get(2));
        assertEquals(2, c.params.get(3));
        assertEquals(5, c.params.get(4));
    }

    @Test
    public void inserirRecusaDatasInvalidas() {
        EmprestimoBean semData = emprestimoValido();
        semData.setDataEmprestimo(null);
        EmprestimoBean devolucaoAnterior = new EmprestimoBean(
                Date.valueOf("2026-12-10"),
                Date.valueOf("2026-12-09"),
                2,
                5);

        Console.capturar(() -> {
            assertFalse(model.inserir(null));
            assertFalse(model.inserir(semData));
            assertFalse(model.inserir(devolucaoAnterior));
        });

        assertEquals(0, db.contar("INSERT INTO emprestimo"));
    }

    @Test
    public void listarMontaOsEmprestimos() {
        db.consulta("SELECT * FROM emprestimo",
                linha("id_emprestimo", 1,
                      "data_emprestimo", Date.valueOf("2026-12-01"),
                      "data_devolucao", Date.valueOf("2026-12-15"),
                      "id_cliente", 2,
                      "id_livro", 5));

        ArrayList<EmprestimoBean> lista = model.listar();

        assertEquals(1, lista.size());
        assertEquals(1, lista.get(0).getIdEmprestimo());
        assertEquals(Date.valueOf("2026-12-01"), lista.get(0).getDataEmprestimo());
        assertEquals(2, lista.get(0).getIdCliente());
        assertEquals(5, lista.get(0).getIdLivro());
    }

    @Test
    public void removerApagaEmprestimo() {
        assertTrue(model.remover(8));

        FakeJdbc.Chamada c = db.primeira("DELETE FROM emprestimo");
        assertNotNull(c);
        assertEquals(8, c.params.get(1));
    }

    @Test
    public void inserirRetornaFalsoQuandoOBancoFalha() {
        db.falharEm("INSERT INTO emprestimo", "falha");

        Console.capturar(() ->
                assertFalse(model.inserir(emprestimoValido())));
    }
}
