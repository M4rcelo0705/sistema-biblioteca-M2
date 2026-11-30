package sistemabiblioteca.rest.recurso;

import sistemabiblioteca.control.EmprestimoController;
import sistemabiblioteca.model.Emprestimo;
import sistemabiblioteca.model.Livro;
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
 * /api/emprestimos
 *
 * GET /?usuarioId=... | GET /{id} | POST | POST /{id}/devolucao.
 * A devolução é uma ação sobre o empréstimo, por isso é um sub-recurso.
 */
public class EmprestimoRecurso implements Recurso {

    private static final String NAO_ENCONTRADO =
            "Empréstimo não encontrado.";

    private final EmprestimoController controller;
    private final Roteador rotas;

    public EmprestimoRecurso(EmprestimoController controller) {

        this.controller = controller;
        this.rotas = new Roteador()
                .rota("GET", "", this::listar)
                .rota("GET", "/{id}", this::buscar)
                .rota("POST", "", this::criar)
                .rota("POST", "/{id}/devolucao", this::devolver);
    }

    @Override
    public String caminho() {
        return "emprestimos";
    }

    @Override
    public Roteador rotas() {
        return rotas;
    }

    private Resposta listar(Requisicao requisicao) throws SQLException {

        Long usuarioId = requisicao.parametroLongo("usuarioId");

        List<Emprestimo> encontrados = usuarioId == null
                ? controller.listarTodos()
                : controller.listarPorUsuario(usuarioId);

        return Resposta.ok(
                encontrados.stream()
                        .map(EmprestimoRecurso::paraJson)
                        .toList()
        );
    }

    private Resposta buscar(Requisicao requisicao) throws SQLException {

        Emprestimo emprestimo = Encontrado.ou404(
                controller.buscarPorId(requisicao.id()),
                NAO_ENCONTRADO
        );

        return Resposta.ok(paraJson(emprestimo));
    }

    private Resposta criar(Requisicao requisicao) throws SQLException {

        CorpoJson corpo = requisicao.corpo();

        Emprestimo criado = controller.realizarEmprestimo(
                corpo.longo("usuarioId"),
                corpo.longo("livroId"),
                corpo.data("dataPrevistaDevolucao"),
                corpo.texto("observacao")
        );

        Emprestimo completo = controller.buscarPorId(criado.getId());

        return Resposta.criado(
                paraJson(completo), "/api/emprestimos/" + criado.getId()
        );
    }

    private Resposta devolver(Requisicao requisicao)
            throws SQLException {

        Long id = requisicao.id();

        controller.devolverLivro(id);

        return Resposta.ok(paraJson(controller.buscarPorId(id)));
    }

    static Map<String, Object> paraJson(Emprestimo emprestimo) {

        return Objeto.novo()
                .com("id", emprestimo.getId())
                .com("dataEmprestimo", emprestimo.getDataEmprestimo())
                .com("dataPrevistaDevolucao",
                        emprestimo.getDataPrevistaDevolucao())
                .com("dataDevolucao", emprestimo.getDataDevolucao())
                .com("status", emprestimo.getStatus())
                .com("observacao", emprestimo.getObservacao())
                .com("usuario", resumo(emprestimo.getUsuario()))
                .com("livro", resumo(emprestimo.getLivro()))
                .construir();
    }

    private static Map<String, Object> resumo(Usuario usuario) {

        if (usuario == null) {
            return null;
        }

        return Objeto.novo()
                .com("id", usuario.getId())
                .com("nome", usuario.getNome())
                .com("status", usuario.getStatus())
                .construir();
    }

    private static Map<String, Object> resumo(Livro livro) {

        if (livro == null) {
            return null;
        }

        return Objeto.novo()
                .com("id", livro.getId())
                .com("titulo", livro.getTitulo())
                .com("isbn", livro.getIsbn())
                .construir();
    }
}
