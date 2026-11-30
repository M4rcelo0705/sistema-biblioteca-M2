package sistemabiblioteca.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UsuarioTest {

    @Test
    public void usuarioBloqueadoEReconhecidoSemDiferenciarMaiusculas() {
        Usuario usuario = new Usuario();

        usuario.setStatus("bloqueado");

        assertTrue(usuario.estaBloqueado());
    }

    @Test
    public void usuarioAtivoNaoEstaBloqueado() {
        Usuario usuario = new Usuario();

        usuario.setStatus("ATIVO");

        assertFalse(usuario.estaBloqueado());
    }

    @Test
    public void guardaOsEmprestimosDoUsuario() {
        Usuario usuario = new Usuario();
        Emprestimo emprestimo = new Emprestimo();

        usuario.adicionarEmprestimo(emprestimo);

        assertEquals(1, usuario.consultarEmprestimos().size());
    }
}
