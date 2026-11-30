package sistemabiblioteca.builder;

import sistemabiblioteca.model.Emprestimo;
import sistemabiblioteca.model.Livro;
import sistemabiblioteca.model.Usuario;

import java.time.LocalDate;

/**
 * Builder para construir um empréstimo de forma legível e controlada.
 */
public class EmprestimoBuilder {

    private Long usuarioId;
    private Long livroId;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevistaDevolucao;
    private String status;
    private String observacao;

    public EmprestimoBuilder comUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
        return this;
    }

    public EmprestimoBuilder comLivroId(Long livroId) {
        this.livroId = livroId;
        return this;
    }

    public EmprestimoBuilder comDataEmprestimo(
            LocalDate dataEmprestimo) {

        this.dataEmprestimo = dataEmprestimo;
        return this;
    }

    public EmprestimoBuilder comDataPrevistaDevolucao(
            LocalDate dataPrevistaDevolucao) {

        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
        return this;
    }

    public EmprestimoBuilder comStatus(String status) {
        this.status = status;
        return this;
    }

    public EmprestimoBuilder comObservacao(String observacao) {
        this.observacao = observacao;
        return this;
    }

    public Emprestimo construir() {

        if (usuarioId == null || usuarioId <= 0) {
            throw new IllegalStateException(
                    "Informe um usuário válido para o empréstimo."
            );
        }

        if (livroId == null || livroId <= 0) {
            throw new IllegalStateException(
                    "Informe um livro válido para o empréstimo."
            );
        }

        if (dataEmprestimo == null) {
            throw new IllegalStateException(
                    "Informe a data do empréstimo."
            );
        }

        if (dataPrevistaDevolucao == null) {
            throw new IllegalStateException(
                    "Informe a data prevista de devolução."
            );
        }

        Usuario usuario = new Usuario();
        usuario.setId(usuarioId);

        Livro livro = new Livro();
        livro.setId(livroId);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setUsuario(usuario);
        emprestimo.setLivro(livro);
        emprestimo.setDataEmprestimo(dataEmprestimo);
        emprestimo.setDataPrevistaDevolucao(
                dataPrevistaDevolucao
        );
        emprestimo.setStatus(status == null ? "ATIVO" : status);
        emprestimo.setObservacao(observacao);

        return emprestimo;
    }
}
