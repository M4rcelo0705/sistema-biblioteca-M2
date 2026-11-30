package sistemabiblioteca.rest;

/** Corpo da requisição acima do limite permitido (HTTP 413). */
public class CorpoGrandeException extends RuntimeException {

    public CorpoGrandeException(String mensagem) {
        super(mensagem);
    }
}
