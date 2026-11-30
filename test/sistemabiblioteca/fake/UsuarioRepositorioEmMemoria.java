package sistemabiblioteca.fake;

import sistemabiblioteca.model.Usuario;
import sistemabiblioteca.repository.UsuarioRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Repositório de usuários em memória, para testes sem banco. */
public class UsuarioRepositorioEmMemoria implements UsuarioRepository {

    private final Map<Long, Usuario> dados = new LinkedHashMap<>();
    private long sequencia = 0;

    @Override
    public synchronized Usuario cadastrar(Usuario usuario) {
        usuario.setId(++sequencia);
        dados.put(usuario.getId(), usuario);
        return usuario;
    }

    @Override
    public synchronized Usuario buscarPorId(Long id) {
        return dados.get(id);
    }

    @Override
    public synchronized Usuario buscarPorCpf(String cpf) {
        return dados.values().stream()
                .filter(u -> u.getCpf().equals(cpf))
                .findFirst()
                .orElse(null);
    }

    @Override
    public synchronized List<Usuario> listarTodos() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public synchronized void atualizar(Usuario usuario) {
        dados.put(usuario.getId(), usuario);
    }

    @Override
    public synchronized void alterarStatus(Long id, String status) {
        dados.get(id).setStatus(status);
    }
}
