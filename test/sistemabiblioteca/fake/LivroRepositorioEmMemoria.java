package sistemabiblioteca.fake;

import sistemabiblioteca.model.Livro;
import sistemabiblioteca.repository.LivroRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Repositório de livros em memória, para testes sem banco. */
public class LivroRepositorioEmMemoria implements LivroRepository {

    private final Map<Long, Livro> dados = new LinkedHashMap<>();
    private long sequencia = 0;

    @Override
    public synchronized Livro cadastrar(Livro livro) {
        livro.setId(++sequencia);
        dados.put(livro.getId(), livro);
        return livro;
    }

    @Override
    public synchronized Livro buscarPorId(Long id) {
        return dados.get(id);
    }

    @Override
    public synchronized Livro buscarPorIsbn(String isbn) {
        return dados.values().stream()
                .filter(l -> l.getIsbn().equals(isbn))
                .findFirst()
                .orElse(null);
    }

    @Override
    public synchronized List<Livro> listarTodos() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public synchronized List<Livro> listarDisponiveis() {
        return dados.values().stream()
                .filter(Livro::verificarDisponibilidade)
                .toList();
    }

    @Override
    public synchronized void atualizar(Livro livro) {
        dados.put(livro.getId(), livro);
    }
}
