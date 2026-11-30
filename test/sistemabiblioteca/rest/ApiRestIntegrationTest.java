package sistemabiblioteca.rest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import sistemabiblioteca.control.CarteiraBibliotecaController;
import sistemabiblioteca.control.CategoriaController;
import sistemabiblioteca.control.EmprestimoController;
import sistemabiblioteca.control.LivroController;
import sistemabiblioteca.control.UsuarioController;
import sistemabiblioteca.factory.PoliticaEmprestimoFactory;
import sistemabiblioteca.fake.CarteiraRepositorioEmMemoria;
import sistemabiblioteca.fake.CategoriaRepositorioEmMemoria;
import sistemabiblioteca.fake.EmprestimoRepositorioEmMemoria;
import sistemabiblioteca.fake.LivroRepositorioEmMemoria;
import sistemabiblioteca.fake.UsuarioRepositorioEmMemoria;
import sistemabiblioteca.rest.recurso.CarteiraRecurso;
import sistemabiblioteca.rest.recurso.CategoriaRecurso;
import sistemabiblioteca.rest.recurso.EmprestimoRecurso;
import sistemabiblioteca.rest.recurso.LivroRecurso;
import sistemabiblioteca.rest.recurso.UsuarioRecurso;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Sobe o servidor HTTP de verdade (porta livre) sobre repositórios em
 * memória e exercita a API pela rede, sem banco de dados.
 */
public class ApiRestIntegrationTest {

    private static final String CHAVE = "chave-de-teste";

    private RestServer servidor;
    private HttpClient cliente;
    private String base;

    @Before
    public void iniciar() throws Exception {
        UsuarioRepositorioEmMemoria usuarios =
                new UsuarioRepositorioEmMemoria();
        LivroRepositorioEmMemoria livros = new LivroRepositorioEmMemoria();
        CarteiraRepositorioEmMemoria carteiras =
                new CarteiraRepositorioEmMemoria();

        UsuarioController usuarioController =
                new UsuarioController(usuarios);
        CategoriaController categoriaController =
                new CategoriaController(new CategoriaRepositorioEmMemoria());

        servidor = new RestServer(0, CHAVE, List.<Recurso>of(
                new UsuarioRecurso(usuarioController),
                new CategoriaRecurso(categoriaController),
                new LivroRecurso(
                        new LivroController(livros), categoriaController),
                new CarteiraRecurso(
                        new CarteiraBibliotecaController(carteiras),
                        usuarioController),
                new EmprestimoRecurso(new EmprestimoController(
                        new EmprestimoRepositorioEmMemoria(
                                usuarios, livros, carteiras,
                                PoliticaEmprestimoFactory.criarPadrao())))
        ));
        servidor.iniciar();

        cliente = HttpClient.newHttpClient();
        base = "http://localhost:" + servidor.porta();
    }

    @After
    public void encerrar() {
        servidor.parar();
    }

    // -------------------------------------------------------- utilitários

