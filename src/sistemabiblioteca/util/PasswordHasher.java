package sistemabiblioteca.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Codifica senhas com PBKDF2-HMAC-SHA256 e salt aleatório.
 *
 * Formato gravado: pbkdf2$iteracoes$salt$hash (Base64).
 * Nunca se guarda a senha em texto puro.
 */
public final class PasswordHasher {

    private static final String PREFIXO = "pbkdf2";
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 120_000;
    private static final int TAMANHO_SALT = 16;
    private static final int TAMANHO_HASH_BITS = 256;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private PasswordHasher() {
    }

    public static String codificar(String senha) {
        Validacao.exigirTexto(senha, "A senha é obrigatória.");

        byte[] salt = new byte[TAMANHO_SALT];
        ALEATORIO.nextBytes(salt);

        return montar(ITERACOES, salt, derivar(senha, salt, ITERACOES));
    }

    /** Codifica apenas se ainda não estiver codificada (evita hash duplo). */
    public static String proteger(String senha) {
        return estaCodificada(senha) ? senha : codificar(senha);
    }

    public static boolean estaCodificada(String valor) {
        return valor != null && valor.startsWith(PREFIXO + "$");
    }

    public static boolean confere(String senha, String codificada) {
        if (senha == null || !estaCodificada(codificada)) {
            return false;
        }

        String[] partes = codificada.split("\\$");

        if (partes.length != 4) {
            return false;
        }

        int iteracoes = Integer.parseInt(partes[1]);
        byte[] salt = Base64.getDecoder().decode(partes[2]);
        byte[] esperado = Base64.getDecoder().decode(partes[3]);

        return MessageDigest.isEqual(
                esperado,
                derivar(senha, salt, iteracoes)
        );
    }

    private static byte[] derivar(
            String senha, byte[] salt, int iteracoes) {

        KeySpec especificacao = new PBEKeySpec(
                senha.toCharArray(),
                salt,
                iteracoes,
                TAMANHO_HASH_BITS
        );

        try {
            return SecretKeyFactory.getInstance(ALGORITMO)
                    .generateSecret(especificacao)
                    .getEncoded();
        } catch (GeneralSecurityException erro) {
            throw new IllegalStateException(
                    "Não foi possível codificar a senha.", erro
            );
        }
    }

    private static String montar(
            int iteracoes, byte[] salt, byte[] hash) {

        Base64.Encoder base64 = Base64.getEncoder();

        return PREFIXO + "$" + iteracoes
                + "$" + base64.encodeToString(salt)
                + "$" + base64.encodeToString(hash);
    }
}
