package sistemabiblioteca.strategy;

/**
 * Estratégia padrão usada pela biblioteca.
 */
public class PoliticaEmprestimoPadrao
        implements PoliticaEmprestimo {

    @Override
    public void validar(ContextoEmprestimo contexto) {

        if (!"ATIVO".equalsIgnoreCase(
                contexto.statusUsuario())) {

            throw new IllegalStateException(
                    "O usuário está bloqueado ou inativo."
            );
        }

        if (!"ATIVA".equalsIgnoreCase(
                contexto.statusCarteira())) {

            throw new IllegalStateException(
                    "A carteira não está ativa."
            );
        }

        if (contexto.quantidadeEmprestimos()
                >= contexto.limiteEmprestimos()) {

            throw new IllegalStateException(
                    "O usuário atingiu o limite de empréstimos."
            );
        }

        if (contexto.quantidadeDisponivel() <= 0) {
            throw new IllegalStateException(
                    "O livro não está disponível."
            );
        }
    }
}
