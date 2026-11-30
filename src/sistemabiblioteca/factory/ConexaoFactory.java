package sistemabiblioteca.factory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Factory Method para criação de conexões com o banco de dados.
 *
 * A aplicação depende desta abstração e não diretamente do DriverManager.
 */
public interface ConexaoFactory {

    Connection criarConexao() throws SQLException;
}
