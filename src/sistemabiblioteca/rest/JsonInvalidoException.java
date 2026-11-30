package sistemabiblioteca.rest;

/** JSON malformado ou com campo de tipo errado (HTTP 400). */
public class JsonInvalidoException extends IllegalArgumentException {

    public JsonInvalidoException(String mensagem) {
        super(mensagem);
    }
}
