package sistemabiblioteca.excecao;

/**
 * Violação de unicidade (CPF, ISBN, código etc.).
 *
 * Estende IllegalArgumentException para continuar compatível com os
 * códigos que já tratam esse tipo; a API REST a traduz para HTTP 409.
 */
public class ConflitoException extends IllegalArgumentException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
