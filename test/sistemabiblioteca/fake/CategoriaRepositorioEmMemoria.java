package sistemabiblioteca.fake;

import sistemabiblioteca.model.Categoria;
import sistemabiblioteca.repository.CategoriaRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Repositório de categorias em memória, para testes sem banco. */
public class CategoriaRepositorioEmMemoria
        implements CategoriaRepository {

    private final Map<Long, Categoria> dados = new LinkedHashMap<>();
    private long sequencia = 0;

    @Override
    public synchronized Categoria cadastrar(Categoria categoria) {
        categoria.setId(++sequencia);
        dados.put(categoria.getId(), categoria);
        return categoria;
    }

    @Override
    public synchronized Categoria buscarPorId(Long id) {
        return dados.get(id);
    }

    @Override
    public synchronized Categoria buscarPorCodigo(String codigo) {
        return dados.values().stream()
                .filter(c -> c.getCodigo().equals(codigo))
                .findFirst()
                .orElse(null);
    }

    @Override
    public synchronized Categoria buscarPorNome(String nome) {
        return dados.values().stream()
                .filter(c -> c.getNome().equals(nome))
                .findFirst()
                .orElse(null);
    }

    @Override
    public synchronized List<Categoria> listarTodas() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public synchronized void atualizar(Categoria categoria) {
        dados.put(categoria.getId(), categoria);
    }

    @Override
    public synchronized void alterarStatus(Long id, String status) {
        dados.get(id).setStatus(status);
    }
}
