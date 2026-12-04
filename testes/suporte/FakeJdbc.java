package suporte;

import utils.Conexao;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * Banco de dados JDBC falso para testar os models sem PostgreSQL.
 *
 * Você registra respostas por trecho de SQL, instala o fake em {@link Conexao}
 * e depois inspeciona o que foi executado (SQL, parâmetros, commits, rollbacks).
 * Também confere se toda conexão, statement e ResultSet aberto foi fechado.
 */
public class FakeJdbc {

    /** Uma execução de SQL registrada. */
    public static class Chamada {
        public final String sql;
        public final Map<Integer, Object> params;

        Chamada(String sql, Map<Integer, Object> params) {
            this.sql = sql;
            this.params = new TreeMap<>(params);
        }

        @Override
        public String toString() {
            return sql + " " + params;
        }
    }

    private static class Resposta {
        List<Map<String, Object>> linhas;
        int atualizadas = 1;
        SQLException erro;
    }

    private static class Regra {
        final String id;
        final Predicate<String> casa;
        final Deque<Resposta> respostas = new ArrayDeque<>();

        Regra(String id, Predicate<String> casa) {
            this.id = id;
            this.casa = casa;
        }
    }

    public final List<Chamada> chamadas = new ArrayList<>();
    public int conexoesAbertas;
    public int conexoesFechadas;
    public int statementsAbertos;
    public int statementsFechados;
    public int resultSetsAbertos;
    public int resultSetsFechados;
    public int commits;
    public int rollbacks;
    public boolean transacaoIniciada;

    private final List<Regra> regras = new ArrayList<>();
    private boolean conexaoIndisponivel;
    private int chaveGerada = 1;

    // ---------------------------------------------------------------- config

