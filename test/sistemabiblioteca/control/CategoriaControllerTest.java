package sistemabiblioteca.control;

import org.junit.Before;
import org.junit.Test;
import sistemabiblioteca.excecao.ConflitoException;
import sistemabiblioteca.fake.CategoriaRepositorioEmMemoria;
import sistemabiblioteca.model.Categoria;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

public class CategoriaControllerTest {

    private CategoriaController controller;

    @Before
    public void preparar() {
        controller = new CategoriaController(
                new CategoriaRepositorioEmMemoria());
    }

    private Categoria categoria(String nome, String codigo) {
        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        categoria.setCodigo(codigo);
        return categoria;
    }

    @Test
    public void cadastraComStatusEDataPadrao() throws Exception {
        Categoria salva = controller.cadastrar(categoria("Ficção", "FIC"));

        assertNotNull(salva.getId());
        assertEquals("ATIVA", salva.getStatus());
        assertNotNull(salva.getDataCadastro());
    }

    @Test
    public void recusaNomeDuplicado() throws Exception {
        controller.cadastrar(categoria("Ficção", "FIC"));

        assertThrows(ConflitoException.class,
                () -> controller.cadastrar(categoria("Ficção", "OUT")));
    }

    @Test
    public void recusaCodigoDuplicado() throws Exception {
        controller.cadastrar(categoria("Ficção", "FIC"));

        assertThrows(ConflitoException.class,
                () -> controller.cadastrar(categoria("Outra", "FIC")));
    }

    @Test
    public void exigeNomeECodigo() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(categoria("", "FIC")));
        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(categoria("Ficção", null)));
    }

    @Test
    public void alterarStatusValidaOValor() throws Exception {
        Categoria salva = controller.cadastrar(categoria("Ficção", "FIC"));

        controller.alterarStatus(salva.getId(), "inativa");

        assertEquals("INATIVA",
                controller.buscarPorId(salva.getId()).getStatus());
        assertThrows(IllegalArgumentException.class,
                () -> controller.alterarStatus(salva.getId(), "ATIVO"));
    }

    @Test
    public void listaTodasAsCategorias() throws Exception {
        controller.cadastrar(categoria("A", "A"));
        controller.cadastrar(categoria("B", "B"));

        assertEquals(2, controller.listarTodas().size());
    }
}
