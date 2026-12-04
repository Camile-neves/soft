package controller;

import bean.PedidoBean;
import model.PedidoModel;

import java.util.ArrayList;

public class PedidoController {

    private final PedidoModel model;

    public PedidoController() {
        this(new PedidoModel());
    }

    public PedidoController(PedidoModel model) {
        this.model = model;
    }

    public boolean inserir(PedidoBean pedido) {
        return model.inserir(pedido);
    }

    public ArrayList<PedidoBean> listar() {
        return model.listar();
    }

    public boolean remover(int id) {
        return model.remover(id);
    }

    public void listarPedidosComProdutos() {
        model.listarPedidosComProdutos();
    }

    public void clientesAcimaDaMedia() {
        model.clientesAcimaDaMedia();
    }

    public void listarComandasComCliente() {
        model.listarComandasComCliente();
    }

    public void listarComandasDetalhado() {
        model.listarComandasDetalhado();
    }

    public double buscarValorComanda(int idPedido) {
        return model.buscarValorComanda(idPedido);
    }

    public void listarPedidosParaSelecao() {
        model.listarPedidosParaSelecao();
    }
}
