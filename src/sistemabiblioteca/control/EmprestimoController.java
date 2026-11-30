package sistemabiblioteca.control;

import sistemabiblioteca.builder.EmprestimoBuilder;
import sistemabiblioteca.dao.EmprestimoDAO;
import sistemabiblioteca.model.Emprestimo;
import sistemabiblioteca.repository.EmprestimoRepository;
import sistemabiblioteca.util.Validacao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class EmprestimoController {

    private final EmprestimoRepository repositorio;

    public EmprestimoController() {
        this(new EmprestimoDAO());
    }

    public EmprestimoController(EmprestimoRepository repositorio) {
        Validacao.exigirNaoNulo(
                repositorio,
                "O repositório de empréstimos é obrigatório."
        );
        this.repositorio = repositorio;
    }

    public Emprestimo realizarEmprestimo(
            Long usuarioId,
            Long livroId,
            LocalDate dataPrevistaDevolucao,
            String observacao) throws SQLException {

        validarPedido(usuarioId, livroId, dataPrevistaDevolucao);

        Emprestimo emprestimo = new EmprestimoBuilder()
                .comUsuarioId(usuarioId)
                .comLivroId(livroId)
                .comDataEmprestimo(LocalDate.now())
                .comDataPrevistaDevolucao(dataPrevistaDevolucao)
                .comStatus("ATIVO")
                .comObservacao(observacao)
                .construir();

        return repositorio.realizar(emprestimo);
    }

    public void devolverLivro(Long emprestimoId) throws SQLException {

        Validacao.exigirIdValido(
                emprestimoId, "O ID do empréstimo é inválido."
        );

        repositorio.devolver(emprestimoId);
    }

    public Emprestimo buscarPorId(Long id) throws SQLException {

        Validacao.exigirIdValido(
                id, "O ID do empréstimo é inválido."
        );

        return repositorio.buscarPorId(id);
    }

    public List<Emprestimo> listarTodos() throws SQLException {

        repositorio.atualizarBloqueios();

        return repositorio.listarTodos();
    }

    public List<Emprestimo> listarPorUsuario(Long usuarioId)
            throws SQLException {

        Validacao.exigirIdValido(
                usuarioId, "O ID do usuário é inválido."
        );

        repositorio.atualizarBloqueios();

        return repositorio.listarPorUsuario(usuarioId);
    }

    public void atualizarBloqueios() throws SQLException {
        repositorio.atualizarBloqueios();
    }

    private void validarPedido(
            Long usuarioId,
            Long livroId,
            LocalDate dataPrevistaDevolucao) {

        Validacao.exigirIdValido(
                usuarioId, "O ID do usuário é inválido."
        );
        Validacao.exigirIdValido(
                livroId, "O ID do livro é inválido."
        );
        Validacao.exigirNaoNulo(
                dataPrevistaDevolucao,
                "Informe a data prevista de devolução."
        );
        Validacao.exigir(
                !dataPrevistaDevolucao.isBefore(LocalDate.now()),
                "A data prevista não pode estar no passado."
        );
    }
}
