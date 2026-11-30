package sistemabiblioteca.builder;

import org.junit.Test;
import sistemabiblioteca.model.Emprestimo;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class EmprestimoBuilderTest {

    private EmprestimoBuilder construtorValido() {

        LocalDate hoje = LocalDate.now();

        return new EmprestimoBuilder()
                .comUsuarioId(1L)
                .comLivroId(2L)
                .comDataEmprestimo(hoje)
                .comDataPrevistaDevolucao(hoje.plusDays(7));
    }

    @Test
    public void constroiEmprestimoComOsDadosInformados() {
        Emprestimo emprestimo = construtorValido()
                .comObservacao("retirada no balcão")
                .construir();

        assertEquals(Long.valueOf(1), emprestimo.getUsuario().getId());
        assertEquals(Long.valueOf(2), emprestimo.getLivro().getId());
        assertEquals("retirada no balcão", emprestimo.getObservacao());
        assertEquals(LocalDate.now().plusDays(7),
                emprestimo.getDataPrevistaDevolucao());
    }

    @Test
    public void statusPadraoEAtivo() {
        assertEquals("ATIVO", construtorValido().construir().getStatus());
    }

    @Test
    public void permiteInformarOStatus() {
        Emprestimo emprestimo =
                construtorValido().comStatus("ATRASADO").construir();

        assertEquals("ATRASADO", emprestimo.getStatus());
    }

    @Test
    public void exigeUsuarioValido() {
        assertThrows(IllegalStateException.class, () ->
                construtorValido().comUsuarioId(null).construir());
        assertThrows(IllegalStateException.class, () ->
                construtorValido().comUsuarioId(0L).construir());
    }

    @Test
    public void exigeLivroValido() {
        assertThrows(IllegalStateException.class, () ->
                construtorValido().comLivroId(null).construir());
        assertThrows(IllegalStateException.class, () ->
                construtorValido().comLivroId(-5L).construir());
    }

    @Test
    public void exigeAsDatas() {
        assertThrows(IllegalStateException.class, () ->
                construtorValido().comDataEmprestimo(null).construir());
        assertThrows(IllegalStateException.class, () ->
                construtorValido().comDataPrevistaDevolucao(null)
                        .construir());
    }
}
