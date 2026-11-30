package sistemabiblioteca.factory;

import sistemabiblioteca.decorator.PoliticaEmprestimoAuditoriaDecorator;
import sistemabiblioteca.decorator.PoliticaEmprestimoPrazoMaximoDecorator;
import sistemabiblioteca.strategy.PoliticaEmprestimo;
import sistemabiblioteca.strategy.PoliticaEmprestimoPadrao;

/**
 * Monta a cadeia de política usada pela biblioteca.
 *
 * Centraliza a composição dos decorators; quem consome só conhece
 * a interface PoliticaEmprestimo.
 */
public final class PoliticaEmprestimoFactory {

    public static final int PRAZO_MAXIMO_DIAS = 30;

    private PoliticaEmprestimoFactory() {
    }

    public static PoliticaEmprestimo criarPadrao() {

        PoliticaEmprestimo regras = new PoliticaEmprestimoPadrao();

        PoliticaEmprestimo comPrazo =
                new PoliticaEmprestimoPrazoMaximoDecorator(
                        regras,
                        PRAZO_MAXIMO_DIAS
                );

        return new PoliticaEmprestimoAuditoriaDecorator(comPrazo);
    }
}
