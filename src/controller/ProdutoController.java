package controller;

import bean.ProdutoBean;
import model.ProdutoModel;

import java.util.ArrayList;

public class ProdutoController {

    private final ProdutoModel model;

    public ProdutoController() {
        this(new ProdutoModel());
    }

    public ProdutoController(ProdutoModel model) {
        this.model = model;
    }

    public boolean inserir(ProdutoBean produto) {
        return model.inserir(produto);
    }

    public ArrayList<ProdutoBean> listar() {
        return model.listar();
    }

    public boolean remover(int id) {
        return model.remover(id);
    }

    public void produtoMaisVendido() {
        model.produtoMaisVendido();
    }

    public double buscarPreco(int idProduto) {
        return model.buscarPreco(idProduto);
    }
}
