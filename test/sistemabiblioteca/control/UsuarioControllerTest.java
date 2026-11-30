package sistemabiblioteca.control;

import org.junit.Before;
import org.junit.Test;
import sistemabiblioteca.excecao.ConflitoException;
import sistemabiblioteca.fake.UsuarioRepositorioEmMemoria;
import sistemabiblioteca.model.Usuario;
import sistemabiblioteca.util.PasswordHasher;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class UsuarioControllerTest {

    private UsuarioController controller;

    @Before
    public void preparar() {
        controller = new UsuarioController(
                new UsuarioRepositorioEmMemoria());
    }

    private Usuario usuario(String cpf) {
        Usuario usuario = new Usuario();
        usuario.setNome("Ana");
        usuario.setEmail("ana@exemplo.com");
        usuario.setCpf(cpf);
        usuario.setSenha("senha123");
        return usuario;
    }

    @Test
    public void cadastraComPadroesEComSenhaCodificada() throws Exception {
        Usuario salvo = controller.cadastrar(usuario("111"));

        assertNotNull(salvo.getId());
        assertEquals("ATIVO", salvo.getStatus());
        assertEquals(LocalDate.now(), salvo.getDataCadastro());
        assertFalse("senha123".equals(salvo.getSenha()));
        assertTrue(PasswordHasher.confere("senha123", salvo.getSenha()));
    }

    @Test
    public void recusaCpfDuplicadoComConflito() throws Exception {
        controller.cadastrar(usuario("111"));

        assertThrows(ConflitoException.class,
                () -> controller.cadastrar(usuario("111")));
    }

    @Test
    public void exigeCamposObrigatorios() {
        Usuario semNome = usuario("111");
        semNome.setNome(" ");

        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(semNome));
        assertThrows(IllegalArgumentException.class,
                () -> controller.cadastrar(null));
    }

    @Test
    public void buscarPorIdRejeitaIdInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.buscarPorId(0L));
    }

    @Test
    public void atualizarNaoCodificaDuasVezes() throws Exception {
        Usuario salvo = controller.cadastrar(usuario("111"));
        String hash = salvo.getSenha();

        salvo.setNome("Ana Maria");
        controller.atualizar(salvo);

        assertEquals(hash, controller.buscarPorId(salvo.getId()).getSenha());
    }

    @Test
    public void atualizarExigeId() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.atualizar(usuario("111")));
    }

    @Test
    public void alterarStatusAceitaApenasValoresValidos() throws Exception {
        Usuario salvo = controller.cadastrar(usuario("111"));

        controller.alterarStatus(salvo.getId(), "bloqueado");

        assertEquals("BLOQUEADO",
                controller.buscarPorId(salvo.getId()).getStatus());
        assertThrows(IllegalArgumentException.class,
                () -> controller.alterarStatus(salvo.getId(), "XYZ"));
        assertThrows(IllegalArgumentException.class,
                () -> controller.alterarStatus(salvo.getId(), null));
    }

    @Test
    public void exigeRepositorio() {
        assertThrows(IllegalArgumentException.class,
                () -> new UsuarioController(null));
    }
}
