package sistemabiblioteca.decorator;

import sistemabiblioteca.strategy.ContextoEmprestimo;
import sistemabiblioteca.strategy.PoliticaEmprestimo;

/**
 * Decorator base para acrescentar regras a uma política de empréstimo.
 */
public abstract class PoliticaEmprestimoDecorator
        implements PoliticaEmprestimo {

    protected final PoliticaEmprestimo politicaDecorada;

    protected PoliticaEmprestimoDecorator(
            PoliticaEmprestimo politicaDecorada) {

        if (politicaDecorada == null) {
            throw new IllegalArgumentException(
                    "A política decorada é obrigatória."
            );
        }

        this.politicaDecorada = politicaDecorada;
    }

    @Override
    public void validar(ContextoEmprestimo contexto) {
        politicaDecorada.validar(contexto);
    }
}
