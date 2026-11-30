package sistemabiblioteca.rest.recurso;

import sistemabiblioteca.control.CategoriaController;
import sistemabiblioteca.model.Categoria;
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

/** /api/categorias: GET, GET /{id}, POST, PUT /{id}, PATCH /{id}/status. */
public class CategoriaRecurso implements Recurso {

    private static final String NAO_ENCONTRADO =
            "Categoria não encontrada.";

    private final CategoriaController controller;
    private final Roteador rotas;

    public CategoriaRecurso(CategoriaController controller) {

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
        return "categorias";
    }

    @Override
    public Roteador rotas() {
        return rotas;
    }

    private Resposta listar(Requisicao requisicao) throws SQLException {

        List<Map<String, Object>> json = controller.listarTodas()
                .stream()
                .map(CategoriaRecurso::paraJson)
                .toList();

        return Resposta.ok(json);
    }

    private Resposta buscar(Requisicao requisicao) throws SQLException {

        Categoria categoria = Encontrado.ou404(
                controller.buscarPorId(requisicao.id()),
                NAO_ENCONTRADO
        );

        return Resposta.ok(paraJson(categoria));
    }

    private Resposta criar(Requisicao requisicao) throws SQLException {

        Categoria categoria = new Categoria();
        aplicar(requisicao.corpo(), categoria);

        Categoria criada = controller.cadastrar(categoria);

        return Resposta.criado(
                paraJson(criada),
                "/api/categorias/" + criada.getId()
        );
    }

    private Resposta atualizar(Requisicao requisicao)
            throws SQLException {

        Categoria categoria = Encontrado.ou404(
                controller.buscarPorId(requisicao.id()),
                NAO_ENCONTRADO
        );

        aplicar(requisicao.corpo(), categoria);
        controller.atualizar(categoria);

        return Resposta.ok(paraJson(categoria));
    }

    private Resposta alterarStatus(Requisicao requisicao)
            throws SQLException {

        Long id = requisicao.id();

        Encontrado.ou404(controller.buscarPorId(id), NAO_ENCONTRADO);

        controller.alterarStatus(id, requisicao.corpo().texto("status"));

        return Resposta.ok(paraJson(controller.buscarPorId(id)));
    }

    private static void aplicar(CorpoJson corpo, Categoria categoria) {

        if (corpo.contem("nome")) {
            categoria.setNome(corpo.texto("nome"));
        }
        if (corpo.contem("descricao")) {
            categoria.setDescricao(corpo.texto("descricao"));
        }
        if (corpo.contem("codigo")) {
            categoria.setCodigo(corpo.texto("codigo"));
        }
        if (corpo.contem("faixaEtaria")) {
            categoria.setFaixaEtaria(corpo.texto("faixaEtaria"));
        }
        if (corpo.contem("genero")) {
            categoria.setGenero(corpo.texto("genero"));
        }
        if (corpo.contem("observacao")) {
            categoria.setObservacao(corpo.texto("observacao"));
        }
    }

    static Map<String, Object> paraJson(Categoria categoria) {

        return Objeto.novo()
                .com("id", categoria.getId())
                .com("nome", categoria.getNome())
                .com("descricao", categoria.getDescricao())
                .com("codigo", categoria.getCodigo())
                .com("dataCadastro", categoria.getDataCadastro())
                .com("status", categoria.getStatus())
                .com("faixaEtaria", categoria.getFaixaEtaria())
                .com("genero", categoria.getGenero())
                .com("observacao", categoria.getObservacao())
                .construir();
    }
}
