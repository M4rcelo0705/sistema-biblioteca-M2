package sistemabiblioteca.rest;

import java.util.List;
import java.util.Map;

/**
 * Requisição já interpretada: método, caminho, query string, variáveis
 * de rota (como {id}) e corpo JSON.
 */
public record Requisicao(
        String metodo,
        List<String> segmentos,
        Map<String, String> consulta,
        Map<String, String> variaveis,
        CorpoJson corpo) {

    public Requisicao comVariaveis(Map<String, String> novas) {
        return new Requisicao(metodo, segmentos, consulta, novas, corpo);
    }

    /** Variável de rota {id}, convertida para número. */
    public Long id() {

        String texto = variaveis.get("id");

        try {
            return Long.valueOf(texto);
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException(
                    "O identificador deve ser um número inteiro."
            );
        }
    }

    /** Parâmetro da query string, ou null se ausente. */
    public String parametro(String nome) {
        return consulta.get(nome);
    }

    public Long parametroLongo(String nome) {

        String texto = consulta.get(nome);

        if (texto == null) {
            return null;
        }

        try {
            return Long.valueOf(texto);
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException(
                    "O parâmetro '" + nome + "' deve ser numérico."
            );
        }
    }
}
