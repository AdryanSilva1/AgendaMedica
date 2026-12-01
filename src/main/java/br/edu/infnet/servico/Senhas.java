package br.edu.infnet.servico;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Senhas {

    // Gera uma senha protegida para salvar no CSV
    public static String gerar(String senha) {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);

        return Base64.getEncoder().encodeToString(sal) + ":" + calcular(senha, sal);
    }

    // Gera o hash utilizando uma biblioteca do Java
    private static String calcular(String senha, byte[] sal) {
        try {
            PBEKeySpec chave = new PBEKeySpec(senha.toCharArray(), sal, 120000, 256);
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] resultado = fabrica.generateSecret(chave).getEncoded();

            return Base64.getEncoder().encodeToString(resultado);
        } catch (Exception erro) {
            throw new IllegalStateException(erro);
        }
    }

    // Confere se a senha esta correta
    public static boolean conferir(String senha, String hash) {
        try {
            String[] partes = hash.split(":");
            byte[] sal = Base64.getDecoder().decode(partes[0]);
            String resultado = calcular(senha, sal);

            return MessageDigest.isEqual(partes[1].getBytes(), resultado.getBytes());
        } catch (Exception erro) {
            return false;
        }
    }
}