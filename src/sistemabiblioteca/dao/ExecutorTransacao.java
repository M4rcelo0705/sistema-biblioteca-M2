package sistemabiblioteca.dao;

import sistemabiblioteca.util.Conexao;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Responsável apenas por abrir, confirmar, desfazer e fechar transações.
 *
 * Tira essa preocupação técnica dos DAOs (Single Responsibility).
 */
public class ExecutorTransacao {

    @FunctionalInterface
    public interface Operacao<T> {

        T executar(Connection conexao) throws SQLException;
    }

    public <T> T executar(Operacao<T> operacao) throws SQLException {

        Connection conexao = Conexao.conectar();

        try {
            conexao.setAutoCommit(false);

            T resultado = operacao.executar(conexao);

            conexao.commit();

            return resultado;

        } catch (SQLException | RuntimeException erro) {
            desfazer(conexao, erro);
            throw erro;

        } finally {
            fechar(conexao);
        }
    }

    private void desfazer(Connection conexao, Exception erro) {
        try {
            conexao.rollback();
        } catch (SQLException erroRollback) {
            erro.addSuppressed(erroRollback);
        }
    }

    private void fechar(Connection conexao) {
        try {
            conexao.setAutoCommit(true);
            conexao.close();
        } catch (SQLException erroFechamento) {
            // A operação principal já foi finalizada.
        }
    }
}
