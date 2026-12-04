package controller;

import bean.ClienteBean;
import model.ClienteModel;

import java.util.ArrayList;

public class ClienteController {

    private final ClienteModel model;

    public ClienteController() {
        this(new ClienteModel());
    }

    public ClienteController(ClienteModel model) {
        this.model = model;
    }

    public boolean inserir(ClienteBean cliente) {
        return model.inserir(cliente);
    }

    public ArrayList<ClienteBean> listar() {
        return model.listar();
    }

    public boolean remover(int id) {
        return model.remover(id);
    }
}
