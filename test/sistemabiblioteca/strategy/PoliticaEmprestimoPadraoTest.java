package sistemabiblioteca.strategy;

import org.junit.Test;

import java.time.LocalDate;

import static sistemabiblioteca.suporte.Afirmacoes.assertDoesNotThrow;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class PoliticaEmprestimoPadraoTest {

    private final PoliticaEmprestimo politica =
            new PoliticaEmprestimoPadrao();

    private ContextoEmprestimo contexto(
            String statusUsuario,
            String statusCarteira,
            int quantidade,
            int limite,
            int disponivel) {

        LocalDate hoje = LocalDate.now();

        return new ContextoEmprestimo(
                statusUsuario, statusCarteira, quantidade, limite,
                disponivel, hoje, hoje.plusDays(7)
        );
    }

    @Test
    public void aceitaEmprestimoQuandoTodasAsRegrasSaoAtendidas() {
        assertDoesNotThrow(() ->
                politica.validar(contexto("ATIVO", "ATIVA", 0, 3, 1)));
    }

    @Test
    public void recusaUsuarioBloqueado() {
        IllegalStateException erro = assertThrows(
                IllegalStateException.class,
                () -> politica.validar(
                        contexto("BLOQUEADO", "ATIVA", 0, 3, 1))
        );
        assertEquals("O usuário está bloqueado ou inativo.",
                erro.getMessage());
    }

    @Test
    public void recusaUsuarioInativo() {
        assertThrows(IllegalStateException.class, () ->
                politica.validar(contexto("INATIVO", "ATIVA", 0, 3, 1)));
    }

    @Test
    public void recusaCarteiraNaoAtiva() {
        IllegalStateException erro = assertThrows(
                IllegalStateException.class,
                () -> politica.validar(
                        contexto("ATIVO", "BLOQUEADA", 0, 3, 1))
        );
        assertEquals("A carteira não está ativa.", erro.getMessage());
    }

    @Test
    public void recusaQuandoLimiteDeEmprestimosFoiAtingido() {
        IllegalStateException erro = assertThrows(
                IllegalStateException.class,
                () -> politica.validar(
                        contexto("ATIVO", "ATIVA", 3, 3, 1))
        );
        assertEquals("O usuário atingiu o limite de empréstimos.",
                erro.getMessage());
    }

    @Test
    public void recusaLivroSemExemplaresDisponiveis() {
        IllegalStateException erro = assertThrows(
                IllegalStateException.class,
                () -> politica.validar(
                        contexto("ATIVO", "ATIVA", 0, 3, 0))
        );
        assertEquals("O livro não está disponível.", erro.getMessage());
    }

    @Test
    public void ignoraDiferencaDeMaiusculasNosStatus() {
        assertDoesNotThrow(() ->
                politica.validar(contexto("ativo", "ativa", 0, 3, 1)));
    }
}
