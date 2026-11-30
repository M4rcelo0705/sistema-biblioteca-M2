package sistemabiblioteca.dao;

import sistemabiblioteca.excecao.NaoEncontradoException;
import sistemabiblioteca.factory.PoliticaEmprestimoFactory;
import sistemabiblioteca.model.Emprestimo;
import sistemabiblioteca.model.Livro;
import sistemabiblioteca.model.Usuario;
import sistemabiblioteca.repository.EmprestimoRepository;
import sistemabiblioteca.strategy.ContextoEmprestimo;
import sistemabiblioteca.strategy.PoliticaEmprestimo;
import sistemabiblioteca.util.Conexao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistência de empréstimos.
 *
 * A política (Strategy + Decorator) decide se o empréstimo é permitido;
 * o ExecutorTransacao cuida da transação; este DAO cuida só do SQL.
 */
public class EmprestimoDAO implements EmprestimoRepository {

    private final PoliticaEmprestimo politicaEmprestimo;
    private final ExecutorTransacao transacao;

    public EmprestimoDAO() {
        this(PoliticaEmprestimoFactory.criarPadrao());
    }

    public EmprestimoDAO(PoliticaEmprestimo politicaEmprestimo) {
        this(politicaEmprestimo, new ExecutorTransacao());
    }

    public EmprestimoDAO(
            PoliticaEmprestimo politicaEmprestimo,
            ExecutorTransacao transacao) {

        if (politicaEmprestimo == null) {
            throw new IllegalArgumentException(
                    "A política de empréstimo é obrigatória."
            );
        }

        this.politicaEmprestimo = politicaEmprestimo;
        this.transacao = transacao;
    }

    /** Dados da carteira lidos (e travados) durante o empréstimo. */
    private record DadosCarteira(
            long carteiraId,
            String statusUsuario,
            String statusCarteira,
            int quantidadeEmprestimos,
            int limiteEmprestimos) {
    }

    /** Ids lidos (e travados) durante a devolução. */
    private record DadosDevolucao(long livroId, long usuarioId) {
    }

    @Override
    public Emprestimo realizar(Emprestimo emprestimo)
            throws SQLException {

        return transacao.executar(
                conexao -> realizar(conexao, emprestimo)
        );
    }

    private Emprestimo realizar(
            Connection conexao,
            Emprestimo emprestimo) throws SQLException {

        long usuarioId = emprestimo.getUsuario().getId();
        long livroId = emprestimo.getLivro().getId();

        atualizarBloqueios(conexao);

        DadosCarteira carteira =
                buscarCarteiraTravada(conexao, usuarioId);

        int disponivel =
                buscarDisponibilidadeTravada(conexao, livroId);

        politicaEmprestimo.validar(
                criarContexto(carteira, disponivel, emprestimo)
        );

        inserir(conexao, emprestimo, usuarioId, livroId);
        baixarEstoque(conexao, livroId);
        registrarEmprestimoNaCarteira(
                conexao, carteira.carteiraId()
        );

        emprestimo.setStatus("ATIVO");

        return emprestimo;
    }

    private ContextoEmprestimo criarContexto(
            DadosCarteira carteira,
            int disponivel,
            Emprestimo emprestimo) {

        return new ContextoEmprestimo(
                carteira.statusUsuario(),
                carteira.statusCarteira(),
                carteira.quantidadeEmprestimos(),
                carteira.limiteEmprestimos(),
                disponivel,
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevistaDevolucao()
        );
    }

    private DadosCarteira buscarCarteiraTravada(
            Connection conexao,
            long usuarioId) throws SQLException {

        String sql =
                "SELECT u.status AS usuario_status, "
                + "c.id AS carteira_id, "
                + "c.status AS carteira_status, "
                + "c.quantidade_emprestimos, "
                + "c.limite_emprestimos "
                + "FROM usuario u "
                + "INNER JOIN carteira_biblioteca c "
                + "ON c.usuario_id = u.id "
                + "WHERE u.id = ? "
                + "FOR UPDATE";

        try (PreparedStatement comando =
                conexao.prepareStatement(sql)) {

            comando.setLong(1, usuarioId);

            try (ResultSet resultado = comando.executeQuery()) {

                if (!resultado.next()) {
                    throw new IllegalStateException(
                            "O usuário não possui carteira."
                    );
                }

                return new DadosCarteira(
                        resultado.getLong("carteira_id"),
                        resultado.getString("usuario_status"),
                        resultado.getString("carteira_status"),
                        resultado.getInt("quantidade_emprestimos"),
                        resultado.getInt("limite_emprestimos")
                );
            }
        }
    }

