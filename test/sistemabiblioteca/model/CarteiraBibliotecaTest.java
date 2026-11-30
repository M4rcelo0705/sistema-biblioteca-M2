package sistemabiblioteca.model;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CarteiraBibliotecaTest {

    @Test
    public void ativarMudaStatusEAtualizaData() {
        CarteiraBiblioteca carteira = new CarteiraBiblioteca();

        carteira.ativar();

        assertEquals("ATIVA", carteira.getStatus());
        assertEquals(LocalDate.now(), carteira.getDataUltimaAtualizacao());
        assertTrue(carteira.verificarAtiva());
    }

    @Test
    public void desativarMudaStatusEAtualizaData() {
        CarteiraBiblioteca carteira = new CarteiraBiblioteca();
        carteira.ativar();

        carteira.desativar();

        assertEquals("INATIVA", carteira.getStatus());
        assertFalse(carteira.verificarAtiva());
    }

    @Test
    public void limiteAtingidoQuandoQuantidadeIgualOuMaiorQueOLimite() {
        CarteiraBiblioteca carteira = new CarteiraBiblioteca();
        carteira.setLimiteEmprestimos(3);

        carteira.setQuantidadeEmprestimos(2);
        assertFalse(carteira.atingiuLimiteEmprestimos());

        carteira.setQuantidadeEmprestimos(3);
        assertTrue(carteira.atingiuLimiteEmprestimos());
    }
}
