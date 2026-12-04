package suporte;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Captura o que um trecho de código imprime em System.out. */
public class Console {

    public static String capturar(Runnable acao) {

        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            acao.run();
        } finally {
            System.setOut(original);
        }

        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }
}
