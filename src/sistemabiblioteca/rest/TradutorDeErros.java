package sistemabiblioteca.rest;

import sistemabiblioteca.excecao.ConflitoException;
import sistemabiblioteca.excecao.NaoEncontradoException;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Traduz exceções do sistema em respostas HTTP.
 *
 * 400 entrada inválida | 404 não encontrado | 409 conflito |
 * 413 corpo grande | 415 mídia | 422 regra de negócio | 500 erro interno.
 */
public final class TradutorDeErros {

    private static final Logger LOG =
            Logger.getLogger(TradutorDeErros.class.getName());

    private static final String VIOLACAO_UNICIDADE = "23505";
    private static final String VIOLACAO_CHAVE_ESTRANGEIRA = "23503";

    private TradutorDeErros() {
    }

    public static Resposta traduzir(Exception erro) {

        if (erro instanceof ConflitoException) {
            return Resposta.erro(409, erro.getMessage());
        }

        if (erro instanceof NaoEncontradoException) {
            return Resposta.erro(404, erro.getMessage());
        }

        if (erro instanceof SQLException sql) {
            return traduzirSql(sql);
        }

        return traduzirOutros(erro);
    }

    private static Resposta traduzirOutros(Exception erro) {

        if (erro instanceof IllegalArgumentException) {
            return Resposta.erro(400, erro.getMessage());
        }

        if (erro instanceof IllegalStateException) {
            return Resposta.erro(422, erro.getMessage());
        }

        if (erro instanceof CorpoGrandeException) {
            return Resposta.erro(413, erro.getMessage());
        }

        if (erro instanceof MidiaNaoSuportadaException) {
            return Resposta.erro(415, erro.getMessage());
        }

        return erroInterno(erro);
    }

    private static Resposta traduzirSql(SQLException erro) {

        String estado = erro.getSQLState();

        if (VIOLACAO_UNICIDADE.equals(estado)) {
            return Resposta.erro(
                    409, "Já existe um registro com esses dados."
            );
        }

        if (VIOLACAO_CHAVE_ESTRANGEIRA.equals(estado)) {
            return Resposta.erro(
                    409, "A operação viola um relacionamento."
            );
        }

        return erroInterno(erro);
    }

    /** Não expõe detalhes internos ao cliente; registra no log. */
    private static Resposta erroInterno(Exception erro) {

        LOG.log(Level.SEVERE, "Erro interno na API", erro);

        return Resposta.erro(500, "Erro interno do servidor.");
    }
}
