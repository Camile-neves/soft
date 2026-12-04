package bean;

public class AutorBean {

    private int idAutor;
    private String nome;

    public AutorBean() {

    }

    public AutorBean(String nome) {

        this.nome = nome;
    }

    public int getIdAutor() {
        return idAutor;
    }

    public void setIdAutor(int idAutor) {
        this.idAutor = idAutor;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}