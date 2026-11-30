package sistemabiblioteca.rest;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Associa (método HTTP + padrão de caminho) a um manipulador.
 *
 * Padrões aceitam variáveis: "/{id}/devolucao". Caminho conhecido com
 * método errado gera 405; caminho desconhecido gera 404.
 */
public class Roteador {

    @FunctionalInterface
    public interface Manipulador {

        Resposta tratar(Requisicao requisicao) throws SQLException;
    }

    private record Rota(
            String metodo,
            List<String> padrao,
            Manipulador manipulador) {

        Map<String, String> casar(List<String> segmentos) {

            if (padrao.size() != segmentos.size()) {
                return null;
            }

            Map<String, String> variaveis = new HashMap<>();

            for (int i = 0; i < padrao.size(); i++) {
                if (!casarSegmento(
                        padrao.get(i), segmentos.get(i), variaveis)) {
                    return null;
                }
            }

            return variaveis;
        }

        private boolean casarSegmento(
                String modelo,
                String real,
                Map<String, String> variaveis) {

            if (modelo.startsWith("{") && modelo.endsWith("}")) {
                variaveis.put(
                        modelo.substring(1, modelo.length() - 1),
                        real
                );
                return true;
            }

            return modelo.equals(real);
        }
    }

    private final List<Rota> rotas = new ArrayList<>();

    public Roteador rota(
            String metodo, String padrao, Manipulador manipulador) {

        rotas.add(new Rota(metodo, dividir(padrao), manipulador));

        return this;
    }

    public Resposta despachar(Requisicao requisicao)
            throws SQLException {

        Set<String> metodosDoCaminho = new TreeSet<>();

        for (Rota rota : rotas) {
            Map<String, String> variaveis =
                    rota.casar(requisicao.segmentos());

            if (variaveis == null) {
                continue;
            }

            if (rota.metodo().equals(requisicao.metodo())) {
                return rota.manipulador().tratar(
                        requisicao.comVariaveis(variaveis)
                );
            }

            metodosDoCaminho.add(rota.metodo());
        }

        return metodosDoCaminho.isEmpty()
                ? Resposta.erro(404, "Recurso não encontrado.")
                : Resposta.metodoNaoPermitido(metodosDoCaminho);
    }

    public static List<String> dividir(String caminho) {

        List<String> segmentos = new ArrayList<>();

        for (String parte : caminho.split("/")) {
            if (!parte.isEmpty()) {
                segmentos.add(parte);
            }
        }

        return segmentos;
    }
}
