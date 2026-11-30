package sistemabiblioteca.decorator;

import sistemabiblioteca.strategy.ContextoEmprestimo;
import sistemabiblioteca.strategy.PoliticaEmprestimo;

import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * Decorator concreto que registra os empréstimos recusados.
 *
 * Não altera a decisão da política decorada: apenas observa e repassa
 * a exceção. Pode ser empilhado com outros decorators.
 */
public class PoliticaEmprestimoAuditoriaDecorator
        extends PoliticaEmprestimoDecorator {

    private static final Logger LOG =
            Logger.getLogger(
                    PoliticaEmprestimoAuditoriaDecorator.class.getName()
            );

    private final Consumer<String> registro;

    public PoliticaEmprestimoAuditoriaDecorator(
            PoliticaEmprestimo politicaDecorada) {

        this(politicaDecorada, LOG::warning);
    }

    public PoliticaEmprestimoAuditoriaDecorator(
            PoliticaEmprestimo politicaDecorada,
            Consumer<String> registro) {

        super(politicaDecorada);
        this.registro = registro;
    }

    @Override
    public void validar(ContextoEmprestimo contexto) {
        try {
            super.validar(contexto);
        } catch (IllegalStateException recusa) {
            registro.accept(
                    "Empréstimo recusado: " + recusa.getMessage()
            );
            throw recusa;
        }
    }
}
