package sistemabiblioteca.decorator;

import sistemabiblioteca.strategy.ContextoEmprestimo;
import sistemabiblioteca.strategy.PoliticaEmprestimo;

import java.time.LocalDate;

/**
 * Decorator concreto que acrescenta um prazo máximo ao empréstimo.
 */
public class PoliticaEmprestimoPrazoMaximoDecorator
        extends PoliticaEmprestimoDecorator {

    private final int prazoMaximoDias;

    public PoliticaEmprestimoPrazoMaximoDecorator(
            PoliticaEmprestimo politicaDecorada,
            int prazoMaximoDias) {

        super(politicaDecorada);

        if (prazoMaximoDias <= 0) {
            throw new IllegalArgumentException(
                    "O prazo máximo deve ser maior que zero."
            );
        }

        this.prazoMaximoDias = prazoMaximoDias;
    }

    @Override
    public void validar(ContextoEmprestimo contexto) {

        super.validar(contexto);

        LocalDate dataEmprestimo =
                contexto.dataEmprestimo();

        LocalDate dataPrevista =
                contexto.dataPrevistaDevolucao();

        if (dataEmprestimo == null || dataPrevista == null) {
            throw new IllegalStateException(
                    "As datas do empréstimo são obrigatórias."
            );
        }

        LocalDate dataLimite =
                dataEmprestimo.plusDays(prazoMaximoDias);

        if (dataPrevista.isAfter(dataLimite)) {
            throw new IllegalStateException(
                    "O prazo máximo do empréstimo é de "
                    + prazoMaximoDias + " dias."
            );
        }
    }
}
