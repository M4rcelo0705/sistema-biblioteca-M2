package sistemabiblioteca.rest;

import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class JsonCodecTest {

    @Test
    public void escreveObjetoMantendoAOrdemDosCampos() {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("nome", "Ana");
        mapa.put("idade", 30);
        mapa.put("ativo", true);
        mapa.put("nota", null);

        assertEquals(
                "{\"nome\":\"Ana\",\"idade\":30,\"ativo\":true,\"nota\":null}",
                JsonCodec.escrever(mapa));
    }

    @Test
    public void escreveListaEDatasComoTexto() {
        assertEquals("[1,\"a\"]", JsonCodec.escrever(List.of(1, "a")));
        assertEquals("\"2026-11-23\"",
                JsonCodec.escrever(java.time.LocalDate.of(2026, 11, 23)));
    }

    @Test
    public void escapaAspasBarrasEQuebrasDeLinha() {
        assertEquals("\"a\\\"b\\\\c\\nd\"",
                JsonCodec.escrever("a\"b\\c\nd"));
    }

    @Test
    public void leObjetoComTiposBasicos() {
        Object lido = JsonCodec.ler(
                "{\"a\": 1, \"b\": 2.5, \"c\": \"x\", \"d\": true,"
                + " \"e\": null, \"f\": [1, 2]}");

        assertTrue(lido instanceof Map);
        Map<?, ?> mapa = (Map<?, ?>) lido;
        assertEquals(Long.valueOf(1), mapa.get("a"));
        assertEquals(Double.valueOf(2.5), mapa.get("b"));
        assertEquals("x", mapa.get("c"));
        assertEquals(Boolean.TRUE, mapa.get("d"));
        assertNull(mapa.get("e"));
        assertEquals(2, ((List<?>) mapa.get("f")).size());
    }

    @Test
    public void leEscapesEUnicode() {
        assertEquals("a\"b\nÉ", JsonCodec.ler("\"a\\\"b\\n\\u00c9\""));
    }

    @Test
    public void idaEVoltaPreservaOConteudo() {
        Map<String, Object> original = new LinkedHashMap<>();
        original.put("titulo", "Programação \"Java\"");
        original.put("qtd", 3L);

        assertEquals(original,
                JsonCodec.ler(JsonCodec.escrever(original)));
    }

    @Test
    public void rejeitaJsonMalformado() {
        assertThrows(JsonInvalidoException.class,
                () -> JsonCodec.ler("{\"a\": }"));
        assertThrows(JsonInvalidoException.class,
                () -> JsonCodec.ler("{\"a\": 1"));
        assertThrows(JsonInvalidoException.class,
                () -> JsonCodec.ler("{\"a\": 1} lixo"));
        assertThrows(JsonInvalidoException.class,
                () -> JsonCodec.ler("\"sem fim"));
    }

    @Test
    public void limitaAProfundidadeDeAninhamento() {
        String profundo = "[".repeat(100) + "]".repeat(100);

        assertThrows(JsonInvalidoException.class,
                () -> JsonCodec.ler(profundo));
    }
}
