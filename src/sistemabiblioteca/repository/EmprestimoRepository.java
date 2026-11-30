package sistemabiblioteca.repository;

import sistemabiblioteca.model.Emprestimo;

import java.sql.SQLException;
import java.util.List;

/** Contrato de persistência de empréstimos. */
public interface EmprestimoRepository {

    Emprestimo realizar(Emprestimo emprestimo) throws SQLException;

    void devolver(Long emprestimoId) throws SQLException;

    Emprestimo buscarPorId(Long id) throws SQLException;

    List<Emprestimo> listarTodos() throws SQLException;

    List<Emprestimo> listarPorUsuario(Long usuarioId)
            throws SQLException;

    void atualizarBloqueios() throws SQLException;
}
