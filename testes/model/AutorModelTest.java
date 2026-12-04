package model;

import static org.junit.jupiter.api.Assertions.*;
import static suporte.FakeJdbc.linha;

import bean.AutorBean;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import suporte.Console;
import suporte.FakeJdbc;

public class AutorModelTest {

    private FakeJdbc db;
    private AutorModel model;

    @BeforeEach
    public void preparar() {
        db = new FakeJdbc();
        db.instalar();
        model = new AutorModel();
    }

    @AfterEach
    public void limpar() {
        db.desinstalar();
        db.verificarSemVazamentos();
    }

    @Test
    public void inserirGravaAutorValido() {
        assertTrue(model.inserir(new AutorBean("Machado de Assis")));

        FakeJdbc.Chamada c = db.primeira("INSERT INTO autor");
        assertNotNull(c);
        assertEquals("Machado de Assis", c.params.get(1));
    }

    @Test
    public void inserirRecusaNomeInvalido() {
        Console.capturar(() -> {
            assertFalse(model.inserir(null));
            assertFalse(model.inserir(new AutorBean(null)));
            assertFalse(model.inserir(new AutorBean("   ")));
        });

        assertEquals(0, db.contar("INSERT INTO autor"));
    }

    @Test
    public void listarMontaOsAutores() {
        db.consulta("SELECT * FROM autor",
                linha("id_autor", 1, "nome", "Machado de Assis"),
                linha("id_autor", 2, "nome", "Clarice Lispector"));

        ArrayList<AutorBean> lista = model.listar();

        assertEquals(2, lista.size());
        assertEquals(1, lista.get(0).getIdAutor());
        assertEquals("Machado de Assis", lista.get(0).getNome());
        assertEquals("Clarice Lispector", lista.get(1).getNome());
    }

    @Test
    public void excluirRemoveAutorSemLivrosVinculados() {
        assertTrue(model.excluir(7));

        FakeJdbc.Chamada c = db.primeira("DELETE FROM autor");
        assertNotNull(c);
        assertEquals(7, c.params.get(1));
    }

    @Test
    public void inserirRetornaFalsoQuandoOBancoFalha() {
        db.falharEm("INSERT INTO autor", "falha");

        Console.capturar(() ->
                assertFalse(model.inserir(new AutorBean("Autor Teste"))));
    }
}
