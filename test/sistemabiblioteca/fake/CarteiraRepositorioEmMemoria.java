package sistemabiblioteca.fake;

import sistemabiblioteca.model.CarteiraBiblioteca;
import sistemabiblioteca.repository.CarteiraRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Repositório de carteiras em memória, para testes sem banco. */
public class CarteiraRepositorioEmMemoria implements CarteiraRepository {

    private final Map<Long, CarteiraBiblioteca> dados =
            new LinkedHashMap<>();
    private long sequencia = 0;

    @Override
    public synchronized CarteiraBiblioteca cadastrar(
            CarteiraBiblioteca carteira) {

        carteira.setId(++sequencia);
        dados.put(carteira.getId(), carteira);
        return carteira;
    }

    @Override
    public synchronized CarteiraBiblioteca buscarPorId(Long id) {
        return dados.get(id);
    }

    @Override
    public synchronized CarteiraBiblioteca buscarPorUsuario(
            Long usuarioId) {

        return dados.values().stream()
                .filter(c -> c.getUsuario().getId().equals(usuarioId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public synchronized List<CarteiraBiblioteca> listarTodas() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public synchronized void atualizar(CarteiraBiblioteca carteira) {
        dados.put(carteira.getId(), carteira);
    }

    @Override
    public synchronized void alterarStatus(Long id, String status) {
        dados.get(id).setStatus(status);
    }
}
