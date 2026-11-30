package sistemabiblioteca.rest;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Adapta um Recurso ao HttpServer: lê a requisição e envia a resposta. */
final class RecursoHandler implements HttpHandler {

    private static final int LIMITE_CORPO_BYTES = 1_048_576;
    private static final Set<String> METODOS_COM_CORPO =
            Set.of("POST", "PUT", "PATCH");

    private final Recurso recurso;
    private final String prefixo;

    RecursoHandler(Recurso recurso) {
        this.recurso = recurso;
        this.prefixo = "/api/" + recurso.caminho();
    }

    @Override
    public void handle(HttpExchange troca) throws IOException {

        try (troca) {
            EnvioJson.enviar(troca, processar(troca));
        }
    }

    private Resposta processar(HttpExchange troca) {

        try {
            String resto = restoDoCaminho(troca.getRequestURI());

            if (!resto.isEmpty() && !resto.startsWith("/")) {
                return Resposta.erro(404, "Recurso não encontrado.");
            }

            return recurso.rotas().despachar(
                    lerRequisicao(troca, resto)
            );

        } catch (Exception erro) {
            return TradutorDeErros.traduzir(erro);
        }
    }

    private String restoDoCaminho(URI uri) {
        return uri.getPath().substring(prefixo.length());
    }

    private Requisicao lerRequisicao(HttpExchange troca, String resto)
            throws IOException {

        String metodo = troca.getRequestMethod();

        return new Requisicao(
                metodo,
                Roteador.dividir(resto),
                lerConsulta(troca.getRequestURI()),
                Map.of(),
                lerCorpo(troca, metodo)
        );
    }

    private CorpoJson lerCorpo(HttpExchange troca, String metodo)
            throws IOException {

        if (!METODOS_COM_CORPO.contains(metodo)) {
            return CorpoJson.vazio();
        }

        String texto = lerTexto(troca.getRequestBody());

        if (texto.isBlank()) {
            return CorpoJson.vazio();
        }

        exigirJson(troca.getRequestHeaders().getFirst("Content-Type"));

        return CorpoJson.de(texto);
    }

    private String lerTexto(InputStream entrada) throws IOException {

        byte[] bytes = entrada.readNBytes(LIMITE_CORPO_BYTES + 1);

        if (bytes.length > LIMITE_CORPO_BYTES) {
            throw new CorpoGrandeException(
                    "O corpo da requisição excede 1 MB."
            );
        }

        return new String(bytes, StandardCharsets.UTF_8);
    }

    private void exigirJson(String tipo) {

        if (tipo == null
                || !tipo.toLowerCase().startsWith("application/json")) {
            throw new MidiaNaoSuportadaException(
                    "Use o Content-Type application/json."
            );
        }
    }

    private Map<String, String> lerConsulta(URI uri) {

        Map<String, String> consulta = new LinkedHashMap<>();
        String bruta = uri.getRawQuery();

        if (bruta == null || bruta.isBlank()) {
            return consulta;
        }

        for (String par : List.of(bruta.split("&"))) {
            registrarParametro(consulta, par);
        }

        return consulta;
    }

    private void registrarParametro(
            Map<String, String> consulta, String par) {

        int igual = par.indexOf('=');
        String nome = igual < 0 ? par : par.substring(0, igual);
        String valor = igual < 0 ? "" : par.substring(igual + 1);

        consulta.put(
                URLDecoder.decode(nome, StandardCharsets.UTF_8),
                URLDecoder.decode(valor, StandardCharsets.UTF_8)
        );
    }
}
