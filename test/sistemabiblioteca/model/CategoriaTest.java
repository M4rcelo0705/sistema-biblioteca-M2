package sistemabiblioteca.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class CategoriaTest {

    @Test
    public void adicionarLivroMantemOsDoisLadosDoRelacionamento() {
        Categoria categoria = new Categoria();
        Livro livro = new Livro();

        categoria.adicionarLivro(livro);

        assertEquals(1, categoria.getLivros().size());
        assertSame(categoria, livro.getCategoria());
    }

    @Test
    public void adicionarOMesmoLivroDuasVezesNaoDuplica() {
        Categoria categoria = new Categoria();
        Livro livro = new Livro();

        categoria.adicionarLivro(livro);
        categoria.adicionarLivro(livro);

        assertEquals(1, categoria.getLivros().size());
    }

    @Test
    public void removerLivroDesfazOsDoisLados() {
        Categoria categoria = new Categoria();
        Livro livro = new Livro();
        categoria.adicionarLivro(livro);

        categoria.removerLivro(livro);

        assertTrue(categoria.getLivros().isEmpty());
        assertNull(livro.getCategoria());
    }

    @Test
    public void ignoraLivroNulo() {
        Categoria categoria = new Categoria();

        categoria.adicionarLivro(null);
        categoria.removerLivro(null);

        assertTrue(categoria.getLivros().isEmpty());
    }
}
