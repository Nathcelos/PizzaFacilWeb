
package com.nathalia.ProjPizzariaWeb2.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Classe utilitária responsável pela geração e verificação de senhas.
 * <p>
 * Utiliza o algoritmo PBKDF2 com HMAC-SHA256 para derivar hashes de senha,
 * combinando a senha informada com um salt aleatório. Também permite verificar
 * senhas armazenadas anteriormente em texto puro, mantendo compatibilidade
 * com registros antigos do banco de dados.
 *
 * @author Nathalia
 */
public class Senha {

    /**
     * Gera uma representação segura da senha informada.
     * <p>
     * Cria um salt aleatório de 16 bytes utilizando {@link SecureRandom},
     * calcula o hash da senha por meio do algoritmo PBKDF2 e codifica
     * o salt e o resultado em Base64.
     * <p>
     * O resultado é armazenado no formato:
     * {@code pbkdf2:salt:hash}.
     *
     * @param senha senha original que será processada
     * @return representação da senha contendo o identificador do algoritmo,
     *         o salt e o hash codificados em Base64
     */
    public static String gerar(String senha) {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        Base64.Encoder base64 = Base64.getEncoder();
        return "pbkdf2:" + base64.encodeToString(sal) + ":"
                + base64.encodeToString(calcular(senha, sal));
    }

    /**
     * Verifica se uma senha informada corresponde à senha armazenada.
     * <p>
     * Quando o valor armazenado não possui o prefixo {@code pbkdf2:},
     * realiza uma comparação direta, permitindo a verificação de senhas
     * antigas armazenadas em texto puro.
     * <p>
     * Para senhas no formato PBKDF2, recupera o salt e o hash armazenados,
     * calcula novamente o hash da senha digitada e compara os resultados
     * utilizando {@link MessageDigest#isEqual(byte[], byte[])},
     * que realiza a comparação em tempo constante em relação ao conteúdo
     * dos arrays.
     *
     * @param digitada senha informada pelo usuário
     * @param salva representação da senha armazenada no banco de dados
     * @return {@code true} se a senha informada corresponder à armazenada;
     *         {@code false} caso contrário
     */
    public static boolean conferir(String digitada, String salva) {
        if (!salva.startsWith("pbkdf2:")) {
            return salva.equals(digitada); // senhas antigas do banco
        }
        String[] partes = salva.split(":");
        Base64.Decoder base64 = Base64.getDecoder();
        return MessageDigest.isEqual(base64.decode(partes[2]),
                calcular(digitada, base64.decode(partes[1])));
    }

    /**
     * Calcula o hash de uma senha utilizando PBKDF2 com HMAC-SHA256.
     * <p>
     * Utiliza 100.000 iterações e gera uma chave derivada de 256 bits,
     * combinando a senha informada com o salt recebido.
     *
     * @param senha senha que será processada
     * @param sal salt utilizado no cálculo do hash
     * @return bytes correspondentes ao hash derivado da senha
     * @throws IllegalStateException se ocorrer uma falha durante
     *         a execução do algoritmo criptográfico
     */
    private static byte[] calcular(String senha, byte[] sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), sal, 100000, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}