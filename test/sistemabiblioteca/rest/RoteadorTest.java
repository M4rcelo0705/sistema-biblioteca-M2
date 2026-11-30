package sistemabiblioteca.rest;

import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class RoteadorTest {

    private Requisicao requisicao(String metodo, String caminho) {
        return new Requisicao(
                metodo, Roteador.dividir(caminho),
                Map.of(), Map.of(), CorpoJson.vazio());
    }

    private final Roteador roteador = new Roteador()
            .rota("GET", "", r -> Resposta.ok("lista"))
            .rota("GET", "/{id}", r -> Resposta.ok("id=" + r.id()))
            .rota("POST", "/{id}/acao", r -> Resposta.ok("acao"));

    @Test
    public void dividePadraoIgnorandoBarrasVazias() {
        assertEquals(List.of("a", "b"), Roteador.dividir("/a//b/"));
        assertTrue(Roteador.dividir("").isEmpty());
    }

    @Test
    public void despachaParaARotaCorreta() throws Exception {
        assertEquals("lista",
                roteador.despachar(requisicao("GET", "")).corpo());
        assertEquals("acao",
                roteador.despachar(requisicao("POST", "/3/acao")).corpo());
    }

    @Test
    public void extraiVariaveisDeRota() throws Exception {
        assertEquals("id=42",
                roteador.despachar(requisicao("GET", "/42")).corpo());
    }

    @Test
    public void caminhoDesconhecidoRetorna404() throws Exception {
        assertEquals(404,
                roteador.despachar(requisicao("GET", "/1/x/y")).status());
    }

    @Test
    public void metodoErradoRetorna405ComAllow() throws Exception {
        Resposta resposta =
                roteador.despachar(requisicao("DELETE", "/42"));

        assertEquals(405, resposta.status());
        assertEquals("GET", resposta.cabecalhos().get("Allow"));
    }
}
