package sistemabiblioteca.rest;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Leitura e escrita de JSON sem bibliotecas externas.
 *
 * Tipos produzidos na leitura: Map, List, String, Long, Double,
 * Boolean e null.
 */
public final class JsonCodec {

    private static final int PROFUNDIDADE_MAXIMA = 32;

    private JsonCodec() {
    }

    public static String escrever(Object valor) {

        StringBuilder saida = new StringBuilder();
        escrever(valor, saida);

        return saida.toString();
    }

    public static Object ler(String json) {
        return new Leitor(json).lerDocumento();
    }

    // ---------------------------------------------------------- escrita

    private static void escrever(Object valor, StringBuilder saida) {

        if (valor == null) {
            saida.append("null");
            return;
        }

        if (valor instanceof Map<?, ?> mapa) {
            escreverObjeto(mapa, saida);
            return;
        }

        if (valor instanceof Collection<?> colecao) {
            escreverLista(colecao, saida);
            return;
        }

        if (valor instanceof Number || valor instanceof Boolean) {
            saida.append(valor);
            return;
        }

        escreverTexto(valor.toString(), saida);
    }

    private static void escreverObjeto(
            Map<?, ?> mapa, StringBuilder saida) {

        saida.append('{');

        String separador = "";

        for (Map.Entry<?, ?> campo : mapa.entrySet()) {
            saida.append(separador);
            escreverTexto(String.valueOf(campo.getKey()), saida);
            saida.append(':');
            escrever(campo.getValue(), saida);
            separador = ",";
        }

        saida.append('}');
    }

    private static void escreverLista(
            Collection<?> colecao, StringBuilder saida) {

        saida.append('[');

        String separador = "";

        for (Object item : colecao) {
            saida.append(separador);
            escrever(item, saida);
            separador = ",";
        }

        saida.append(']');
    }

    private static void escreverTexto(String texto, StringBuilder saida) {

        saida.append('"');

        for (char caractere : texto.toCharArray()) {
            escreverCaractere(caractere, saida);
        }

        saida.append('"');
    }

    private static void escreverCaractere(
            char caractere, StringBuilder saida) {

        switch (caractere) {
            case '"' -> saida.append("\\\"");
            case '\\' -> saida.append("\\\\");
            case '\n' -> saida.append("\\n");
            case '\r' -> saida.append("\\r");
            case '\t' -> saida.append("\\t");
            case '\b' -> saida.append("\\b");
            case '\f' -> saida.append("\\f");
            default -> escreverComum(caractere, saida);
        }
    }

    private static void escreverComum(
            char caractere, StringBuilder saida) {

        if (caractere < 0x20) {
            saida.append(String.format("\\u%04x", (int) caractere));
            return;
        }

        saida.append(caractere);
    }

    // ----------------------------------------------------------- leitura

    private static final class Leitor {

        private final String texto;
        private int posicao;
        private int profundidade;

        Leitor(String texto) {
            this.texto = texto == null ? "" : texto;
        }

        Object lerDocumento() {

            Object valor = lerValor();
            pularEspacos();

            if (posicao != texto.length()) {
                throw erro("Conteúdo inesperado após o JSON.");
            }

            return valor;
        }

        private Object lerValor() {

            pularEspacos();

            if (posicao >= texto.length()) {
                throw erro("JSON incompleto.");
            }

            char atual = texto.charAt(posicao);

            return switch (atual) {
                case '{' -> lerObjeto();
                case '[' -> lerLista();
                case '"' -> lerTexto();
                case 't' -> lerLiteral("true", Boolean.TRUE);
                case 'f' -> lerLiteral("false", Boolean.FALSE);
                case 'n' -> lerLiteral("null", null);
                default -> lerNumero();
            };
        }

