package sistemabiblioteca.rest;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class CorpoJsonTest {

    @Test
    public void leCamposTipados() {
        CorpoJson corpo = CorpoJson.de(
                "{\"nome\":\"Ana\",\"id\":7,\"data\":\"2026-11-23\"}");

        assertEquals("Ana", corpo.texto("nome"));
        assertEquals(Long.valueOf(7), corpo.longo("id"));
        assertEquals(7, corpo.inteiro("id", 0));
        assertEquals(LocalDate.of(2026, 11, 23), corpo.data("data"));
    }

    @Test
    public void campoAusenteOuNuloDevolveNulo() {
        CorpoJson corpo = CorpoJson.de("{\"a\":null}");

        assertNull(corpo.texto("a"));
        assertNull(corpo.texto("b"));
        assertFalse(corpo.contem("a"));
        assertEquals(5, corpo.inteiro("b", 5));
    }

    @Test
    public void corpoVazioOuEmBrancoEhAceito() {
        assertFalse(CorpoJson.de("").contem("x"));
        assertFalse(CorpoJson.de("  ").contem("x"));
        assertFalse(CorpoJson.de(null).contem("x"));
    }

    @Test
    public void rejeitaTipoErrado() {
        CorpoJson corpo = CorpoJson.de("{\"nome\":5,\"id\":\"x\"}");

        assertThrows(JsonInvalidoException.class,
                () -> corpo.texto("nome"));
        assertThrows(JsonInvalidoException.class,
                () -> corpo.longo("id"));
    }

    @Test
    public void rejeitaDataForaDoFormato() {
        CorpoJson corpo = CorpoJson.de("{\"data\":\"23/11/2026\"}");

        JsonInvalidoException erro = assertThrows(
                JsonInvalidoException.class, () -> corpo.data("data"));
        assertTrue(erro.getMessage().contains("AAAA-MM-DD"));
    }

    @Test
    public void rejeitaCorpoQueNaoEObjeto() {
        assertThrows(JsonInvalidoException.class,
                () -> CorpoJson.de("[1,2]"));
    }
}
