package sistemabiblioteca.strategy;

import java.time.LocalDate;

/**
 * Dados necessários para uma política decidir se o empréstimo é permitido.
 */
public record ContextoEmprestimo(
        String statusUsuario,
        String statusCarteira,
        int quantidadeEmprestimos,
        int limiteEmprestimos,
        int quantidadeDisponivel,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao) {
}
