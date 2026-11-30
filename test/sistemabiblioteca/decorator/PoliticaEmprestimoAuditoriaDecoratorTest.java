package sistemabiblioteca.decorator;

import org.junit.Test;
import sistemabiblioteca.strategy.ContextoEmprestimo;
import sistemabiblioteca.strategy.PoliticaEmprestimo;
import sistemabiblioteca.strategy.PoliticaEmprestimoPadrao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class PoliticaEmprestimoAuditoriaDecoratorTest {

    private ContextoEmprestimo contexto(int dias, String statusUsuario) {

        LocalDate hoje = LocalDate.now();

        return new ContextoEmprestimo(
                statusUsuario, "ATIVA", 0, 3, 1, hoje,
                hoje.plusDays(dias)
        );
    }

    @Test
    public void registraARecusaERepassaAExcecao() {
        List<String> registros = new ArrayList<>();
        PoliticaEmprestimo politica =
                new PoliticaEmprestimoAuditoriaDecorator(
                        new PoliticaEmprestimoPadrao(), registros::add);

        IllegalStateException erro = assertThrows(
                IllegalStateException.class,
                () -> politica.validar(contexto(5, "BLOQUEADO"))
        );

        assertEquals(1, registros.size());
        assertTrue(registros.get(0).contains(erro.getMessage()));
    }

    @Test
    public void naoRegistraQuandoOEmprestimoEPermitido() {
        List<String> registros = new ArrayList<>();
        PoliticaEmprestimo politica =
                new PoliticaEmprestimoAuditoriaDecorator(
                        new PoliticaEmprestimoPadrao(), registros::add);

        politica.validar(contexto(5, "ATIVO"));

        assertTrue(registros.isEmpty());
    }

    @Test
    public void decoratorsPodemSerEncadeados() {
        List<String> registros = new ArrayList<>();
        PoliticaEmprestimo cadeia =
                new PoliticaEmprestimoAuditoriaDecorator(
                        new PoliticaEmprestimoPrazoMaximoDecorator(
                                new PoliticaEmprestimoPadrao(), 30),
                        registros::add);

        assertThrows(IllegalStateException.class,
                () -> cadeia.validar(contexto(45, "ATIVO")));

        assertEquals(1, registros.size());
        assertTrue(registros.get(0).contains("30 dias"));
    }
}
