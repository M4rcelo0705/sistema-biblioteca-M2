package sistemabiblioteca.rest;

/** Um recurso REST (ex.: usuarios) com suas rotas. */
public interface Recurso {

    /** Nome no caminho: "usuarios" vira /api/usuarios. */
    String caminho();

    Roteador rotas();
}