        private Map<String, Object> lerObjeto() {

            entrar();
            Map<String, Object> objeto = new LinkedHashMap<>();
            posicao++;
            pularEspacos();

            if (consumirSe('}')) {
                sair();
                return objeto;
            }

            do {
                pularEspacos();
                String chave = lerChave();
                pularEspacos();
                exigir(':');
                objeto.put(chave, lerValor());
                pularEspacos();
            } while (consumirSe(','));

            exigir('}');
            sair();

            return objeto;
        }

        private String lerChave() {

            if (posicao >= texto.length()
                    || texto.charAt(posicao) != '"') {
                throw erro("Esperava o nome de um campo.");
            }

            return lerTexto();
        }

        private List<Object> lerLista() {

            entrar();
            List<Object> lista = new ArrayList<>();
            posicao++;
            pularEspacos();

            if (consumirSe(']')) {
                sair();
                return lista;
            }

            do {
                lista.add(lerValor());
                pularEspacos();
            } while (consumirSe(','));

            exigir(']');
            sair();

            return lista;
        }

        private String lerTexto() {

            StringBuilder saida = new StringBuilder();
            posicao++;

            while (posicao < texto.length()) {
                char atual = texto.charAt(posicao++);

                if (atual == '"') {
                    return saida.toString();
                }

                saida.append(
                        atual == '\\' ? lerEscape() : atual
                );
            }

            throw erro("Texto sem aspas de fechamento.");
        }

        private char lerEscape() {

            if (posicao >= texto.length()) {
                throw erro("Sequência de escape incompleta.");
            }

            char codigo = texto.charAt(posicao++);

            return switch (codigo) {
                case '"', '\\', '/' -> codigo;
                case 'n' -> '\n';
                case 'r' -> '\r';
                case 't' -> '\t';
                case 'b' -> '\b';
                case 'f' -> '\f';
                case 'u' -> lerUnicode();
                default -> throw erro("Escape inválido.");
            };
        }

        private char lerUnicode() {

            if (posicao + 4 > texto.length()) {
                throw erro("Escape unicode incompleto.");
            }

            String hexa = texto.substring(posicao, posicao + 4);
            posicao += 4;

            try {
                return (char) Integer.parseInt(hexa, 16);
            } catch (NumberFormatException erro) {
                throw erro("Escape unicode inválido.");
            }
        }

        private Object lerLiteral(String literal, Object valor) {

            if (!texto.startsWith(literal, posicao)) {
                throw erro("Valor inválido.");
            }

            posicao += literal.length();

            return valor;
        }

        private Object lerNumero() {

            int inicio = posicao;

            while (posicao < texto.length()
                    && "+-0123456789.eE".indexOf(
                            texto.charAt(posicao)) >= 0) {
                posicao++;
            }

            String numero = texto.substring(inicio, posicao);

            if (numero.isEmpty()) {
                throw erro("Valor inválido.");
            }

            return converterNumero(numero);
        }

        private Object converterNumero(String numero) {

            try {
                boolean decimal = numero.contains(".")
                        || numero.contains("e")
                        || numero.contains("E");

                return decimal
                        ? (Object) Double.valueOf(numero)
                        : (Object) Long.valueOf(numero);

            } catch (NumberFormatException erro) {
                throw erro("Número inválido.");
            }
        }

        private void pularEspacos() {
            while (posicao < texto.length()
                    && Character.isWhitespace(texto.charAt(posicao))) {
                posicao++;
            }
        }

        private boolean consumirSe(char esperado) {

            if (posicao < texto.length()
                    && texto.charAt(posicao) == esperado) {
                posicao++;
                return true;
            }

            return false;
        }

        private void exigir(char esperado) {
            if (!consumirSe(esperado)) {
                throw erro("Esperava '" + esperado + "'.");
            }
        }

        private void entrar() {
            if (++profundidade > PROFUNDIDADE_MAXIMA) {
                throw erro("JSON aninhado demais.");
            }
        }

        private void sair() {
            profundidade--;
        }

        private JsonInvalidoException erro(String mensagem) {
            return new JsonInvalidoException(
                    "JSON inválido: " + mensagem
            );
        }
    }
}
