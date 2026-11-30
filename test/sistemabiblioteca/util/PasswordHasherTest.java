package sistemabiblioteca.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class PasswordHasherTest {

    @Test
    public void naoGuardaASenhaEmTextoPuro() {
        String codificada = PasswordHasher.codificar("segredo123");

        assertFalse(codificada.contains("segredo123"));
        assertTrue(PasswordHasher.estaCodificada(codificada));
    }

    @Test
    public void confereASenhaCorreta() {
        String codificada = PasswordHasher.codificar("segredo123");

        assertTrue(PasswordHasher.confere("segredo123", codificada));
    }

    @Test
    public void recusaSenhaIncorreta() {
        String codificada = PasswordHasher.codificar("segredo123");

        assertFalse(PasswordHasher.confere("outra", codificada));
        assertFalse(PasswordHasher.confere(null, codificada));
    }

    @Test
    public void mesmaSenhaGeraCodificacoesDiferentesPorCausaDoSalt() {
        assertNotEquals(
                PasswordHasher.codificar("segredo123"),
                PasswordHasher.codificar("segredo123")
        );
    }

    @Test
    public void protegerNaoCodificaDuasVezes() {
        String codificada = PasswordHasher.codificar("segredo123");

        assertEquals(codificada, PasswordHasher.proteger(codificada));
        assertTrue(PasswordHasher.confere(
                "segredo123", PasswordHasher.proteger("segredo123")));
    }

    @Test
    public void naoConfereValorQueNaoFoiCodificado() {
        assertFalse(PasswordHasher.confere("abc", "abc"));
        assertFalse(PasswordHasher.confere("abc", null));
    }

    @Test
    public void exigeSenhaPreenchida() {
        assertThrows(IllegalArgumentException.class,
                () -> PasswordHasher.codificar(" "));
        assertThrows(IllegalArgumentException.class,
                () -> PasswordHasher.codificar(null));
    }
}
