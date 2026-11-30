package sistemabiblioteca.decorator;

import org.junit.Test;
import sistemabiblioteca.strategy.ContextoEmprestimo;
import sistemabiblioteca.strategy.PoliticaEmprestimo;

import java.time.LocalDate;

import static sistemabiblioteca.suporte.Afirmacoes.assertDoesNotThrow;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class PoliticaEmprestimoPrazoMaximoDecoratorTest {

    private static final PoliticaEmprestimo ACEITA_TUDO = contexto -> { };

    private ContextoEmprestimo comPrazoDe(int dias) {

        LocalDate hoje = LocalDate.now();

        return new ContextoEmprestimo(
                "ATIVO", "ATIVA", 0, 3, 1, hoje, hoje.plusDays(dias)
        );
    }

    @Test
    public void aceitaPrazoDentroDoLimite() {
        PoliticaEmprestimo politica =
                new PoliticaEmprestimoPrazoMaximoDecorator(ACEITA_TUDO, 30);

        assertDoesNotThrow(() -> politica.validar(comPrazoDe(10)));
    }

    @Test
    public void aceitaPrazoExatamenteIgualAoLimite() {
        PoliticaEmprestimo politica =
                new PoliticaEmprestimoPrazoMaximoDecorator(ACEITA_TUDO, 30);

        assertDoesNotThrow(() -> politica.validar(comPrazoDe(30)));
    }

    @Test
    public void recusaPrazoMaiorQueOLimite() {
        PoliticaEmprestimo politica =
                new PoliticaEmprestimoPrazoMaximoDecorator(ACEITA_TUDO, 30);

        IllegalStateException erro = assertThrows(
                IllegalStateException.class,
                () -> politica.validar(comPrazoDe(31))
        );
        assertEquals("O prazo máximo do empréstimo é de 30 dias.",
                erro.getMessage());
    }

    @Test
    public void delegaPrimeiroParaAPoliticaDecorada() {
        PoliticaEmprestimo recusa = contexto -> {
            throw new IllegalStateException("regra interna");
        };
        PoliticaEmprestimo politica =
                new PoliticaEmprestimoPrazoMaximoDecorator(recusa, 30);

        IllegalStateException erro = assertThrows(
                IllegalStateException.class,
                () -> politica.validar(comPrazoDe(99))
        );
        assertEquals("regra interna", erro.getMessage());
    }

    @Test
    public void exigeAsDatasDoEmprestimo() {
        PoliticaEmprestimo politica =
                new PoliticaEmprestimoPrazoMaximoDecorator(ACEITA_TUDO, 30);
        ContextoEmprestimo semDatas = new ContextoEmprestimo(
                "ATIVO", "ATIVA", 0, 3, 1, null, null
        );

        assertThrows(IllegalStateException.class,
                () -> politica.validar(semDatas));
    }

    @Test
    public void rejeitaPrazoMaximoInvalido() {
        assertThrows(IllegalArgumentException.class, () ->
                new PoliticaEmprestimoPrazoMaximoDecorator(ACEITA_TUDO, 0));
    }

    @Test
    public void rejeitaPoliticaDecoradaNula() {
        assertThrows(IllegalArgumentException.class, () ->
                new PoliticaEmprestimoPrazoMaximoDecorator(null, 30));
    }

    @Test
    public void naoAlteraAPoliticaDecorada() {
        int[] chamadas = {0};
        PoliticaEmprestimo contadora = contexto -> chamadas[0]++;
        PoliticaEmprestimo politica =
                new PoliticaEmprestimoPrazoMaximoDecorator(contadora, 30);

        politica.validar(comPrazoDe(5));

        assertTrue(chamadas[0] == 1);
    }
}
