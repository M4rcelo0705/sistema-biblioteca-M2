package sistemabiblioteca.control;

import sistemabiblioteca.dao.CategoriaDAO;
import sistemabiblioteca.excecao.ConflitoException;
import sistemabiblioteca.model.Categoria;
import sistemabiblioteca.repository.CategoriaRepository;
import sistemabiblioteca.util.Validacao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class CategoriaController {

    private static final Set<String> STATUS_PERMITIDOS =
            Set.of("ATIVA", "INATIVA");

    private final CategoriaRepository repositorio;

    public CategoriaController() {
        this(new CategoriaDAO());
    }

    public CategoriaController(CategoriaRepository repositorio) {
        Validacao.exigirNaoNulo(
                repositorio,
                "O repositório de categorias é obrigatório."
        );
        this.repositorio = repositorio;
    }

    public Categoria cadastrar(Categoria categoria)
            throws SQLException {

        validarCategoria(categoria);

        if (repositorio.buscarPorNome(categoria.getNome()) != null) {
            throw new ConflitoException(
                    "Já existe uma categoria com esse nome."
            );
        }

        if (repositorio.buscarPorCodigo(categoria.getCodigo()) != null) {
            throw new ConflitoException(
                    "Já existe uma categoria com esse código."
            );
        }

        preencherPadroes(categoria);

        return repositorio.cadastrar(categoria);
    }

    public Categoria buscarPorId(Long id) throws SQLException {

        Validacao.exigirIdValido(
                id, "O ID da categoria é inválido."
        );

        return repositorio.buscarPorId(id);
    }

    public List<Categoria> listarTodas() throws SQLException {
        return repositorio.listarTodas();
    }

    public void atualizar(Categoria categoria) throws SQLException {

        Validacao.exigir(
                categoria != null && categoria.getId() != null,
                "A categoria precisa possuir um ID."
        );

        validarCategoria(categoria);
        repositorio.atualizar(categoria);
    }

    public void alterarStatus(Long id, String status)
            throws SQLException {

        Validacao.exigir(
                status != null
                        && STATUS_PERMITIDOS.contains(
                                status.toUpperCase()),
                "Status de categoria inválido."
        );

        repositorio.alterarStatus(id, status.toUpperCase());
    }

    private void preencherPadroes(Categoria categoria) {

        if (categoria.getDataCadastro() == null) {
            categoria.setDataCadastro(LocalDate.now());
        }

        if (categoria.getStatus() == null
                || categoria.getStatus().isBlank()) {
            categoria.setStatus("ATIVA");
        }
    }

    private void validarCategoria(Categoria categoria) {

        Validacao.exigirNaoNulo(
                categoria, "A categoria não pode ser nula."
        );
        Validacao.exigirTexto(
                categoria.getNome(),
                "O nome da categoria é obrigatório."
        );
        Validacao.exigirTexto(
                categoria.getCodigo(),
                "O código da categoria é obrigatório."
        );
    }
}
