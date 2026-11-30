package sistemabiblioteca.suporte;

/**
 * Complementa o org.junit.Assert com a verificação "não lança exceção"
 * (que só existe no JUnit 5).
 */
public final class Afirmacoes {

    @FunctionalInterface
    public interface Execucao {

        void executar() throws Throwable;
    }

    private Afirmacoes() {
    }

    public static void assertDoesNotThrow(Execucao execucao) {

        try {
            execucao.executar();
        } catch (Throwable erro) {
            throw new AssertionError(
                    "Não deveria lançar exceção, mas lançou: " + erro,
                    erro
            );
        }
    }
}
