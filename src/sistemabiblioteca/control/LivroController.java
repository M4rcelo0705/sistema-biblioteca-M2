package sistemabiblioteca.control;

import sistemabiblioteca.dao.LivroDAO;
import sistemabiblioteca.excecao.ConflitoException;
import sistemabiblioteca.model.Livro;
import sistemabiblioteca.repository.LivroRepository;
import sistemabiblioteca.util.Validacao;

import java.sql.SQLException;
import java.time.Year;
import java.util.List;

public class LivroController {

    private final LivroRepository repositorio;

    public LivroController() {
        this(new LivroDAO());
    }

    public LivroController(LivroRepository repositorio) {
        Validacao.exigirNaoNulo(
                repositorio, "O repositório de livros é obrigatório."
        );
        this.repositorio = repositorio;
    }

    public Livro cadastrar(Livro livro) throws SQLException {

        validarLivro(livro);

        if (repositorio.buscarPorIsbn(livro.getIsbn()) != null) {
            throw new ConflitoException(
                    "Já existe um livro cadastrado com esse ISBN."
            );
        }

        return repositorio.cadastrar(livro);
    }

    public Livro buscarPorId(Long id) throws SQLException {

        Validacao.exigirIdValido(id, "O ID do livro é inválido.");

        return repositorio.buscarPorId(id);
    }

    public Livro buscarPorIsbn(String isbn) throws SQLException {

        Validacao.exigirTexto(isbn, "O ISBN deve ser informado.");

        return repositorio.buscarPorIsbn(isbn);
    }

    public List<Livro> listarTodos() throws SQLException {
        return repositorio.listarTodos();
    }

    public List<Livro> listarDisponiveis() throws SQLException {
        return repositorio.listarDisponiveis();
    }

    public void atualizar(Livro livro) throws SQLException {

        Validacao.exigir(
                livro != null && livro.getId() != null,
                "O livro precisa possuir um ID."
        );

        validarLivro(livro);
        repositorio.atualizar(livro);
    }

    private void validarLivro(Livro livro) {

        Validacao.exigirNaoNulo(livro, "O livro não pode ser nulo.");
        Validacao.exigirTexto(
                livro.getTitulo(), "O título é obrigatório."
        );
        Validacao.exigirTexto(
                livro.getIsbn(), "O ISBN é obrigatório."
        );
        Validacao.exigirTexto(
                livro.getAutor(), "O autor é obrigatório."
        );

        validarQuantidades(livro);
        validarCategoria(livro);
    }

    private void validarQuantidades(Livro livro) {

        Validacao.exigir(
                livro.getAnoPublicacao() >= 0
                        && livro.getAnoPublicacao()
                                <= Year.now().getValue(),
                "O ano de publicação é inválido."
        );
        Validacao.exigir(
                livro.getQuantidadeTotal() >= 0,
                "A quantidade total não pode ser negativa."
        );
        Validacao.exigir(
                livro.getQuantidadeDisponivel() >= 0
                        && livro.getQuantidadeDisponivel()
                                <= livro.getQuantidadeTotal(),
                "A quantidade disponível é inválida."
        );
    }

    private void validarCategoria(Livro livro) {

        Validacao.exigir(
                livro.getCategoria() != null
                        && livro.getCategoria().getId() != null,
                "O livro precisa possuir uma categoria."
        );
        Validacao.exigir(
                "ATIVA".equalsIgnoreCase(
                        livro.getCategoria().getStatus()),
                "A categoria do livro precisa estar ativa."
        );
    }
}
