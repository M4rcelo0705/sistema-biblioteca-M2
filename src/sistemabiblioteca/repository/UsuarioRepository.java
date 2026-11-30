package sistemabiblioteca.repository;

import sistemabiblioteca.model.Usuario;

import java.sql.SQLException;
import java.util.List;

/** Contrato de persistência de usuários (Inversão de Dependência). */
public interface UsuarioRepository {

    Usuario cadastrar(Usuario usuario) throws SQLException;

    Usuario buscarPorId(Long id) throws SQLException;

    Usuario buscarPorCpf(String cpf) throws SQLException;

    List<Usuario> listarTodos() throws SQLException;

    void atualizar(Usuario usuario) throws SQLException;

    void alterarStatus(Long id, String status) throws SQLException;
}
