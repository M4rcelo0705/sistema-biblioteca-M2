package sistemabiblioteca.rest;

import java.util.Map;
import java.util.Set;

/** Resposta HTTP: status, corpo (serializado em JSON) e cabeçalhos. */
public record Resposta(
        int status,
        Object corpo,
        Map<String, String> cabecalhos) {

    public static Resposta ok(Object corpo) {
        return new Resposta(200, corpo, Map.of());
    }

    public static Resposta criado(Object corpo, String localizacao) {
        return new Resposta(201, corpo, Map.of("Location", localizacao));
    }

    public static Resposta semConteudo() {
        return new Resposta(204, null, Map.of());
    }

    public static Resposta erro(int status, String mensagem) {
        return new Resposta(
                status,
                Map.of("status", status, "erro", mensagem),
                Map.of()
        );
    }

    public static Resposta metodoNaoPermitido(Set<String> permitidos) {
        return new Resposta(
                405,
                Map.of("status", 405, "erro", "Método não permitido."),
                Map.of("Allow", String.join(", ", permitidos))
        );
    }
}
