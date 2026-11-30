package sistemabiblioteca.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class LivroTest {

    private Livro livroComEstoque(int total, int disponivel) {
        Livro livro = new Livro();
        livro.setQuantidadeTotal(total);
        livro.setQuantidadeDisponivel(disponivel);
        return livro;
    }

    @Test
    public void emprestarReduzOEstoqueDisponivel() {
        Livro livro = livroComEstoque(3, 3);

        livro.emprestar();

        assertEquals(2, livro.getQuantidadeDisponivel());
    }

    @Test
    public void emprestarSemEstoqueLancaExcecao() {
        Livro livro = livroComEstoque(1, 0);

        assertThrows(IllegalStateException.class, livro::emprestar);
    }

    @Test
    public void devolverAumentaOEstoque() {
        Livro livro = livroComEstoque(3, 1);

        livro.devolver();

        assertEquals(2, livro.getQuantidadeDisponivel());
    }

    @Test
    public void devolverNaoUltrapassaOTotal() {
        Livro livro = livroComEstoque(3, 3);

        livro.devolver();

        assertEquals(3, livro.getQuantidadeDisponivel());
    }

    @Test
    public void verificaDisponibilidade() {
        assertTrue(livroComEstoque(2, 1).verificarDisponibilidade());
        assertFalse(livroComEstoque(2, 0).verificarDisponibilidade());
    }
}
