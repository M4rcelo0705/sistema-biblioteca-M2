package sistemabiblioteca.rest.recurso;

import sistemabiblioteca.control.UsuarioController;
import sistemabiblioteca.model.Usuario;
import sistemabiblioteca.rest.CorpoJson;
import sistemabiblioteca.rest.Encontrado;
import sistemabiblioteca.rest.Objeto;
import sistemabiblioteca.rest.Recurso;
import sistemabiblioteca.rest.Requisicao;
import sistemabiblioteca.rest.Resposta;
import sistemabiblioteca.rest.Roteador;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * /api/usuarios
 *
 * GET / | GET /{id} | POST / | PUT /{id} | PATCH /{id}/status.
 * A senha é aceita na entrada, mas nunca é devolvida.
 */
public class UsuarioRecurso implements Recurso {

    private static final String NAO_ENCONTRADO =
            "Usuário não encontrado.";

    private final UsuarioController controller;
    private final Roteador rotas;

    public UsuarioRecurso(UsuarioController controller) {

        this.controller = controller;
        this.rotas = new Roteador()
                .rota("GET", "", this::listar)
                .rota("GET", "/{id}", this::buscar)
                .rota("POST", "", this::criar)
                .rota("PUT", "/{id}", this::atualizar)
                .rota("PATCH", "/{id}/status", this::alterarStatus);
    }

    @Override
    public String caminho() {
        return "usuarios";
    }

    @Override
    public Roteador rotas() {
        return rotas;
    }

    private Resposta listar(Requisicao requisicao) throws SQLException {

        List<Map<String, Object>> json = controller.listarTodos()
                .stream()
                .map(UsuarioRecurso::paraJson)
                .toList();

        return Resposta.ok(json);
    }

    private Resposta buscar(Requisicao requisicao) throws SQLException {

        Usuario usuario = Encontrado.ou404(
                controller.buscarPorId(requisicao.id()),
                NAO_ENCONTRADO
        );

        return Resposta.ok(paraJson(usuario));
    }

    private Resposta criar(Requisicao requisicao) throws SQLException {

        Usuario usuario = new Usuario();
        aplicar(requisicao.corpo(), usuario);

        Usuario criado = controller.cadastrar(usuario);

        return Resposta.criado(
                paraJson(criado),
                "/api/usuarios/" + criado.getId()
        );
    }

    private Resposta atualizar(Requisicao requisicao)
            throws SQLException {

        Usuario usuario = Encontrado.ou404(
                controller.buscarPorId(requisicao.id()),
                NAO_ENCONTRADO
        );

        aplicar(requisicao.corpo(), usuario);
        controller.atualizar(usuario);

        return Resposta.ok(paraJson(usuario));
    }

    private Resposta alterarStatus(Requisicao requisicao)
            throws SQLException {

        Long id = requisicao.id();

        Encontrado.ou404(controller.buscarPorId(id), NAO_ENCONTRADO);

        controller.alterarStatus(id, requisicao.corpo().texto("status"));

        return Resposta.ok(paraJson(controller.buscarPorId(id)));
    }

    /** Copia para o usuário apenas os campos presentes no corpo. */
    private static void aplicar(CorpoJson corpo, Usuario usuario) {

        copiarTextos(corpo, usuario);

        if (corpo.contem("dataNascimento")) {
            usuario.setDataNascimento(corpo.data("dataNascimento"));
        }
    }

    private static void copiarTextos(CorpoJson corpo, Usuario usuario) {

        if (corpo.contem("nome")) {
            usuario.setNome(corpo.texto("nome"));
        }
        if (corpo.contem("email")) {
            usuario.setEmail(corpo.texto("email"));
        }
        if (corpo.contem("cpf")) {
            usuario.setCpf(corpo.texto("cpf"));
        }
        if (corpo.contem("telefone")) {
            usuario.setTelefone(corpo.texto("telefone"));
        }
        if (corpo.contem("endereco")) {
            usuario.setEndereco(corpo.texto("endereco"));
        }
        if (corpo.contem("senha")) {
            usuario.setSenha(corpo.texto("senha"));
        }
    }

    static Map<String, Object> paraJson(Usuario usuario) {

        return Objeto.novo()
                .com("id", usuario.getId())
                .com("nome", usuario.getNome())
                .com("email", usuario.getEmail())
                .com("cpf", usuario.getCpf())
                .com("telefone", usuario.getTelefone())
                .com("endereco", usuario.getEndereco())
                .com("dataNascimento", usuario.getDataNascimento())
                .com("dataCadastro", usuario.getDataCadastro())
                .com("status", usuario.getStatus())
                .construir();
    }
}
