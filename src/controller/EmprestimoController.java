package controller;

import bean.EmprestimoBean;
import model.EmprestimoModel;

import java.util.ArrayList;

public class EmprestimoController {

    private final EmprestimoModel model;

    public EmprestimoController() {
        this(new EmprestimoModel());
    }

    public EmprestimoController(EmprestimoModel model) {
        this.model = model;
    }

    public boolean inserir(EmprestimoBean e) {
        return model.inserir(e);
    }

    public ArrayList<EmprestimoBean> listar() {
        return model.listar();
    }

    public boolean remover(int id) {
        return model.remover(id);
    }

    public void listarEmprestimosDetalhados() {
        model.listarEmprestimosDetalhados();
    }

    public boolean livroEmprestado(int idLivro) {
        return model.livroEmprestado(idLivro);
    }

    public boolean clienteJaPossuiLivro(int idCliente, int idLivro) {
        return model.clienteJaPossuiLivro(idCliente, idLivro);
    }

    public void listarParaRemocao() {
        model.listarParaRemocao();
    }
}
