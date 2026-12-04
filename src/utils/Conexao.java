package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexões com o PostgreSQL.
 *
 * Os valores padrão podem ser sobrescritos por variáveis de ambiente
 * (CAFE_DB_URL, CAFE_DB_USER, CAFE_DB_PASSWORD).
 *
 * Para testes, use {@link #setFornecedor(Fornecedor)} para trocar a origem
 * da conexão por uma conexão falsa e {@link #restaurar()} para voltar ao normal.
 */
public class Conexao {

    /** Origem de conexões, substituível em testes. */
    @FunctionalInterface
    public interface Fornecedor {
        Connection obter() throws SQLException;
    }

    private static final String URL_PADRAO = "jdbc:postgresql://localhost:5432/Cafe&Letras";
    private static final String USUARIO_PADRAO = "postgres";
    private static final String SENHA_PADRAO = "postgres";

    private static final Fornecedor FORNECEDOR_PADRAO = () -> DriverManager.getConnection(
            valor("CAFE_DB_URL", URL_PADRAO),
            valor("CAFE_DB_USER", USUARIO_PADRAO),
            valor("CAFE_DB_PASSWORD", SENHA_PADRAO));

    private static Fornecedor fornecedor = FORNECEDOR_PADRAO;

    private static String valor(String variavel, String padrao) {
        String v = System.getenv(variavel);
        return (v == null || v.isEmpty()) ? padrao : v;
    }

    /**
     * Abre uma nova conexão. Quem chama é responsável por fechá-la
     * (use try-with-resources).
     *
     * @throws SQLException se não for possível conectar
     */
    public static Connection conectar() throws SQLException {
        Connection con = fornecedor.obter();
        if (con == null) {
            throw new SQLException("Não foi possível obter conexão com o banco de dados.");
        }
        return con;
    }

    /** Troca a origem das conexões (uso em testes). */
    public static void setFornecedor(Fornecedor novo) {
        fornecedor = (novo == null) ? FORNECEDOR_PADRAO : novo;
    }

    /** Volta a usar o PostgreSQL real. */
    public static void restaurar() {
        fornecedor = FORNECEDOR_PADRAO;
    }
}