    private int buscarDisponibilidadeTravada(
            Connection conexao,
            long livroId) throws SQLException {

        String sql =
                "SELECT quantidade_disponivel "
                + "FROM livro "
                + "WHERE id = ? "
                + "FOR UPDATE";

        try (PreparedStatement comando =
                conexao.prepareStatement(sql)) {

            comando.setLong(1, livroId);

            try (ResultSet resultado = comando.executeQuery()) {

                if (!resultado.next()) {
                    throw new NaoEncontradoException(
                            "Livro não encontrado."
                    );
                }

                return resultado.getInt("quantidade_disponivel");
            }
        }
    }

    private void inserir(
            Connection conexao,
            Emprestimo emprestimo,
            long usuarioId,
            long livroId) throws SQLException {

        String sql =
                "INSERT INTO emprestimo "
                + "(data_emprestimo, "
                + "data_prevista_devolucao, "
                + "data_devolucao, status, observacao, "
                + "usuario_id, livro_id) "
                + "VALUES (?, ?, NULL, ?, ?, ?, ?)";

        try (PreparedStatement comando =
                conexao.prepareStatement(sql, new String[] {"id"})) {

            comando.setDate(
                    1, Date.valueOf(emprestimo.getDataEmprestimo())
            );
            comando.setDate(
                    2,
                    Date.valueOf(emprestimo.getDataPrevistaDevolucao())
            );
            comando.setString(3, "ATIVO");
            comando.setString(4, emprestimo.getObservacao());
            comando.setLong(5, usuarioId);
            comando.setLong(6, livroId);

            comando.executeUpdate();

            lerIdGerado(comando, emprestimo);
        }
    }

    private void lerIdGerado(
            PreparedStatement comando,
            Emprestimo emprestimo) throws SQLException {

        try (ResultSet resultado = comando.getGeneratedKeys()) {

            if (resultado.next()) {
                emprestimo.setId(resultado.getLong(1));
            }
        }
    }

    private void baixarEstoque(Connection conexao, long livroId)
            throws SQLException {

        atualizarPorId(
                conexao,
                "UPDATE livro "
                + "SET quantidade_disponivel = "
                + "quantidade_disponivel - 1 "
                + "WHERE id = ?",
                livroId
        );
    }

    private void registrarEmprestimoNaCarteira(
            Connection conexao,
            long carteiraId) throws SQLException {

        atualizarPorId(
                conexao,
                "UPDATE carteira_biblioteca "
                + "SET quantidade_emprestimos = "
                + "quantidade_emprestimos + 1, "
                + "data_ultima_atualizacao = CURRENT_DATE "
                + "WHERE id = ?",
                carteiraId
        );
    }

    @Override
    public void devolver(Long emprestimoId) throws SQLException {

        transacao.executar(conexao -> {
            devolver(conexao, emprestimoId);
            return null;
        });
    }

    private void devolver(Connection conexao, long emprestimoId)
            throws SQLException {

        DadosDevolucao dados =
                buscarEmprestimoAbertoTravado(conexao, emprestimoId);

        atualizarPorId(
                conexao,
                "UPDATE emprestimo "
                + "SET data_devolucao = CURRENT_DATE, "
                + "status = 'DEVOLVIDO' "
                + "WHERE id = ?",
                emprestimoId
        );

        atualizarPorId(
                conexao,
                "UPDATE livro "
                + "SET quantidade_disponivel = "
                + "LEAST(quantidade_total, "
                + "quantidade_disponivel + 1) "
                + "WHERE id = ?",
                dados.livroId()
        );

        atualizarPorId(
                conexao,
                "UPDATE carteira_biblioteca "
                + "SET quantidade_emprestimos = "
                + "GREATEST(0, "
                + "quantidade_emprestimos - 1), "
                + "data_ultima_atualizacao = CURRENT_DATE "
                + "WHERE usuario_id = ?",
                dados.usuarioId()
        );

        atualizarBloqueios(conexao);
    }

    private DadosDevolucao buscarEmprestimoAbertoTravado(
            Connection conexao,
            long emprestimoId) throws SQLException {

        String sql =
                "SELECT livro_id, usuario_id, "
                + "data_devolucao "
                + "FROM emprestimo "
                + "WHERE id = ? "
                + "FOR UPDATE";

        try (PreparedStatement comando =
                conexao.prepareStatement(sql)) {

            comando.setLong(1, emprestimoId);

            try (ResultSet resultado = comando.executeQuery()) {

                if (!resultado.next()) {
                    throw new NaoEncontradoException(
                            "Empréstimo não encontrado."
                    );
                }

                if (resultado.getDate("data_devolucao") != null) {
                    throw new IllegalStateException(
                            "Este empréstimo já foi devolvido."
                    );
                }

                return new DadosDevolucao(
                        resultado.getLong("livro_id"),
                        resultado.getLong("usuario_id")
                );
            }
        }
    }

