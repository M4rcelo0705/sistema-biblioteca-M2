package sistemabiblioteca.util;

/**
 * Guardas de validação reutilizadas pelos controllers.
 *
 * Evita repetir blocos if/throw idênticos e mantém os métodos curtos.
 */
public final class Validacao {

    private Validacao() {
    }

    public static void exigirTexto(String valor, String mensagem) {
        exigir(valor != null && !valor.isBlank(), mensagem);
    }

    public static void exigirNaoNulo(Object valor, String mensagem) {
        exigir(valor != null, mensagem);
    }

    public static void exigirIdValido(Long id, String mensagem) {
        exigir(id != null && id > 0, mensagem);
    }

    public static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}
