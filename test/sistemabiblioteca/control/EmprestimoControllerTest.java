package sistemabiblioteca.control;

import org.junit.Before;
import org.junit.Test;
import sistemabiblioteca.excecao.NaoEncontradoException;
import sistemabiblioteca.factory.PoliticaEmprestimoFactory;
import sistemabiblioteca.fake.CarteiraRepositorioEmMemoria;
import sistemabiblioteca.fake.EmprestimoRepositorioEmMemoria;
import sistemabiblioteca.fake.LivroRepositorioEmMemoria;
import sistemabiblioteca.fake.UsuarioRepositorioEmMemoria;
import sistemabiblioteca.model.CarteiraBiblioteca;
import sistemabiblioteca.model.Emprestimo;
import sistemabiblioteca.model.Livro;
import sistemabiblioteca.model.Usuario;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class EmprestimoControllerTest {

    private UsuarioRepositorioEmMemoria usuarios;
    private LivroRepositorioEmMemoria livros;
    private CarteiraRepositorioEmMemoria carteiras;
    private EmprestimoRepositorioEmMemoria repositorio;
    private EmprestimoController controller;

    private Usuario usuario;
    private Livro livro;
    private CarteiraBiblioteca carteira;

    @Before
    public void preparar() {
        usuarios = new UsuarioRepositorioEmMemoria();
        livros = new LivroRepositorioEmMemoria();
        carteiras = new CarteiraRepositorioEmMemoria();
        repositorio = new EmprestimoRepositorioEmMemoria(
                usuarios, livros, carteiras,
                PoliticaEmprestimoFactory.criarPadrao());
        controller = new EmprestimoController(repositorio);

        usuario = new Usuario();
        usuario.setCpf("1");
        usuario.setStatus("ATIVO");
        usuarios.cadastrar(usuario);

        livro = new Livro();
        livro.setIsbn("1");
        livro.setQuantidadeTotal(2);
        livro.setQuantidadeDisponivel(2);
        livros.cadastrar(livro);

        carteira = new CarteiraBiblioteca();
        carteira.setUsuario(usuario);
        carteira.setStatus("ATIVA");
        carteira.setLimiteEmprestimos(3);
        carteiras.cadastrar(carteira);
    }

    private LocalDate prazo(int dias) {
        return LocalDate.now().plusDays(dias);
    }

    @Test
    public void realizaEmprestimoEAtualizaEstoqueECarteira() throws Exception {
        Emprestimo criado = controller.realizarEmprestimo(
                usuario.getId(), livro.getId(), prazo(7), "obs");

        assertNotNull(criado.getId());
        assertEquals("ATIVO", criado.getStatus());
        assertEquals(1, livro.getQuantidadeDisponivel());
        assertEquals(1, carteira.getQuantidadeEmprestimos());
    }

    @Test
    public void validaOsParametrosDoPedido() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.realizarEmprestimo(
                        0L, livro.getId(), prazo(7), null));
        assertThrows(IllegalArgumentException.class, () ->
                controller.realizarEmprestimo(
                        usuario.getId(), null, prazo(7), null));
        assertThrows(IllegalArgumentException.class, () ->
                controller.realizarEmprestimo(
                        usuario.getId(), livro.getId(), null, null));
    }

    @Test
    public void recusaDataPrevistaNoPassado() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.realizarEmprestimo(
                        usuario.getId(), livro.getId(), prazo(-1), null));
    }

    @Test
    public void aplicaAPoliticaDePrazoMaximo() {
        assertThrows(IllegalStateException.class, () ->
                controller.realizarEmprestimo(
                        usuario.getId(), livro.getId(), prazo(31), null));
    }

    @Test
    public void recusaQuandoUsuarioEstaBloqueado() {
        usuario.setStatus("BLOQUEADO");

        assertThrows(IllegalStateException.class, () ->
                controller.realizarEmprestimo(
                        usuario.getId(), livro.getId(), prazo(7), null));
    }

    @Test
    public void recusaAoAtingirOLimiteDaCarteira() throws Exception {
        carteira.setLimiteEmprestimos(1);
        controller.realizarEmprestimo(
                usuario.getId(), livro.getId(), prazo(7), null);

        assertThrows(IllegalStateException.class, () ->
                controller.realizarEmprestimo(
                        usuario.getId(), livro.getId(), prazo(7), null));
    }

    @Test
    public void devolverRestauraEstoqueECarteira() throws Exception {
        Emprestimo criado = controller.realizarEmprestimo(
                usuario.getId(), livro.getId(), prazo(7), null);

        controller.devolverLivro(criado.getId());

        assertEquals("DEVOLVIDO",
                controller.buscarPorId(criado.getId()).getStatus());
        assertEquals(2, livro.getQuantidadeDisponivel());
        assertEquals(0, carteira.getQuantidadeEmprestimos());
    }

    @Test
    public void naoDevolveDuasVezes() throws Exception {
        Emprestimo criado = controller.realizarEmprestimo(
                usuario.getId(), livro.getId(), prazo(7), null);
        controller.devolverLivro(criado.getId());

        assertThrows(IllegalStateException.class,
                () -> controller.devolverLivro(criado.getId()));
    }

    @Test
    public void devolverEmprestimoInexistenteIndicaNaoEncontrado() {
        assertThrows(NaoEncontradoException.class,
                () -> controller.devolverLivro(999L));
    }

    @Test
    public void listagensAtualizamOsBloqueiosAntesDeConsultar() throws Exception {
        controller.listarTodos();
        controller.listarPorUsuario(usuario.getId());

        assertEquals(2, repositorio.chamadasAtualizarBloqueios());
    }

    @Test
    public void listaPorUsuario() throws Exception {
        controller.realizarEmprestimo(
                usuario.getId(), livro.getId(), prazo(7), null);

        assertTrue(controller.listarPorUsuario(usuario.getId()).size() == 1);
        assertTrue(controller.listarPorUsuario(99L).isEmpty());
    }
}
