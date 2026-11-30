package sistemabiblioteca.control;

import sistemabiblioteca.dao.CarteiraBibliotecaDAO;
import sistemabiblioteca.excecao.ConflitoException;
import sistemabiblioteca.model.CarteiraBiblioteca;
import sistemabiblioteca.repository.CarteiraRepository;
import sistemabiblioteca.util.Validacao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class CarteiraBibliotecaController {

    private static final int LIMITE_PADRAO = 3;

    private static final Set<String> STATUS_PERMITIDOS =
            Set.of("ATIVA", "INATIVA", "BLOQUEADA");

    private final CarteiraRepository repositorio;

    public CarteiraBibliotecaController() {
        this(new CarteiraBibliotecaDAO());
    }

    public CarteiraBibliotecaController(CarteiraRepository repositorio) {
        Validacao.exigirNaoNulo(
                repositorio,
                "O repositório de carteiras é obrigatório."
        );
        this.repositorio = repositorio;
    }

    public CarteiraBiblioteca cadastrar(CarteiraBiblioteca carteira)
            throws SQLException {

        validarCarteira(carteira);

        if (repositorio.buscarPorUsuario(
                carteira.getUsuario().getId()) != null) {

            throw new ConflitoException(
                    "Este usuário já possui uma carteira."
            );
        }

        preencherPadroes(carteira);

        return repositorio.cadastrar(carteira);
    }

    public CarteiraBiblioteca buscarPorId(Long id)
            throws SQLException {

        Validacao.exigirIdValido(id, "O ID da carteira é inválido.");

        return repositorio.buscarPorId(id);
    }

    public CarteiraBiblioteca buscarPorUsuario(Long usuarioId)
            throws SQLException {

        Validacao.exigirIdValido(
                usuarioId, "O ID do usuário é inválido."
        );

        return repositorio.buscarPorUsuario(usuarioId);
    }

    public List<CarteiraBiblioteca> listarTodas() throws SQLException {
        return repositorio.listarTodas();
    }

    public void atualizar(CarteiraBiblioteca carteira)
            throws SQLException {

        Validacao.exigir(
                carteira != null && carteira.getId() != null,
                "A carteira precisa possuir um ID."
        );

        validarCarteira(carteira);
        carteira.setDataUltimaAtualizacao(LocalDate.now());

        repositorio.atualizar(carteira);
    }

    public void alterarStatus(Long id, String status)
            throws SQLException {

        Validacao.exigir(
                status != null
                        && STATUS_PERMITIDOS.contains(
                                status.toUpperCase()),
                "Status de carteira inválido."
        );

        repositorio.alterarStatus(id, status.toUpperCase());
    }

    private void preencherPadroes(CarteiraBiblioteca carteira) {

        if (carteira.getDataCriacao() == null) {
            carteira.setDataCriacao(LocalDate.now());
        }

        if (carteira.getStatus() == null
                || carteira.getStatus().isBlank()) {
            carteira.setStatus("ATIVA");
        }

        if (carteira.getLimiteEmprestimos() <= 0) {
            carteira.setLimiteEmprestimos(LIMITE_PADRAO);
        }

        carteira.setQuantidadeEmprestimos(0);
        carteira.setDataUltimaAtualizacao(LocalDate.now());
    }

    private void validarCarteira(CarteiraBiblioteca carteira) {

        Validacao.exigirNaoNulo(
                carteira, "A carteira não pode ser nula."
        );
        Validacao.exigirTexto(
                carteira.getNumero(),
                "O número da carteira é obrigatório."
        );
        Validacao.exigirTexto(
                carteira.getCodigoCarteira(),
                "O código da carteira é obrigatório."
        );
        Validacao.exigir(
                carteira.getUsuario() != null
                        && carteira.getUsuario().getId() != null,
                "A carteira precisa de um usuário."
        );
    }
}
