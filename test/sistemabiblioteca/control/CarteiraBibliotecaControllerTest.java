package sistemabiblioteca.control;

import org.junit.Before;
import org.junit.Test;
import sistemabiblioteca.excecao.ConflitoException;
import sistemabiblioteca.fake.CarteiraRepositorioEmMemoria;
import sistemabiblioteca.model.CarteiraBiblioteca;
import sistemabiblioteca.model.Usuario;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class CarteiraBibliotecaControllerTest {

    private CarteiraBibliotecaController controller;

    @Before
    public void preparar() {
        controller = new CarteiraBibliotecaController(
                new CarteiraRepositorioEmMemoria());
    }

    private CarteiraBiblioteca carteira(long usuarioId, String numero) {
        Usuario usuario = new Usuario();
        usuario.setId(usuarioId);

        CarteiraBiblioteca carteira = new CarteiraBiblioteca();
        carteira.setUsuario(usuario);
        carteira.setNumero(numero);
        carteira.setCodigoCarteira("COD-" + numero);
        return carteira;
    }

    @Test
    public void cadastraComPadroes() throws Exception {
        CarteiraBiblioteca salva = controller.cadastrar(carteira(1, "10"));

        assertEquals("ATIVA", salva.getStatus());
        assertEquals(3, salva.getLimiteEmprestimos());
        assertEquals(0, salva.getQuantidadeEmprestimos());
    }

    @Test
    public void mantemLimiteInformado() throws Exception {
        CarteiraBiblioteca nova = carteira(1, "10");
        nova.setLimiteEmprestimos(5);

        assertEquals(5, controller.cadastrar(nova).getLimiteEmprestimos());
    }

    @Test
    public void umUsuarioSoPodeTerUmaCarteira() throws Exception {
        controller.cadastrar(carteira(1, "10"));

        assertThrows(ConflitoException.class,
                () -> controller.cadastrar(carteira(1, "11")));
    }

    @Test
    public void exigeNumeroCodigoEUsuario() {
        CarteiraBiblioteca semNumero = carteira(1, "10");
        semNumero.setNumero("");
        CarteiraBiblioteca semUsuario = carteira(1, "11");
        semUsuario.setUsuario(null);

        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(semNumero));
        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(semUsuario));
    }

    @Test
    public void alterarStatusValidaOValor() throws Exception {
        CarteiraBiblioteca salva = controller.cadastrar(carteira(1, "10"));

        controller.alterarStatus(salva.getId(), "bloqueada");

        assertEquals("BLOQUEADA",
                controller.buscarPorId(salva.getId()).getStatus());
        assertThrows(IllegalArgumentException.class,
                () -> controller.alterarStatus(salva.getId(), "ATIVO"));
    }

    @Test
    public void buscaPorUsuarioRejeitaIdInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.buscarPorUsuario(-1L));
    }
}
