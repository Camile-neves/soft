package bean;
import java.util.ArrayList;

public class LivroBean {

    private int idLivro;
    private String titulo;
    private double preco;

    private ArrayList<AutorBean> autores;

    public LivroBean() {
        autores = new ArrayList<>();
    }

    public LivroBean(int idLivro, String titulo, double preco) {
        this.idLivro = idLivro;
        this.titulo = titulo;
        this.preco = preco;
        this.autores = new ArrayList<>();
    }

    public int getIdLivro() {
        return idLivro;
    }

    public void setIdLivro(int idLivro) {
        this.idLivro = idLivro;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public ArrayList<AutorBean> getAutores() {
        return autores;
    }

    public void setAutores(ArrayList<AutorBean> autores) {
        this.autores = (autores == null) ? new ArrayList<>() : autores;
    }

    public void adicionarAutor(AutorBean autor) {
        autores.add(autor);
    }

    public void removerAutor(AutorBean autor) {
        autores.remove(autor);
    }

    public String getAutoresTexto() {

        if (autores.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();

        for (AutorBean autor : autores) {

            if (sb.length() > 0) {
                sb.append(", ");
            }

            sb.append(autor.getNome());

        }

        return sb.toString();

    }

    @Override
    public String toString() {

        return "LivroBean{" +
                "idLivro=" + idLivro +
                ", titulo='" + titulo + '\'' +
                ", preco=" + preco +
                ", autores=" + getAutoresTexto() +
                '}';

    }

}