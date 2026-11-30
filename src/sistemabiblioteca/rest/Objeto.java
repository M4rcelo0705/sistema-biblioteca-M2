package sistemabiblioteca.rest;

import java.util.LinkedHashMap;
import java.util.Map;

/** Construtor fluente de objetos JSON (mantém a ordem dos campos). */
public final class Objeto {

    private final Map<String, Object> campos = new LinkedHashMap<>();

    private Objeto() {
    }

    public static Objeto novo() {
        return new Objeto();
    }

    public Objeto com(String nome, Object valor) {
        campos.put(nome, valor);
        return this;
    }

    public Map<String, Object> construir() {
        return campos;
    }
}
