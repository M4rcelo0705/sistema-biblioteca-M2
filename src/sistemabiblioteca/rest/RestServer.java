package sistemabiblioteca.rest;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Servidor HTTP da API (com.sun.net.httpserver, sem dependências).
 *
 * Todas as rotas /api/{recurso} exigem a chave de API; apenas
 * /api/saude é pública (verificação de disponibilidade).
 */
public class RestServer {

    private static final int THREADS = 8;

    private final HttpServer servidor;
    private final ExecutorService executor;

    public RestServer(int porta, String chaveApi, List<Recurso> recursos)
            throws IOException {

        ApiKeyFilter filtro = new ApiKeyFilter(chaveApi);

        this.servidor = HttpServer.create(
                new InetSocketAddress(porta), 0
        );
        this.executor = Executors.newFixedThreadPool(THREADS);
        this.servidor.setExecutor(executor);

        registrarSaude();
        registrarRecursos(recursos, filtro);
    }

    public void iniciar() {
        servidor.start();
    }

    public void parar() {
        servidor.stop(0);
        executor.shutdownNow();
    }

    /** Porta efetiva (útil quando se pede a porta 0). */
    public int porta() {
        return servidor.getAddress().getPort();
    }

    private void registrarSaude() {

        servidor.createContext("/api/saude", troca -> {
            try (troca) {
                EnvioJson.enviar(
                        troca,
                        Resposta.ok(Map.of("status", "ok"))
                );
            }
        });
    }

    private void registrarRecursos(
            List<Recurso> recursos, ApiKeyFilter filtro) {

        for (Recurso recurso : recursos) {
            servidor
                    .createContext(
                            "/api/" + recurso.caminho(),
                            new RecursoHandler(recurso)
                    )
                    .getFilters()
                    .add(filtro);
        }
    }
}
