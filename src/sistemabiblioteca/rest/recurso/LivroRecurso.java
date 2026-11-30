package sistemabiblioteca.rest.recurso;

import sistemabiblioteca.control.CategoriaController;
import sistemabiblioteca.control.LivroController;
import sistemabiblioteca.model.Categoria;
import sistemabiblioteca.model.Livro;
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
 * /api/livros
 *
 * GET /?disponiveis=true | GET /?isbn=... | GET /{id} | POST | PUT /{id}.
 */
public class LivroRecurso implements Recurso {

    private static final String NAO_ENCONTRADO = "Livro não encontrado.";

    private final LivroController livros;
    private final CategoriaController categorias;
    private final Roteador rotas;

    public LivroRecurso(
            LivroController livros,
            CategoriaController categorias) {

        this.livros = livros;
        this.categorias = categorias;
        this.rotas = new Roteador()
                .rota("GET", "", this::listar)
                .rota("GET", "/{id}", this::buscar)
                .rota("POST", "", this::criar)
                .rota("PUT", "/{id}", this::atualizar);
    }

    @Override
    public String caminho() {
        return "livros";
    }

    @Override
    public Roteador rotas() {
        return rotas;
    }

    private Resposta listar(Requisicao requisicao) throws SQLException {

        List<Livro> encontrados = selecionar(requisicao);

        return Resposta.ok(
                encontrados.stream()
                        .map(LivroRecurso::paraJson)
                        .toList()
        );
    }

    private List<Livro> selecionar(Requisicao requisicao)
            throws SQLException {

        String isbn = requisicao.parametro("isbn");

        if (isbn != null) {
            Livro livro = livros.buscarPorIsbn(isbn);
            return livro == null ? List.of() : List.of(livro);
        }

        if ("true".equalsIgnoreCase(
                requisicao.parametro("disponiveis"))) {
            return livros.listarDisponiveis();
        }

        return livros.listarTodos();
    }

    private Resposta buscar(Requisicao requisicao) throws SQLException {

        Livro livro = Encontrado.ou404(
                livros.buscarPorId(requisicao.id()),
                NAO_ENCONTRADO
        );

        return Resposta.ok(paraJson(livro));
    }

    private Resposta criar(Requisicao requisicao) throws SQLException {

        Livro livro = new Livro();
        CorpoJson corpo = requisicao.corpo();

        aplicar(corpo, livro);

        if (!corpo.contem("quantidadeDisponivel")) {
            livro.setQuantidadeDisponivel(livro.getQuantidadeTotal());
        }

        Livro criado = livros.cadastrar(livro);

        return Resposta.criado(
                paraJson(criado), "/api/livros/" + criado.getId()
        );
    }

    private Resposta atualizar(Requisicao requisicao)
            throws SQLException {

        Livro livro = Encontrado.ou404(
                livros.buscarPorId(requisicao.id()),
                NAO_ENCONTRADO
        );

        aplicar(requisicao.corpo(), livro);
        livros.atualizar(livro);

        return Resposta.ok(paraJson(livro));
    }

    private void aplicar(CorpoJson corpo, Livro livro)
            throws SQLException {

        copiarTextos(corpo, livro);
        copiarNumeros(corpo, livro);

        if (corpo.contem("categoriaId")) {
            livro.setCategoria(buscarCategoria(corpo.longo("categoriaId")));
        }
    }

    private Categoria buscarCategoria(Long id) throws SQLException {

        Categoria categoria = categorias.buscarPorId(id);

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "A categoria informada não existe."
            );
        }

        return categoria;
    }

    private static void copiarTextos(CorpoJson corpo, Livro livro) {

        if (corpo.contem("titulo")) {
            livro.setTitulo(corpo.texto("titulo"));
        }
        if (corpo.contem("isbn")) {
            livro.setIsbn(corpo.texto("isbn"));
        }
        if (corpo.contem("autor")) {
            livro.setAutor(corpo.texto("autor"));
        }
        if (corpo.contem("editora")) {
            livro.setEditora(corpo.texto("editora"));
        }
        if (corpo.contem("descricao")) {
            livro.setDescricao(corpo.texto("descricao"));
        }
    }

    private static void copiarNumeros(CorpoJson corpo, Livro livro) {

        if (corpo.contem("anoPublicacao")) {
            livro.setAnoPublicacao(corpo.inteiro("anoPublicacao", 0));
        }
        if (corpo.contem("quantidadeTotal")) {
            livro.setQuantidadeTotal(corpo.inteiro("quantidadeTotal", 0));
        }
        if (corpo.contem("quantidadeDisponivel")) {
            livro.setQuantidadeDisponivel(
                    corpo.inteiro("quantidadeDisponivel", 0)
            );
        }
    }

    static Map<String, Object> paraJson(Livro livro) {

        return Objeto.novo()
                .com("id", livro.getId())
                .com("titulo", livro.getTitulo())
                .com("isbn", livro.getIsbn())
                .com("autor", livro.getAutor())
                .com("editora", livro.getEditora())
                .com("anoPublicacao", livro.getAnoPublicacao())
                .com("quantidadeTotal", livro.getQuantidadeTotal())
                .com("quantidadeDisponivel",
                        livro.getQuantidadeDisponivel())
                .com("descricao", livro.getDescricao())
                .com("categoria", resumo(livro.getCategoria()))
                .construir();
    }

    private static Map<String, Object> resumo(Categoria categoria) {

        if (categoria == null) {
            return null;
        }

        return Objeto.novo()
                .com("id", categoria.getId())
                .com("nome", categoria.getNome())
                .com("codigo", categoria.getCodigo())
                .com("status", categoria.getStatus())
                .construir();
    }
}
