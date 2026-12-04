package controller;

import bean.LivroBean;
import model.LivroModel;

import java.util.ArrayList;

public class LivroController {

    private final LivroModel model;

    public LivroController() {
        this(new LivroModel());
    }

    public LivroController(LivroModel model) {
        this.model = model;
    }

    public boolean inserir(LivroBean livro) {
        return model.inserir(livro);
    }

    public ArrayList<LivroBean> listar() {
        return model.listar();
    }

    public boolean remover(int id) {
        return model.remover(id);
    }

    public int buscarUltimoLivro() {
        return model.buscarUltimoLivro();
    }
}
