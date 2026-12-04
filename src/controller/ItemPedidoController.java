package controller;

import bean.ItemPedidoBean;
import model.ItemPedidoModel;

import java.util.ArrayList;

public class ItemPedidoController {

    private final ItemPedidoModel model;

    public ItemPedidoController() {
        this(new ItemPedidoModel());
    }

    public ItemPedidoController(ItemPedidoModel model) {
        this.model = model;
    }

    public boolean inserir(ItemPedidoBean item) {
        return model.inserir(item);
    }

    public ArrayList<ItemPedidoBean> listar() {
        return model.listar();
    }

    public boolean remover(int id) {
        return model.remover(id);
    }

    public void listarDetalhado() {
        model.listarDetalhado();
    }

    public void listarParaRemocao() {
        model.listarParaRemocao();
    }
}
