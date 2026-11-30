package sistemabiblioteca.util;

import org.junit.Test;

import static sistemabiblioteca.suporte.Afirmacoes.assertDoesNotThrow;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class ValidacaoTest {

    @Test
    public void exigirTextoRecusaNuloEEmBranco() {
        assertThrows(IllegalArgumentException.class,
                () -> Validacao.exigirTexto(null, "x"));
        assertThrows(IllegalArgumentException.class,
                () -> Validacao.exigirTexto("   ", "x"));
    }

    @Test
    public void exigirTextoAceitaTextoPreenchido() {
        assertDoesNotThrow(() -> Validacao.exigirTexto("ok", "x"));
    }

    @Test
    public void exigirIdValidoRecusaNuloZeroENegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> Validacao.exigirIdValido(null, "x"));
        assertThrows(IllegalArgumentException.class,
                () -> Validacao.exigirIdValido(0L, "x"));
        assertThrows(IllegalArgumentException.class,
                () -> Validacao.exigirIdValido(-1L, "x"));
        assertDoesNotThrow(() -> Validacao.exigirIdValido(1L, "x"));
    }

    @Test
    public void usaAMensagemInformada() {
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> Validacao.exigir(false, "mensagem clara")
        );

        assertEquals("mensagem clara", erro.getMessage());
    }
}