    private HttpResponse<String> chamar(
            String metodo, String caminho, String corpo, String chave,
            String tipo) throws Exception {

        HttpRequest.Builder pedido = HttpRequest.newBuilder(
                URI.create(base + caminho));

        pedido.method(metodo, corpo == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(corpo));

        if (chave != null) {
            pedido.header("X-API-Key", chave);
        }
        if (tipo != null) {
            pedido.header("Content-Type", tipo);
        }

        return cliente.send(
                pedido.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String caminho) throws Exception {
        return chamar("GET", caminho, null, CHAVE, null);
    }

    private HttpResponse<String> enviar(
            String metodo, String caminho, String json) throws Exception {
        return chamar(metodo, caminho, json, CHAVE, "application/json");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> json(HttpResponse<String> resposta) {
        return (Map<String, Object>) JsonCodec.ler(resposta.body());
    }

    private long criarUsuario(String cpf) throws Exception {
        HttpResponse<String> resposta = enviar("POST", "/api/usuarios",
                "{\"nome\":\"Ana\",\"email\":\"ana@x.com\",\"cpf\":\""
                + cpf + "\",\"senha\":\"senha123\"}");
        assertEquals(201, resposta.statusCode());
        return (Long) json(resposta).get("id");
    }

    private long criarLivro(int total) throws Exception {
        HttpResponse<String> categoria = enviar("POST", "/api/categorias",
                "{\"nome\":\"Ficção\",\"codigo\":\"FIC\"}");
        long categoriaId = (Long) json(categoria).get("id");

        HttpResponse<String> livro = enviar("POST", "/api/livros",
                "{\"titulo\":\"Dom Casmurro\",\"isbn\":\"123\","
                + "\"autor\":\"Machado\",\"anoPublicacao\":1899,"
                + "\"quantidadeTotal\":" + total
                + ",\"categoriaId\":" + categoriaId + "}");
        assertEquals(201, livro.statusCode());
        return (Long) json(livro).get("id");
    }

    private void criarCarteira(long usuarioId) throws Exception {
        HttpResponse<String> resposta = enviar("POST", "/api/carteiras",
                "{\"usuarioId\":" + usuarioId
                + ",\"numero\":\"1\",\"codigoCarteira\":\"C1\"}");
        assertEquals(201, resposta.statusCode());
    }

    private String emprestimoJson(long usuarioId, long livroId, int dias) {
        return "{\"usuarioId\":" + usuarioId + ",\"livroId\":" + livroId
                + ",\"dataPrevistaDevolucao\":\""
                + LocalDate.now().plusDays(dias) + "\"}";
    }

    // ----------------------------------------------------------- segurança

    @Test
    public void semChaveDeApiRetorna401() throws Exception {
        HttpResponse<String> resposta =
                chamar("GET", "/api/usuarios", null, null, null);

        assertEquals(401, resposta.statusCode());
    }

    @Test
    public void chaveErradaRetorna401() throws Exception {
        assertEquals(401, chamar(
                "GET", "/api/usuarios", null, "errada", null)
                .statusCode());
    }

    @Test
    public void endpointDeSaudeEPublico() throws Exception {
        HttpResponse<String> resposta =
                chamar("GET", "/api/saude", null, null, null);

        assertEquals(200, resposta.statusCode());
        assertEquals("ok", json(resposta).get("status"));
    }

    @Test
    public void respostasTrazemCabecalhosDeSeguranca() throws Exception {
        HttpResponse<String> resposta = get("/api/usuarios");

        assertEquals("nosniff", resposta.headers()
                .firstValue("X-Content-Type-Options").orElse(""));
    }

    // ------------------------------------------------------------ usuários

    @Test
    public void criaUsuarioRetorna201LocationESemSenha() throws Exception {
        HttpResponse<String> resposta = enviar("POST", "/api/usuarios",
                "{\"nome\":\"Ana\",\"email\":\"a@x.com\","
                + "\"cpf\":\"111\",\"senha\":\"senha123\"}");

        assertEquals(201, resposta.statusCode());
        assertEquals("application/json; charset=utf-8",
                resposta.headers().firstValue("Content-Type").orElse(""));
        assertTrue(resposta.headers().firstValue("Location")
                .orElse("").startsWith("/api/usuarios/"));
        assertFalse(resposta.body().contains("senha"));
        assertEquals("ATIVO", json(resposta).get("status"));
    }

    @Test
    public void buscaUsuarioExistente() throws Exception {
        long id = criarUsuario("111");

        HttpResponse<String> resposta = get("/api/usuarios/" + id);

        assertEquals(200, resposta.statusCode());
        assertEquals("Ana", json(resposta).get("nome"));
    }

    @Test
    public void usuarioInexistenteRetorna404() throws Exception {
        assertEquals(404, get("/api/usuarios/999").statusCode());
    }

    @Test
    public void idNaoNumericoRetorna400() throws Exception {
        assertEquals(400, get("/api/usuarios/abc").statusCode());
    }

    @Test
    public void cpfDuplicadoRetorna409() throws Exception {
        criarUsuario("111");

        HttpResponse<String> resposta = enviar("POST", "/api/usuarios",
                "{\"nome\":\"B\",\"email\":\"b@x.com\","
                + "\"cpf\":\"111\",\"senha\":\"s\"}");

        assertEquals(409, resposta.statusCode());
    }

    @Test
    public void dadosObrigatoriosAusentesRetornam400() throws Exception {
        HttpResponse<String> resposta =
                enviar("POST", "/api/usuarios", "{\"nome\":\"Ana\"}");

        assertEquals(400, resposta.statusCode());
        assertNotNull(json(resposta).get("erro"));
    }

    @Test
    public void jsonMalformadoRetorna400() throws Exception {
        assertEquals(400,
                enviar("POST", "/api/usuarios", "{nome:").statusCode());
    }

    @Test
    public void contentTypeErradoRetorna415() throws Exception {
        assertEquals(415, chamar("POST", "/api/usuarios",
                "{\"nome\":\"Ana\"}", CHAVE, "text/plain").statusCode());
    }

    @Test
    public void metodoNaoPermitidoRetorna405ComAllow() throws Exception {
        HttpResponse<String> resposta =
                chamar("DELETE", "/api/usuarios", null, CHAVE, null);

        assertEquals(405, resposta.statusCode());
        assertTrue(resposta.headers().firstValue("Allow")
                .orElse("").contains("GET"));
    }

    @Test
    public void atualizaUsuarioMantendoCamposNaoEnviados() throws Exception {
        long id = criarUsuario("111");

        HttpResponse<String> resposta = enviar(
                "PUT", "/api/usuarios/" + id, "{\"nome\":\"Ana Maria\"}");

        assertEquals(200, resposta.statusCode());
        assertEquals("Ana Maria", json(resposta).get("nome"));
        assertEquals("111", json(resposta).get("cpf"));
    }

    @Test
    public void alteraStatusDoUsuario() throws Exception {
        long id = criarUsuario("111");

        HttpResponse<String> resposta = enviar(
                "PATCH", "/api/usuarios/" + id + "/status",
                "{\"status\":\"INATIVO\"}");

        assertEquals(200, resposta.statusCode());
        assertEquals("INATIVO", json(resposta).get("status"));
        assertEquals(400, enviar("PATCH",
                "/api/usuarios/" + id + "/status",
                "{\"status\":\"XYZ\"}").statusCode());
    }

    @Test
    public void listaUsuarios() throws Exception {
        criarUsuario("111");

        HttpResponse<String> resposta = get("/api/usuarios");

        assertEquals(200, resposta.statusCode());
        assertTrue(resposta.body().startsWith("["));
    }

    @Test
    public void caminhoDeRecursoDesconhecidoRetorna404() throws Exception {
        assertEquals(404, get("/api/usuariosfalso").statusCode());
    }

    // ------------------------------------------------- livros e carteiras

    @Test
    public void livroComCategoriaInexistenteRetorna400() throws Exception {
        HttpResponse<String> resposta = enviar("POST", "/api/livros",
                "{\"titulo\":\"X\",\"isbn\":\"1\",\"autor\":\"Y\","
                + "\"categoriaId\":99}");

        assertEquals(400, resposta.statusCode());
    }

    @Test
    public void livroNovoComecaComTodosOsExemplaresDisponiveis()
            throws Exception {
        long id = criarLivro(4);

        assertEquals(Long.valueOf(4),
                json(get("/api/livros/" + id)).get("quantidadeDisponivel"));
    }

    @Test
    public void filtraLivrosPorIsbn() throws Exception {
        criarLivro(1);

        assertTrue(get("/api/livros?isbn=123").body().contains("Dom"));
        assertEquals("[]", get("/api/livros?isbn=000").body());
    }

    @Test
    public void carteiraExigeUsuarioExistente() throws Exception {
        HttpResponse<String> resposta = enviar("POST", "/api/carteiras",
                "{\"usuarioId\":99,\"numero\":\"1\","
                + "\"codigoCarteira\":\"C\"}");

        assertEquals(400, resposta.statusCode());
    }

    @Test
    public void usuarioNaoPodeTerDuasCarteiras() throws Exception {
        long usuarioId = criarUsuario("111");
        criarCarteira(usuarioId);

        HttpResponse<String> resposta = enviar("POST", "/api/carteiras",
                "{\"usuarioId\":" + usuarioId
                + ",\"numero\":\"2\",\"codigoCarteira\":\"C2\"}");

        assertEquals(409, resposta.statusCode());
    }

    // ---------------------------------------------------------- empréstimos

    @Test
    public void fluxoCompletoDeEmprestimoEDevolucao() throws Exception {
        long usuarioId = criarUsuario("111");
        criarCarteira(usuarioId);
        long livroId = criarLivro(1);

        HttpResponse<String> criado = enviar("POST", "/api/emprestimos",
                emprestimoJson(usuarioId, livroId, 7));

        assertEquals(201, criado.statusCode());
        assertEquals("ATIVO", json(criado).get("status"));
        long id = (Long) json(criado).get("id");
        assertEquals("/api/emprestimos/" + id,
                criado.headers().firstValue("Location").orElse(""));
        assertEquals(Long.valueOf(0), json(get("/api/livros/" + livroId))
                .get("quantidadeDisponivel"));

        HttpResponse<String> devolvido = enviar(
                "POST", "/api/emprestimos/" + id + "/devolucao", null);

        assertEquals(200, devolvido.statusCode());
        assertEquals("DEVOLVIDO", json(devolvido).get("status"));
        assertEquals(Long.valueOf(1), json(get("/api/livros/" + livroId))
                .get("quantidadeDisponivel"));
    }

    @Test
    public void livroSemEstoqueRetorna422() throws Exception {
        long usuarioId = criarUsuario("111");
        criarCarteira(usuarioId);
        long livroId = criarLivro(1);
        enviar("POST", "/api/emprestimos",
                emprestimoJson(usuarioId, livroId, 7));

        long outro = criarUsuario("222");
        criarCarteira(outro);

        HttpResponse<String> resposta = enviar("POST", "/api/emprestimos",
                emprestimoJson(outro, livroId, 7));

        assertEquals(422, resposta.statusCode());
    }

    @Test
    public void prazoAcimaDoMaximoRetorna422() throws Exception {
        long usuarioId = criarUsuario("111");
        criarCarteira(usuarioId);
        long livroId = criarLivro(1);

        assertEquals(422, enviar("POST", "/api/emprestimos",
                emprestimoJson(usuarioId, livroId, 45)).statusCode());
    }

    @Test
    public void devolverDuasVezesRetorna422() throws Exception {
        long usuarioId = criarUsuario("111");
        criarCarteira(usuarioId);
        long livroId = criarLivro(1);
        long id = (Long) json(enviar("POST", "/api/emprestimos",
                emprestimoJson(usuarioId, livroId, 7))).get("id");

        enviar("POST", "/api/emprestimos/" + id + "/devolucao", null);

        assertEquals(422, enviar("POST",
                "/api/emprestimos/" + id + "/devolucao", null)
                .statusCode());
    }

    @Test
    public void devolverEmprestimoInexistenteRetorna404() throws Exception {
        assertEquals(404, enviar("POST",
                "/api/emprestimos/999/devolucao", null).statusCode());
    }

    @Test
    public void dataEmFormatoInvalidoRetorna400() throws Exception {
        long usuarioId = criarUsuario("111");
        criarCarteira(usuarioId);
        long livroId = criarLivro(1);

        HttpResponse<String> resposta = enviar("POST", "/api/emprestimos",
                "{\"usuarioId\":" + usuarioId + ",\"livroId\":" + livroId
                + ",\"dataPrevistaDevolucao\":\"amanhã\"}");

        assertEquals(400, resposta.statusCode());
    }

    @Test
    public void listaEmprestimosPorUsuario() throws Exception {
        long usuarioId = criarUsuario("111");
        criarCarteira(usuarioId);
        long livroId = criarLivro(1);
        enviar("POST", "/api/emprestimos",
                emprestimoJson(usuarioId, livroId, 7));

        assertTrue(get("/api/emprestimos?usuarioId=" + usuarioId)
                .body().contains("Dom Casmurro"));
        assertEquals("[]", get("/api/emprestimos?usuarioId=99").body());
    }
}
