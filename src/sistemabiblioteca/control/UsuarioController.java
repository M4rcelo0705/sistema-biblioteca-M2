package sistemabiblioteca.control;

import sistemabiblioteca.dao.UsuarioDAO;
import sistemabiblioteca.excecao.ConflitoException;
import sistemabiblioteca.model.Usuario;
import sistemabiblioteca.repository.UsuarioRepository;
import sistemabiblioteca.util.PasswordHasher;
import sistemabiblioteca.util.Validacao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class UsuarioController {

    private static final Set<String> STATUS_PERMITIDOS =
            Set.of("ATIVO", "INATIVO", "BLOQUEADO");

    private final UsuarioRepository repositorio;

    public UsuarioController() {
        this(new UsuarioDAO());
    }

    public UsuarioController(UsuarioRepository repositorio) {
        Validacao.exigirNaoNulo(
                repositorio, "O repositório de usuários é obrigatório."
        );
        this.repositorio = repositorio;
    }

    public Usuario cadastrar(Usuario usuario) throws SQLException {

        validarUsuario(usuario);

        if (repositorio.buscarPorCpf(usuario.getCpf()) != null) {
            throw new ConflitoException(
                    "Já existe um usuário cadastrado com esse CPF."
            );
        }

        preencherPadroes(usuario);
        usuario.setSenha(PasswordHasher.proteger(usuario.getSenha()));

        return repositorio.cadastrar(usuario);
    }

    public Usuario buscarPorId(Long id) throws SQLException {

        Validacao.exigirIdValido(id, "O ID do usuário é inválido.");

        return repositorio.buscarPorId(id);
    }

    public List<Usuario> listarTodos() throws SQLException {
        return repositorio.listarTodos();
    }

    public void atualizar(Usuario usuario) throws SQLException {

        Validacao.exigirNaoNulo(
                usuario, "O usuário não pode ser nulo."
        );
        Validacao.exigirNaoNulo(
                usuario.getId(), "O usuário precisa possuir um ID."
        );

        validarUsuario(usuario);
        usuario.setSenha(PasswordHasher.proteger(usuario.getSenha()));

        repositorio.atualizar(usuario);
    }

    public void alterarStatus(Long id, String status)
            throws SQLException {

        Validacao.exigir(
                status != null
                        && STATUS_PERMITIDOS.contains(
                                status.toUpperCase()),
                "Status de usuário inválido."
        );

        repositorio.alterarStatus(id, status.toUpperCase());
    }

    private void preencherPadroes(Usuario usuario) {

        if (usuario.getDataCadastro() == null) {
            usuario.setDataCadastro(LocalDate.now());
        }

        if (usuario.getStatus() == null
                || usuario.getStatus().isBlank()) {
            usuario.setStatus("ATIVO");
        }
    }

    private void validarUsuario(Usuario usuario) {

        Validacao.exigirNaoNulo(
                usuario, "O usuário não pode ser nulo."
        );
        Validacao.exigirTexto(
                usuario.getNome(), "O nome é obrigatório."
        );
        Validacao.exigirTexto(
                usuario.getEmail(), "O e-mail é obrigatório."
        );
        Validacao.exigirTexto(
                usuario.getCpf(), "O CPF é obrigatório."
        );
        Validacao.exigirTexto(
                usuario.getSenha(), "A senha é obrigatória."
        );
    }
}
