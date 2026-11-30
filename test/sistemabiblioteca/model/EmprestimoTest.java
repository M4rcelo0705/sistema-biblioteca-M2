package sistemabiblioteca.model;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class EmprestimoTest {

    private Usuario usuario(String status) {
        Usuario usuario = new Usuario();
        usuario.setStatus(status);
        return usuario;
    }

    private Livro livro(int disponivel) {
        Livro livro = new Livro();
        livro.setQuantidadeTotal(5);
        livro.setQuantidadeDisponivel(disponivel);
        return livro;
    }

    private Emprestimo emprestimo(Usuario usuario, Livro livro) {
        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setUsuario(usuario);
        emprestimo.setLivro(livro);
        return emprestimo;
    }

    @Test
    public void realizarAtivaOEmprestimoEBaixaOEstoque() {
        Livro livro = livro(2);
        Usuario usuario = usuario("ATIVO");
        Emprestimo emprestimo = emprestimo(usuario, livro);

        emprestimo.realizar();

        assertEquals("ATIVO", emprestimo.getStatus());
        assertEquals(LocalDate.now(), emprestimo.getDataEmprestimo());
        assertEquals(1, livro.getQuantidadeDisponivel());
        assertTrue(usuario.consultarEmprestimos().contains(emprestimo));
    }

    @Test
    public void realizarExigeUsuario() {
        Emprestimo emprestimo = emprestimo(null, livro(1));

        assertThrows(IllegalStateException.class, emprestimo::realizar);
    }

    @Test
    public void realizarExigeLivro() {
        Emprestimo emprestimo = emprestimo(usuario("ATIVO"), null);

        assertThrows(IllegalStateException.class, emprestimo::realizar);
    }

    @Test
    public void realizarRecusaUsuarioBloqueado() {
        Emprestimo emprestimo = emprestimo(usuario("BLOQUEADO"), livro(1));

        assertThrows(IllegalStateException.class, emprestimo::realizar);
    }

    @Test
    public void devolverRegistraDataStatusEEstoque() {
        Livro livro = livro(1);
        Emprestimo emprestimo = emprestimo(usuario("ATIVO"), livro);

        emprestimo.devolver();

        assertEquals("DEVOLVIDO", emprestimo.getStatus());
        assertNotNull(emprestimo.getDataDevolucao());
        assertEquals(2, livro.getQuantidadeDisponivel());
    }

    @Test
    public void naoPermiteDevolverDuasVezes() {
        Emprestimo emprestimo = emprestimo(usuario("ATIVO"), livro(1));
        emprestimo.devolver();

        assertThrows(IllegalStateException.class, emprestimo::devolver);
    }

    @Test
    public void estaAtrasadoQuandoPrazoVenceuESemDevolucao() {
        Emprestimo emprestimo = emprestimo(usuario("ATIVO"), livro(1));
        emprestimo.setDataPrevistaDevolucao(LocalDate.now().minusDays(1));

        assertTrue(emprestimo.estaAtrasado());
    }

    @Test
    public void naoEstaAtrasadoDentroDoPrazoOuDevolvido() {
        Emprestimo noPrazo = emprestimo(usuario("ATIVO"), livro(1));
        noPrazo.setDataPrevistaDevolucao(LocalDate.now().plusDays(3));

        Emprestimo devolvido = emprestimo(usuario("ATIVO"), livro(1));
        devolvido.setDataPrevistaDevolucao(LocalDate.now().minusDays(3));
        devolvido.setDataDevolucao(LocalDate.now());

        assertFalse(noPrazo.estaAtrasado());
        assertFalse(devolvido.estaAtrasado());
    }

    @Test
    public void atrasoMarcaEmprestimoEBloqueiaUsuarioAtivo() {
        Usuario usuario = usuario("ATIVO");
        Emprestimo emprestimo = emprestimo(usuario, livro(1));
        emprestimo.setDataPrevistaDevolucao(LocalDate.now().minusDays(2));

        emprestimo.atualizarStatusPorAtraso();

        assertEquals("ATRASADO", emprestimo.getStatus());
        assertEquals("BLOQUEADO", usuario.getStatus());
    }

    @Test
    public void atrasoNaoDesbloqueiaNemAlteraUsuarioInativo() {
        Usuario usuario = usuario("INATIVO");
        Emprestimo emprestimo = emprestimo(usuario, livro(1));
        emprestimo.setDataPrevistaDevolucao(LocalDate.now().minusDays(2));

        emprestimo.atualizarStatusPorAtraso();

        assertEquals("INATIVO", usuario.getStatus());
    }
}