    /** Linha de resultado: linha("id", 1, "nome", "Ana"). */
    public static Map<String, Object> linha(Object... paresChaveValor) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < paresChaveValor.length; i += 2) {
            m.put((String) paresChaveValor[i], paresChaveValor[i + 1]);
        }
        return m;
    }

    /**
     * Responde a consultas cujo SQL contém o trecho. Chamadas repetidas com o
     * mesmo trecho viram respostas sequenciais (a última se repete).
     */
    @SafeVarargs
    public final FakeJdbc consulta(String trecho, Map<String, Object>... linhas) {
        Resposta r = new Resposta();
        r.linhas = new ArrayList<>();
        for (Map<String, Object> l : linhas) {
            r.linhas.add(l);
        }
        regra("contem:" + trecho, sql -> sql.contains(trecho)).respostas.add(r);
        return this;
    }

    /** Igual a consulta, mas com um predicado livre sobre o SQL. */
    @SafeVarargs
    public final FakeJdbc consultaSe(String id, Predicate<String> casa, Map<String, Object>... linhas) {
        Resposta r = new Resposta();
        r.linhas = new ArrayList<>();
        for (Map<String, Object> l : linhas) {
            r.linhas.add(l);
        }
        regra("pred:" + id, casa).respostas.add(r);
        return this;
    }

    /** Define quantas linhas um INSERT/UPDATE/DELETE com esse trecho afeta. */
    public FakeJdbc atualiza(String trecho, int linhasAfetadas) {
        Resposta r = new Resposta();
        r.atualizadas = linhasAfetadas;
        regra("contem:" + trecho, sql -> sql.contains(trecho)).respostas.add(r);
        return this;
    }

    /** Faz o SQL que contém o trecho lançar SQLException. */
    public FakeJdbc falharEm(String trecho, String mensagem) {
        Resposta r = new Resposta();
        r.erro = new SQLException(mensagem);
        regra("contem:" + trecho, sql -> sql.contains(trecho)).respostas.add(r);
        return this;
    }

    /** Faz toda tentativa de conectar lançar SQLException. */
    public FakeJdbc semConexao() {
        conexaoIndisponivel = true;
        return this;
    }

    /** Chave devolvida por getGeneratedKeys(). */
    public FakeJdbc chaveGerada(int chave) {
        this.chaveGerada = chave;
        return this;
    }

    private Regra regra(String id, Predicate<String> casa) {
        for (Regra r : regras) {
            if (r.id.equals(id)) {
                return r;
            }
        }
        Regra nova = new Regra(id, casa);
        regras.add(nova);
        return nova;
    }

    // --------------------------------------------------------------- ciclo

    public void instalar() {
        Conexao.setFornecedor(this::novaConexao);
    }

    public void desinstalar() {
        Conexao.restaurar();
    }

    /** Falha se algo aberto não foi fechado (vazamento de recurso JDBC). */
    public void verificarSemVazamentos() {
        if (conexoesAbertas != conexoesFechadas
                || statementsAbertos != statementsFechados
                || resultSetsAbertos != resultSetsFechados) {
            throw new AssertionError(
                "Recursos JDBC não fechados: conexões " + conexoesFechadas + "/" + conexoesAbertas
                + ", statements " + statementsFechados + "/" + statementsAbertos
                + ", resultsets " + resultSetsFechados + "/" + resultSetsAbertos);
        }
    }

    // ------------------------------------------------------------ inspeção

    /** Quantas execuções tiveram SQL contendo o trecho. */
    public int contar(String trecho) {
        int n = 0;
        for (Chamada c : chamadas) {
            if (c.sql.contains(trecho)) {
                n++;
            }
        }
        return n;
    }

    /** Primeira execução cujo SQL contém o trecho (ou null). */
    public Chamada primeira(String trecho) {
        for (Chamada c : chamadas) {
            if (c.sql.contains(trecho)) {
                return c;
            }
        }
        return null;
    }

    /** SQLs executados, na ordem. */
    public List<String> sqls() {
        List<String> l = new ArrayList<>();
        for (Chamada c : chamadas) {
            l.add(c.sql);
        }
        return l;
    }

    // ------------------------------------------------------------- JDBC

    public Connection novaConexao() throws SQLException {

        if (conexaoIndisponivel) {
            throw new SQLException("Conexão recusada (fake)");
        }

        conexoesAbertas++;
        final boolean[] fechada = {false};

        return (Connection) Proxy.newProxyInstance(
            getClass().getClassLoader(),
            new Class<?>[]{Connection.class},
            (proxy, m, args) -> {
                switch (m.getName()) {
                    case "prepareStatement":
                        return novoStatement((String) args[0]);
                    case "setAutoCommit":
                        if (!((Boolean) args[0])) {
                            transacaoIniciada = true;
                        }
                        return null;
                    case "getAutoCommit":
                        return !transacaoIniciada;
                    case "commit":
                        commits++;
                        return null;
                    case "rollback":
                        rollbacks++;
                        return null;
                    case "close":
                        if (!fechada[0]) {
                            fechada[0] = true;
                            conexoesFechadas++;
                        }
                        return null;
                    case "isClosed":
                        return fechada[0];
                    default:
                        return objeto(proxy, m.getName(), args, "Connection");
                }
            });
    }

    private PreparedStatement novoStatement(String sql) {

        statementsAbertos++;
        final boolean[] fechado = {false};
        final Map<Integer, Object> params = new TreeMap<>();

        return (PreparedStatement) Proxy.newProxyInstance(
            getClass().getClassLoader(),
            new Class<?>[]{PreparedStatement.class},
            (proxy, m, args) -> {
                switch (m.getName()) {
                    case "setInt":
                    case "setLong":
                    case "setDouble":
                    case "setString":
                    case "setDate":
                    case "setObject":
                    case "setBoolean":
                        params.put((Integer) args[0], args[1]);
                        return null;
                    case "setNull":
                        params.put((Integer) args[0], null);
                        return null;
                    case "executeQuery": {
                        Resposta r = proxima(sql);
                        chamadas.add(new Chamada(sql, params));
                        if (r != null && r.erro != null) {
                            throw r.erro;
                        }
                        List<Map<String, Object>> linhas = (r != null && r.linhas != null)
                            ? r.linhas : Collections.<Map<String, Object>>emptyList();
                        return novoResultSet(linhas);
                    }
                    case "executeUpdate":
                    case "execute": {
                        Resposta r = proxima(sql);
                        chamadas.add(new Chamada(sql, params));
                        if (r != null && r.erro != null) {
                            throw r.erro;
                        }
                        int n = (r != null && r.linhas == null) ? r.atualizadas : 1;
                        return m.getName().equals("execute") ? (Object) Boolean.FALSE : (Object) n;
                    }
                    case "getGeneratedKeys":
                        return novoResultSet(Collections.singletonList(linha("id", chaveGerada)));
                    case "close":
                        if (!fechado[0]) {
                            fechado[0] = true;
                            statementsFechados++;
                        }
                        return null;
                    case "isClosed":
                        return fechado[0];
                    default:
                        return objeto(proxy, m.getName(), args, "PreparedStatement");
                }
            });
    }

    private Resposta proxima(String sql) {
        for (Regra regra : regras) {
            if (regra.casa.test(sql)) {
                return regra.respostas.size() > 1
                    ? regra.respostas.poll()
                    : regra.respostas.peek();
            }
        }
        return null;
    }

    private ResultSet novoResultSet(List<Map<String, Object>> linhas) {

        resultSetsAbertos++;
        final boolean[] fechado = {false};
        final int[] posicao = {-1};

        return (ResultSet) Proxy.newProxyInstance(
            getClass().getClassLoader(),
            new Class<?>[]{ResultSet.class},
            (proxy, m, args) -> {
                switch (m.getName()) {
                    case "next":
                        posicao[0]++;
                        return posicao[0] < linhas.size();
                    case "close":
                        if (!fechado[0]) {
                            fechado[0] = true;
                            resultSetsFechados++;
                        }
                        return null;
                    case "isClosed":
                        return fechado[0];
                    case "wasNull":
                        return false;
                    case "getInt":
                        return numero(linhas, posicao[0], args[0]).intValue();
                    case "getLong":
                        return numero(linhas, posicao[0], args[0]).longValue();
                    case "getDouble":
                        return numero(linhas, posicao[0], args[0]).doubleValue();
                    case "getString": {
                        Object v = valor(linhas, posicao[0], args[0]);
                        return v == null ? null : v.toString();
                    }
                    case "getDate":
                    case "getObject":
                        return valor(linhas, posicao[0], args[0]);
                    default:
                        return objeto(proxy, m.getName(), args, "ResultSet");
                }
            });
    }

    private static Object valor(List<Map<String, Object>> linhas, int pos, Object coluna) throws SQLException {

        if (pos < 0 || pos >= linhas.size()) {
            throw new SQLException("ResultSet fora de uma linha válida");
        }

        Map<String, Object> linha = linhas.get(pos);

        if (coluna instanceof Integer) {
            List<String> chaves = new ArrayList<>(linha.keySet());
            int idx = (Integer) coluna - 1;
            if (idx < 0 || idx >= chaves.size()) {
                throw new SQLException("Índice de coluna inexistente: " + coluna);
            }
            return linha.get(chaves.get(idx));
        }

        for (Map.Entry<String, Object> e : linha.entrySet()) {
            if (e.getKey().equalsIgnoreCase((String) coluna)) {
                return e.getValue();
            }
        }

        throw new SQLException("Coluna inexistente no resultado: " + coluna);
    }

    private static Number numero(List<Map<String, Object>> linhas, int pos, Object coluna) throws SQLException {

        Object v = valor(linhas, pos, coluna);
        return v == null ? Integer.valueOf(0) : (Number) v;
    }

    private static Object objeto(Object proxy, String nome, Object[] args, String tipo) {

        switch (nome) {
            case "toString":
                return "Fake" + tipo;
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            default:
                throw new UnsupportedOperationException(tipo + "." + nome + " não é suportado pelo FakeJdbc");
        }
    }
}
