package sistemabiblioteca.rest.recurso;

import sistemabiblioteca.control.CarteiraBibliotecaController;
import sistemabiblioteca.control.UsuarioController;
import sistemabiblioteca.model.CarteiraBiblioteca;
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
 * /api/carteiras
 *
 * GET /?usuarioId=... | GET /{id} | POST | PUT /{id} | PATCH /{id}/status.
 */
public class CarteiraRecurso implements Recurso {

    private static final String NAO_ENCONTRADA =
            "Carteira não encontrada.";

    private final CarteiraBibliotecaController carteiras;
    private final UsuarioController usuarios;
    private final Roteador rotas;

    public CarteiraRecurso(
            CarteiraBibliotecaController carteiras,
            UsuarioController usuarios) {

        this.carteiras = carteiras;
        this.usuarios = usuarios;
        this.rotas = new Roteador()
                .rota("GET", "", this::listar)
                .rota("GET", "/{id}", this::buscar)
                .rota("POST", "", this::criar)
                .rota("PUT", "/{id}", this::atualizar)
                .rota("PATCH", "/{id}/status", this::alterarStatus);
    }

    @Override
    public String caminho() {
        return "carteiras";
    }

    @Override
    public Roteador rotas() {
        return rotas;
    }

    private Resposta listar(Requisicao requisicao) throws SQLException {

        Long usuarioId = requisicao.parametroLongo("usuarioId");

        if (usuarioId != null) {
            return Resposta.ok(porUsuario(usuarioId));
        }

        List<Map<String, Object>> json = carteiras.listarTodas()
                .stream()
                .map(CarteiraRecurso::paraJson)
                .toList();

        return Resposta.ok(json);
    }

    private List<Map<String, Object>> porUsuario(Long usuarioId)
            throws SQLException {

        CarteiraBiblioteca carteira =
                carteiras.buscarPorUsuario(usuarioId);

        return carteira == null
                ? List.of()
                : List.of(paraJson(carteira));
    }

    private Resposta buscar(Requisicao requisicao) throws SQLException {

        CarteiraBiblioteca carteira = Encontrado.ou404(
                carteiras.buscarPorId(requisicao.id()),
                NAO_ENCONTRADA
        );

        return Resposta.ok(paraJson(carteira));
    }

    private Resposta criar(Requisicao requisicao) throws SQLException {

        CorpoJson corpo = requisicao.corpo();

        CarteiraBiblioteca carteira = new CarteiraBiblioteca();
        aplicar(corpo, carteira);
        carteira.setUsuario(buscarUsuario(corpo.longo("usuarioId")));

        CarteiraBiblioteca criada = carteiras.cadastrar(carteira);

        return Resposta.criado(
                paraJson(criada), "/api/carteiras/" + criada.getId()
        );
    }

    private Usuario buscarUsuario(Long usuarioId) throws SQLException {

        if (usuarioId == null) {
            throw new IllegalArgumentException(
                    "Informe o usuarioId da carteira."
            );
        }

        Usuario usuario = usuarios.buscarPorId(usuarioId);

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "O usuário informado não existe."
            );
        }

        return usuario;
    }

    private Resposta atualizar(Requisicao requisicao)
            throws SQLException {

        CarteiraBiblioteca carteira = Encontrado.ou404(
                carteiras.buscarPorId(requisicao.id()),
                NAO_ENCONTRADA
        );

        aplicar(requisicao.corpo(), carteira);
        carteiras.atualizar(carteira);

        return Resposta.ok(paraJson(carteira));
    }

    private Resposta alterarStatus(Requisicao requisicao)
            throws SQLException {

        Long id = requisicao.id();

        Encontrado.ou404(carteiras.buscarPorId(id), NAO_ENCONTRADA);

        carteiras.alterarStatus(id, requisicao.corpo().texto("status"));

        return Resposta.ok(paraJson(carteiras.buscarPorId(id)));
    }

    private static void aplicar(
            CorpoJson corpo, CarteiraBiblioteca carteira) {

        if (corpo.contem("numero")) {
            carteira.setNumero(corpo.texto("numero"));
        }
        if (corpo.contem("codigoCarteira")) {
            carteira.setCodigoCarteira(corpo.texto("codigoCarteira"));
        }
        if (corpo.contem("observacao")) {
            carteira.setObservacao(corpo.texto("observacao"));
        }
        if (corpo.contem("limiteEmprestimos")) {
            carteira.setLimiteEmprestimos(
                    corpo.inteiro("limiteEmprestimos", 0)
            );
        }
    }

    static Map<String, Object> paraJson(CarteiraBiblioteca carteira) {

        return Objeto.novo()
                .com("id", carteira.getId())
                .com("numero", carteira.getNumero())
                .com("codigoCarteira", carteira.getCodigoCarteira())
                .com("dataCriacao", carteira.getDataCriacao())
                .com("status", carteira.getStatus())
                .com("limiteEmprestimos", carteira.getLimiteEmprestimos())
                .com("quantidadeEmprestimos",
                        carteira.getQuantidadeEmprestimos())
                .com("dataUltimaAtualizacao",
                        carteira.getDataUltimaAtualizacao())
                .com("observacao", carteira.getObservacao())
                .com("usuario", resumo(carteira.getUsuario()))
                .construir();
    }

    private static Map<String, Object> resumo(Usuario usuario) {

        if (usuario == null) {
            return null;
        }

        return Objeto.novo()
                .com("id", usuario.getId())
                .com("nome", usuario.getNome())
                .com("email", usuario.getEmail())
                .com("status", usuario.getStatus())
                .construir();
    }
}
