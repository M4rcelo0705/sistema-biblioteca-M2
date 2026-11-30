package sistemabiblioteca.app;

import sistemabiblioteca.control.CarteiraBibliotecaController;
import sistemabiblioteca.control.CategoriaController;
import sistemabiblioteca.control.EmprestimoController;
import sistemabiblioteca.control.LivroController;
import sistemabiblioteca.control.UsuarioController;
import sistemabiblioteca.rest.Recurso;
import sistemabiblioteca.rest.RestServer;
import sistemabiblioteca.rest.recurso.CarteiraRecurso;
import sistemabiblioteca.rest.recurso.CategoriaRecurso;
import sistemabiblioteca.rest.recurso.EmprestimoRecurso;
import sistemabiblioteca.rest.recurso.LivroRecurso;
import sistemabiblioteca.rest.recurso.UsuarioRecurso;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

/**
 * Inicia a API REST (alternativa à interface Swing do Main).
 *
 * Variáveis de ambiente opcionais:
 *   PORT                  porta HTTP (padrão 8080)
 *   BIBLIOTECA_API_KEY    chave exigida no cabeçalho X-API-Key
 *                         (se ausente, uma chave aleatória é gerada
 *                         e exibida no console)
 */
public class MainApi {

    private static final int PORTA_PADRAO = 8080;

    public static void main(String[] args) throws IOException {

        String chave = obterChave();

        RestServer servidor = new RestServer(
                obterPorta(), chave, montarRecursos()
        );

        servidor.iniciar();

        System.out.println(
                "API no ar: http://localhost:" + servidor.porta()
                + "/api/saude"
        );
        System.out.println("Cabeçalho exigido -> X-API-Key: " + chave);
    }

    /** Composition root: único lugar que escolhe as implementações. */
    private static List<Recurso> montarRecursos() {

        UsuarioController usuarios = new UsuarioController();
        CategoriaController categorias = new CategoriaController();
        LivroController livros = new LivroController();
        CarteiraBibliotecaController carteiras =
                new CarteiraBibliotecaController();
        EmprestimoController emprestimos = new EmprestimoController();

        return List.of(
                new UsuarioRecurso(usuarios),
                new CategoriaRecurso(categorias),
                new LivroRecurso(livros, categorias),
                new CarteiraRecurso(carteiras, usuarios),
                new EmprestimoRecurso(emprestimos)
        );
    }

    private static int obterPorta() {

        String valor = System.getenv("PORT");

        return valor == null || valor.isBlank()
                ? PORTA_PADRAO
                : Integer.parseInt(valor.trim());
    }

    private static String obterChave() {

        String valor = System.getenv("BIBLIOTECA_API_KEY");

        return valor == null || valor.isBlank()
                ? gerarChave()
                : valor.trim();
    }

    private static String gerarChave() {

        byte[] bytes = new byte[24];
        new SecureRandom().nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }
}
