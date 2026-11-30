package sistemabiblioteca.rest;

/** Content-Type diferente de application/json (HTTP 415). */
public class MidiaNaoSuportadaException extends RuntimeException {

    public MidiaNaoSuportadaException(String mensagem) {
        super(mensagem);
    }
}
