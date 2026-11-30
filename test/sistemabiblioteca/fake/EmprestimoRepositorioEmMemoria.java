package sistemabiblioteca.fake;

import sistemabiblioteca.excecao.NaoEncontradoException;
import sistemabiblioteca.model.CarteiraBiblioteca;
import sistemabiblioteca.model.Emprestimo;
import sistemabiblioteca.model.Livro;
import sistemabiblioteca.model.Usuario;
import sistemabiblioteca.repository.EmprestimoRepository;
import sistemabiblioteca.strategy.ContextoEmprestimo;
import sistemabiblioteca.strategy.PoliticaEmprestimo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Empréstimos em memória: reproduz as regras do EmprestimoDAO (política,
 * estoque e contador da carteira) para testar controllers e API sem banco.
 */
public class EmprestimoRepositorioEmMemoria
        implements EmprestimoRepository {

    private final UsuarioRepositorioEmMemoria usuarios;
    private final LivroRepositorioEmMemoria livros;
    private final CarteiraRepositorioEmMemoria carteiras;
    private final PoliticaEmprestimo politica;

    private final Map<Long, Emprestimo> dados = new LinkedHashMap<>();
    private long sequencia = 0;
    private int chamadasAtualizarBloqueios = 0;

    public EmprestimoRepositorioEmMemoria(
            UsuarioRepositorioEmMemoria usuarios,
            LivroRepositorioEmMemoria livros,
            CarteiraRepositorioEmMemoria carteiras,
            PoliticaEmprestimo politica) {

        this.usuarios = usuarios;
        this.livros = livros;
        this.carteiras = carteiras;
        this.politica = politica;
    }

    @Override
    public synchronized Emprestimo realizar(Emprestimo emprestimo) {

        Usuario usuario = usuarios.buscarPorId(
                emprestimo.getUsuario().getId()
        );
        CarteiraBiblioteca carteira = exigirCarteira(usuario);
        Livro livro = exigirLivro(emprestimo.getLivro().getId());

        politica.validar(new ContextoEmprestimo(
                usuario.getStatus(),
                carteira.getStatus(),
                carteira.getQuantidadeEmprestimos(),
                carteira.getLimiteEmprestimos(),
                livro.getQuantidadeDisponivel(),
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevistaDevolucao()
        ));

        emprestimo.setId(++sequencia);
        emprestimo.setUsuario(usuario);
        emprestimo.setLivro(livro);
        emprestimo.setStatus("ATIVO");
        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() - 1
        );
        carteira.setQuantidadeEmprestimos(
                carteira.getQuantidadeEmprestimos() + 1
        );
        dados.put(emprestimo.getId(), emprestimo);

        return emprestimo;
    }

    private CarteiraBiblioteca exigirCarteira(Usuario usuario) {

        CarteiraBiblioteca carteira = usuario == null
                ? null
                : carteiras.buscarPorUsuario(usuario.getId());

        if (carteira == null) {
            throw new IllegalStateException(
                    "O usuário não possui carteira."
            );
        }

        return carteira;
    }

    private Livro exigirLivro(Long id) {

        Livro livro = livros.buscarPorId(id);

        if (livro == null) {
            throw new NaoEncontradoException("Livro não encontrado.");
        }

        return livro;
    }

    @Override
    public synchronized void devolver(Long emprestimoId) {

        Emprestimo emprestimo = dados.get(emprestimoId);

        if (emprestimo == null) {
            throw new NaoEncontradoException(
                    "Empréstimo não encontrado."
            );
        }

        if (emprestimo.getDataDevolucao() != null) {
            throw new IllegalStateException(
                    "Este empréstimo já foi devolvido."
            );
        }

        emprestimo.setDataDevolucao(LocalDate.now());
        emprestimo.setStatus("DEVOLVIDO");
        emprestimo.getLivro().setQuantidadeDisponivel(
                emprestimo.getLivro().getQuantidadeDisponivel() + 1
        );
        carteiras.buscarPorUsuario(emprestimo.getUsuario().getId())
                .setQuantidadeEmprestimos(
                        carteiras.buscarPorUsuario(
                                emprestimo.getUsuario().getId()
                        ).getQuantidadeEmprestimos() - 1
                );
    }

    @Override
    public synchronized Emprestimo buscarPorId(Long id) {
        return dados.get(id);
    }

    @Override
    public synchronized List<Emprestimo> listarTodos() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public synchronized List<Emprestimo> listarPorUsuario(Long usuarioId) {
        return dados.values().stream()
                .filter(e -> e.getUsuario().getId().equals(usuarioId))
                .toList();
    }

    @Override
    public synchronized void atualizarBloqueios() {
        chamadasAtualizarBloqueios++;
    }

    public synchronized int chamadasAtualizarBloqueios() {
        return chamadasAtualizarBloqueios;
    }
}
