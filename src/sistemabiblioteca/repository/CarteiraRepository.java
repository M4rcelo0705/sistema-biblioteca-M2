package sistemabiblioteca.repository;

import sistemabiblioteca.model.CarteiraBiblioteca;

import java.sql.SQLException;
import java.util.List;

/** Contrato de persistência de carteiras da biblioteca. */
public interface CarteiraRepository {

    CarteiraBiblioteca cadastrar(CarteiraBiblioteca carteira)
            throws SQLException;

    CarteiraBiblioteca buscarPorId(Long id) throws SQLException;

    CarteiraBiblioteca buscarPorUsuario(Long usuarioId)
            throws SQLException;

    List<CarteiraBiblioteca> listarTodas() throws SQLException;

    void atualizar(CarteiraBiblioteca carteira) throws SQLException;

    void alterarStatus(Long id, String status) throws SQLException;
}
