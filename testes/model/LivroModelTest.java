package model;

import static org.junit.jupiter.api.Assertions.*;
import static suporte.FakeJdbc.linha;

import bean.AutorBean;
import bean.LivroBean;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import suporte.Console;
import suporte.FakeJdbc;

public class LivroModelTest {

    private FakeJdbc db;
    private LivroModel model;

    @BeforeEach
    public void preparar() {
        db = new FakeJdbc();
        db.instalar();
        model = new LivroModel();
    }

    @AfterEach
    public void limpar() {
        db.desinstalar();
        db.verificarSemVazamentos();
    }

    private LivroBean livroValido() {
        LivroBean livro = new LivroBean();
        livro.setTitulo("Dom Casmurro");
        livro.setPreco(39.90);
        AutorBean autor = new AutorBean("Machado de Assis");
        autor.setIdAutor(1);
        livro.adicionarAutor(autor);
        return livro;
    }

    @Test
    public void inserirGravaLivroEAutorVinculado() {
        db.chaveGerada(12);

        assertTrue(model.inserir(livroValido()));

        assertNotNull(db.primeira("INSERT INTO livro"));
        FakeJdbc.Chamada vinculo = db.primeira("INSERT INTO livro_autor");
        assertNotNull(vinculo);
        assertEquals(12, vinculo.params.get(1));
        assertEquals(1, vinculo.params.get(2));
        assertEquals(1, db.commits);
    }

    @Test
    public void inserirRecusaDadosInvalidos() {
        LivroBean semTitulo = livroValido();
        semTitulo.setTitulo("  ");
        LivroBean semAutor = new LivroBean();
        semAutor.setTitulo("Livro sem autor");
        semAutor.setPreco(20.0);
        LivroBean precoNegativo = livroValido();
        precoNegativo.setPreco(-1.0);

        Console.capturar(() -> {
            assertFalse(model.inserir(null));
            assertFalse(model.inserir(semTitulo));
            assertFalse(model.inserir(semAutor));
            assertFalse(model.inserir(precoNegativo));
        });

        assertEquals(0, db.contar("INSERT INTO livro"));
    }

    @Test
    public void listarMontaLivrosEAutores() {
        db.consulta("SELECT * FROM livro",
                linha("id_livro", 3, "titulo", "Dom Casmurro", "preco", 39.90));
        db.consulta("FROM autor a",
                linha("id_autor", 1, "nome", "Machado de Assis"));

        ArrayList<LivroBean> lista = model.listar();

        assertEquals(1, lista.size());
        assertEquals("Dom Casmurro", lista.get(0).getTitulo());
        assertEquals(39.90, lista.get(0).getPreco(), 0.0001);
        assertEquals(1, lista.get(0).getAutores().size());
        assertEquals("Machado de Assis", lista.get(0).getAutores().get(0).getNome());
    }

    @Test
    public void removerExcluiLivroSemEmprestimos() {
        assertTrue(model.remover(3));

        assertNotNull(db.primeira("DELETE FROM livro_autor"));
        FakeJdbc.Chamada exclusao = db.primeira("DELETE FROM livro");
        assertNotNull(exclusao);
        assertEquals(3, exclusao.params.get(1));
        assertEquals(1, db.commits);
    }

    @Test
    public void inserirRetornaFalsoQuandoOBancoFalha() {
        db.falharEm("INSERT INTO livro", "falha");

        Console.capturar(() -> assertFalse(model.inserir(livroValido())));

        assertEquals(1, db.rollbacks);
    }
}
