package sistemabiblioteca.repository;

import sistemabiblioteca.model.Livro;

import java.sql.SQLException;
import java.util.List;

/** Contrato de persistência de livros. */
public interface LivroRepository {

    Livro cadastrar(Livro livro) throws SQLException;

    Livro buscarPorId(Long id) throws SQLException;

    Livro buscarPorIsbn(String isbn) throws SQLException;

    List<Livro> listarTodos() throws SQLException;

    List<Livro> listarDisponiveis() throws SQLException;

    void atualizar(Livro livro) throws SQLException;
}
