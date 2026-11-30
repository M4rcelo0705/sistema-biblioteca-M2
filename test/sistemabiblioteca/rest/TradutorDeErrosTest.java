package sistemabiblioteca.rest;

import org.junit.Test;
import sistemabiblioteca.excecao.ConflitoException;
import sistemabiblioteca.excecao.NaoEncontradoException;

import java.sql.SQLException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class TradutorDeErrosTest {

    private int status(Exception erro) {
        return TradutorDeErros.traduzir(erro).status();
    }

    @Test
    public void entradaInvalidaVira400() {
        assertEquals(400, status(new IllegalArgumentException("x")));
        assertEquals(400, status(new JsonInvalidoException("x")));
    }

    @Test
    public void conflitoVira409() {
        assertEquals(409, status(new ConflitoException("x")));
    }

    @Test
    public void naoEncontradoVira404() {
        assertEquals(404, status(new NaoEncontradoException("x")));
    }

    @Test
    public void regraDeNegocioVira422() {
        assertEquals(422, status(new IllegalStateException("x")));
    }

    @Test
    public void corpoGrandeEMidiaErradaViram413E415() {
        assertEquals(413, status(new CorpoGrandeException("x")));
        assertEquals(415, status(new MidiaNaoSuportadaException("x")));
    }

    @Test
    public void violacoesDoBancoViram409() {
        assertEquals(409, status(new SQLException("dup", "23505")));
        assertEquals(409, status(new SQLException("fk", "23503")));
    }

    @Test
    public void erroDeBancoDesconhecidoVira500SemVazarDetalhes() {
        Resposta resposta = TradutorDeErros.traduzir(
                new SQLException("senha do banco: abc", "08001"));

        assertEquals(500, resposta.status());
        assertFalse(resposta.corpo().toString().contains("senha do banco"));
    }

    @Test
    public void erroInesperadoVira500() {
        assertEquals(500, status(new RuntimeException("boom")));
    }
}
