package sistemabiblioteca.repository;

import sistemabiblioteca.model.Categoria;

import java.sql.SQLException;
import java.util.List;

/** Contrato de persistência de categorias. */
public interface CategoriaRepository {

    Categoria cadastrar(Categoria categoria) throws SQLException;

    Categoria buscarPorId(Long id) throws SQLException;

    Categoria buscarPorCodigo(String codigo) throws SQLException;

    Categoria buscarPorNome(String nome) throws SQLException;

    List<Categoria> listarTodas() throws SQLException;

    void atualizar(Categoria categoria) throws SQLException;

    void alterarStatus(Long id, String status) throws SQLException;
}
