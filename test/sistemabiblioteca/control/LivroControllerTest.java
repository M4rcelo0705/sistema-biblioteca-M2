package sistemabiblioteca.control;

import org.junit.Before;
import org.junit.Test;
import sistemabiblioteca.excecao.ConflitoException;
import sistemabiblioteca.fake.LivroRepositorioEmMemoria;
import sistemabiblioteca.model.Categoria;
import sistemabiblioteca.model.Livro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

public class LivroControllerTest {

    private LivroController controller;

    @Before
    public void preparar() {
        controller = new LivroController(new LivroRepositorioEmMemoria());
    }

    private Categoria categoria(String status) {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setStatus(status);
        return categoria;
    }

    private Livro livro(String isbn) {
        Livro livro = new Livro();
        livro.setTitulo("Dom Casmurro");
        livro.setIsbn(isbn);
        livro.setAutor("Machado de Assis");
        livro.setAnoPublicacao(1899);
        livro.setQuantidadeTotal(3);
        livro.setQuantidadeDisponivel(3);
        livro.setCategoria(categoria("ATIVA"));
        return livro;
    }

    @Test
    public void cadastraLivroValido() throws Exception {
        Livro salvo = controller.cadastrar(livro("111"));

        assertNotNull(salvo.getId());
    }

    @Test
    public void recusaIsbnDuplicado() throws Exception {
        controller.cadastrar(livro("111"));

        assertThrows(ConflitoException.class,
                () -> controller.cadastrar(livro("111")));
    }

    @Test
    public void exigeTituloIsbnEAutor() {
        Livro semTitulo = livro("1");
        semTitulo.setTitulo("");
        Livro semAutor = livro("2");
        semAutor.setAutor(null);

        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(semTitulo));
        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(semAutor));
    }

    @Test
    public void recusaQuantidadeDisponivelMaiorQueATotal() {
        Livro invalido = livro("1");
        invalido.setQuantidadeDisponivel(10);

        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(invalido));
    }

    @Test
    public void recusaAnoDePublicacaoNoFuturo() {
        Livro invalido = livro("1");
        invalido.setAnoPublicacao(9999);

        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(invalido));
    }

    @Test
    public void exigeCategoriaAtiva() {
        Livro semCategoria = livro("1");
        semCategoria.setCategoria(null);
        Livro categoriaInativa = livro("2");
        categoriaInativa.setCategoria(categoria("INATIVA"));

        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(semCategoria));
        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(categoriaInativa));
    }

    @Test
    public void listaApenasLivrosDisponiveis() throws Exception {
        controller.cadastrar(livro("1"));
        Livro esgotado = livro("2");
        esgotado.setQuantidadeDisponivel(0);
        controller.cadastrar(esgotado);

        assertEquals(2, controller.listarTodos().size());
        assertEquals(1, controller.listarDisponiveis().size());
    }

    @Test
    public void buscaPorIsbnExigeValor() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.buscarPorIsbn(" "));
    }
}
