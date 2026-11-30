package sistemabiblioteca.strategy;

/**
 * Strategy: permite trocar as regras de empréstimo sem alterar o DAO.
 */
public interface PoliticaEmprestimo {

    void validar(ContextoEmprestimo contexto);
}
