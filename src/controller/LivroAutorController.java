package controller;

import bean.AutorBean;
import model.LivroAutorModel;

import java.util.ArrayList;

public class LivroAutorController {

    private final LivroAutorModel model;

    public LivroAutorController() {
        this(new LivroAutorModel());
    }

    public LivroAutorController(LivroAutorModel model) {
        this.model = model;
    }

    public boolean inserir(int idLivro, int idAutor) {
        return model.inserir(idLivro, idAutor);
    }

    public boolean excluirAutoresLivro(int idLivro) {
        return model.excluirAutoresLivro(idLivro);
    }

    public ArrayList<AutorBean> listarAutoresLivro(int idLivro) {
        return model.listarAutoresLivro(idLivro);
    }

    public boolean existeRelacao(int idLivro, int idAutor) {
        return model.existeRelacao(idLivro, idAutor);
    }
}
