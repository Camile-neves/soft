package bean;
import java.sql.Date;

public class PedidoBean {

    private int idPedido;
    private Date dataPedido;
    private double valorTotal;
    private int idCliente;

    public PedidoBean() {
    }

    public PedidoBean(Date dataPedido, double valorTotal, int idCliente) {
        this.dataPedido = dataPedido;
        this.valorTotal = valorTotal;
        this.idCliente = idCliente;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public Date getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(Date dataPedido) {
        this.dataPedido = dataPedido;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }
}