package sistemabiblioteca.rest;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Corpo JSON de uma requisição, com leitura tipada dos campos.
 *
 * Campo ausente ou null devolve null; campo de tipo errado gera
 * JsonInvalidoException (HTTP 400).
 */
public final class CorpoJson {

    private final Map<String, Object> campos;

    private CorpoJson(Map<String, Object> campos) {
        this.campos = campos;
    }

    public static CorpoJson vazio() {
        return new CorpoJson(Map.of());
    }

    @SuppressWarnings("unchecked")
    public static CorpoJson de(String json) {

        if (json == null || json.isBlank()) {
            return vazio();
        }

        Object lido = JsonCodec.ler(json);

        if (!(lido instanceof Map)) {
            throw new JsonInvalidoException(
                    "O corpo deve ser um objeto JSON."
            );
        }

        return new CorpoJson((Map<String, Object>) lido);
    }

    public boolean contem(String chave) {
        return campos.get(chave) != null;
    }

    public String texto(String chave) {

        Object valor = campos.get(chave);

        if (valor == null) {
            return null;
        }

        if (!(valor instanceof String texto)) {
            throw tipoInvalido(chave, "texto");
        }

        return texto;
    }

    public Long longo(String chave) {

        Object valor = campos.get(chave);

        if (valor == null) {
            return null;
        }

        if (!(valor instanceof Long numero)) {
            throw tipoInvalido(chave, "número inteiro");
        }

        return numero;
    }

    public int inteiro(String chave, int padrao) {

        Long valor = longo(chave);

        return valor == null ? padrao : Math.toIntExact(valor);
    }

    public LocalDate data(String chave) {

        String texto = texto(chave);

        if (texto == null) {
            return null;
        }

        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException erro) {
            throw new JsonInvalidoException(
                    "O campo '" + chave
                    + "' deve estar no formato AAAA-MM-DD."
            );
        }
    }

    private JsonInvalidoException tipoInvalido(
            String chave, String esperado) {

        return new JsonInvalidoException(
                "O campo '" + chave + "' deve ser " + esperado + "."
        );
    }
}
