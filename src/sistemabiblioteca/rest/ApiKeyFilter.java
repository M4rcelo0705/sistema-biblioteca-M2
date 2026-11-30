package sistemabiblioteca.rest;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Exige o cabeçalho X-API-Key e acrescenta cabeçalhos de segurança.
 *
 * A comparação é feita em tempo constante (MessageDigest.isEqual)
 * para não vazar informação por diferença de tempo.
 */
public final class ApiKeyFilter extends Filter {

    static final String CABECALHO = "X-API-Key";

    private final byte[] chaveEsperada;

    public ApiKeyFilter(String chave) {

        if (chave == null || chave.isBlank()) {
            throw new IllegalArgumentException(
                    "A chave da API é obrigatória."
            );
        }

        this.chaveEsperada = chave.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public void doFilter(HttpExchange troca, Chain cadeia)
            throws IOException {

        adicionarCabecalhosDeSeguranca(troca);

        if (!autorizado(troca)) {
            EnvioJson.enviar(
                    troca,
                    Resposta.erro(401, "Chave de API ausente ou inválida.")
            );
            troca.close();
            return;
        }

        cadeia.doFilter(troca);
    }

    private boolean autorizado(HttpExchange troca) {

        String recebida = troca.getRequestHeaders().getFirst(CABECALHO);

        return recebida != null
                && MessageDigest.isEqual(
                        chaveEsperada,
                        recebida.getBytes(StandardCharsets.UTF_8)
                );
    }

    private void adicionarCabecalhosDeSeguranca(HttpExchange troca) {

        troca.getResponseHeaders().set(
                "X-Content-Type-Options", "nosniff"
        );
        troca.getResponseHeaders().set("Cache-Control", "no-store");
    }

    @Override
    public String description() {
        return "Autenticação por chave de API";
    }
}
