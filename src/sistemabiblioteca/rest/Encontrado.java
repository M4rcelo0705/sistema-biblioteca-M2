package sistemabiblioteca.rest;

import sistemabiblioteca.excecao.NaoEncontradoException;

/** Converte "null" de busca em HTTP 404. */
public final class Encontrado {

    private Encontrado() {
    }

    public static <T> T ou404(T valor, String mensagem) {

        if (valor == null) {
            throw new NaoEncontradoException(mensagem);
        }

        return valor;
    }
}
