package controller;

import bean.AutorBean;
import model.AutorModel;

import java.util.ArrayList;

public class AutorController {

    private final AutorModel model;

    public AutorController() {
        this(new AutorModel());
    }

    public AutorController(AutorModel model) {
        this.model = model;
    }

    public boolean inserir(AutorBean autor) {
        return model.inserir(autor);
    }

    public ArrayList<AutorBean> listar() {
        return model.listar();
    }

    public AutorBean buscar(int idAutor) {
        return model.buscar(idAutor);
    }

    public AutorBean buscarPorNome(String nome) {
        return model.buscarPorNome(nome);
    }

    public boolean alterar(AutorBean autor) {
        return model.alterar(autor);
    }

    public boolean remover(int idAutor) {
        return model.excluir(idAutor);
    }

    public boolean existeAutor(String nome) {
        return model.existeAutor(nome);
    }
}
