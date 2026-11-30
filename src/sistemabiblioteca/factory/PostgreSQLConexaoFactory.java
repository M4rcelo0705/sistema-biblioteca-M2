package sistemabiblioteca.factory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Implementação concreta da fábrica para o PostgreSQL.
 */
public class PostgreSQLConexaoFactory implements ConexaoFactory {

    private final String url;
    private final String usuario;
    private final String senha;

    public PostgreSQLConexaoFactory(
            String url,
            String usuario,
            String senha) {

        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    @Override
    public Connection criarConexao() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }
}
