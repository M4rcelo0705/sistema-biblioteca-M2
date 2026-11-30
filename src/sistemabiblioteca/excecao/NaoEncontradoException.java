package sistemabiblioteca.excecao;

/**
 * Registro inexistente.
 *
 * Estende IllegalStateException para manter a compatibilidade com o
 * comportamento anterior; a API REST a traduz para HTTP 404.
 */
public class NaoEncontradoException extends IllegalStateException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