    @Override
    public Emprestimo buscarPorId(Long id) throws SQLException {

        List<Emprestimo> encontrados = consultar(
                consultaCompleta() + " WHERE e.id = ?",
                id
        );

        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    @Override
    public List<Emprestimo> listarTodos() throws SQLException {

        return consultar(consultaCompleta() + " ORDER BY e.id DESC");
    }

    @Override
    public List<Emprestimo> listarPorUsuario(Long usuarioId)
            throws SQLException {

        return consultar(
                consultaCompleta()
                + " WHERE e.usuario_id = ? ORDER BY e.id DESC",
                usuarioId
        );
    }

    @Override
    public void atualizarBloqueios() throws SQLException {

        try (Connection conexao = Conexao.conectar()) {
            atualizarBloqueios(conexao);
        }
    }

    private void atualizarBloqueios(Connection conexao)
            throws SQLException {

        try (Statement comando = conexao.createStatement()) {
            comando.execute("CALL atualizar_bloqueios_por_atraso()");
        }
    }

    private void atualizarPorId(
            Connection conexao,
            String sql,
            long id) throws SQLException {

        try (PreparedStatement comando =
                conexao.prepareStatement(sql)) {

            comando.setLong(1, id);
            comando.executeUpdate();
        }
    }

    /** Executa uma consulta de empréstimos com zero ou um parâmetro. */
    private List<Emprestimo> consultar(String sql, Long... parametros)
            throws SQLException {

        List<Emprestimo> emprestimos = new ArrayList<>();

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement comando =
                    conexao.prepareStatement(sql)
        ) {
            for (int i = 0; i < parametros.length; i++) {
                comando.setLong(i + 1, parametros[i]);
            }

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    emprestimos.add(criarEmprestimo(resultado));
                }
            }
        }

        return emprestimos;
    }

    private String consultaCompleta() {

        return "SELECT "
                + "e.id AS emprestimo_id, "
                + "e.data_emprestimo, "
                + "e.data_prevista_devolucao, "
                + "e.data_devolucao, "
                + "e.status AS emprestimo_status, "
                + "e.observacao, "
                + "u.id AS usuario_id, "
                + "u.nome AS usuario_nome, "
                + "u.status AS usuario_status, "
                + "l.id AS livro_id, "
                + "l.titulo AS livro_titulo, "
                + "l.isbn AS livro_isbn, "
                + "l.quantidade_disponivel "
                + "FROM emprestimo e "
                + "INNER JOIN usuario u "
                + "ON u.id = e.usuario_id "
                + "INNER JOIN livro l "
                + "ON l.id = e.livro_id";
    }

    private Emprestimo criarEmprestimo(ResultSet resultado)
            throws SQLException {

        Emprestimo emprestimo = new Emprestimo();

        emprestimo.setId(resultado.getLong("emprestimo_id"));
        emprestimo.setDataEmprestimo(
                resultado.getDate("data_emprestimo").toLocalDate()
        );
        emprestimo.setDataPrevistaDevolucao(
                resultado.getDate("data_prevista_devolucao")
                        .toLocalDate()
        );

        Date dataDevolucao = resultado.getDate("data_devolucao");

        if (dataDevolucao != null) {
            emprestimo.setDataDevolucao(dataDevolucao.toLocalDate());
        }

        emprestimo.setStatus(resultado.getString("emprestimo_status"));
        emprestimo.setObservacao(resultado.getString("observacao"));
        emprestimo.setUsuario(criarUsuario(resultado));
        emprestimo.setLivro(criarLivro(resultado));

        return emprestimo;
    }

    private Usuario criarUsuario(ResultSet resultado)
            throws SQLException {

        Usuario usuario = new Usuario();

        usuario.setId(resultado.getLong("usuario_id"));
        usuario.setNome(resultado.getString("usuario_nome"));
        usuario.setStatus(resultado.getString("usuario_status"));

        return usuario;
    }

    private Livro criarLivro(ResultSet resultado)
            throws SQLException {

        Livro livro = new Livro();

        livro.setId(resultado.getLong("livro_id"));
        livro.setTitulo(resultado.getString("livro_titulo"));
        livro.setIsbn(resultado.getString("livro_isbn"));
        livro.setQuantidadeDisponivel(
                resultado.getInt("quantidade_disponivel")
        );

        return livro;
    }
}
