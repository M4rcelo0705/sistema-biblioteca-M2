package sistemabiblioteca.factory;

import org.junit.Test;
import sistemabiblioteca.strategy.ContextoEmprestimo;
import sistemabiblioteca.strategy.PoliticaEmprestimo;

import java.time.LocalDate;

import static sistemabiblioteca.suporte.Afirmacoes.assertDoesNotThrow;
import static org.junit.Assert.assertThrows;

public class PoliticaEmprestimoFactoryTest {

    private ContextoEmprestimo comPrazoDe(int dias, String statusUsuario) {

        LocalDate hoje = LocalDate.now();

        return new ContextoEmprestimo(
                statusUsuario, "ATIVA", 0, 3, 1, hoje,
                hoje.plusDays(dias)
        );
    }

    @Test
    public void politicaPadraoAceitaEmprestimoValido() {
        PoliticaEmprestimo politica = PoliticaEmprestimoFactory.criarPadrao();

        assertDoesNotThrow(() -> politica.validar(comPrazoDe(30, "ATIVO")));
    }

    @Test
    public void politicaPadraoAplicaPrazoMaximo() {
        PoliticaEmprestimo politica = PoliticaEmprestimoFactory.criarPadrao();

        assertThrows(IllegalStateException.class,
                () -> politica.validar(comPrazoDe(31, "ATIVO")));
    }

    @Test
    public void politicaPadraoAplicaRegrasDoUsuario() {
        PoliticaEmprestimo politica = PoliticaEmprestimoFactory.criarPadrao();

        assertThrows(IllegalStateException.class,
                () -> politica.validar(comPrazoDe(5, "BLOQUEADO")));
    }
}
