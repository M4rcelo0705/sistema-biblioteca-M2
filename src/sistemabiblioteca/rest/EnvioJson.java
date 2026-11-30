package sistemabiblioteca.rest;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Escreve uma Resposta no HttpExchange como JSON UTF-8. */
final class EnvioJson {

    private EnvioJson() {
    }

    static void enviar(HttpExchange troca, Resposta resposta)
            throws IOException {

        for (Map.Entry<String, String> cabecalho
                : resposta.cabecalhos().entrySet()) {
            troca.getResponseHeaders().set(
                    cabecalho.getKey(), cabecalho.getValue()
            );
        }

        if (resposta.corpo() == null) {
            troca.sendResponseHeaders(resposta.status(), -1);
            return;
        }

        byte[] bytes = JsonCodec.escrever(resposta.corpo())
                .getBytes(StandardCharsets.UTF_8);

        troca.getResponseHeaders().set(
                "Content-Type", "application/json; charset=utf-8"
        );
        troca.sendResponseHeaders(resposta.status(), bytes.length);

        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(bytes);
        }
    }
}
