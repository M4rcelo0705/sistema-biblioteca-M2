/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemabiblioteca.util;

import sistemabiblioteca.factory.ConexaoFactory;
import sistemabiblioteca.factory.PostgreSQLConexaoFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class Conexao {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/biblioteca_db";

    private static final String USUARIO = "postgres";
    private static final String SENHA = "SUA_SENHA_LOCAL";

    private static final ConexaoFactory FACTORY =
            new PostgreSQLConexaoFactory(URL, USUARIO, SENHA);

    public static Connection conectar() throws SQLException {
        return FACTORY.criarConexao();
    }
}
