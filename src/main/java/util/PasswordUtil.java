package util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {

    private static final int ITERACIONES = 600000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String generarHash(char[] password) throws GeneralSecurityException {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("La contrasena es obligatoria.");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = derivar(password, salt, ITERACIONES);
        try {
            return "PBKDF2$" + ITERACIONES + "$" + Base64.getEncoder().encodeToString(salt)
                    + "$" + Base64.getEncoder().encodeToString(hash);
        } finally {
            Arrays.fill(hash, (byte) 0);
        }
    }

    public static boolean verificar(char[] password, String almacenado) throws GeneralSecurityException {
        if (password == null || almacenado == null) {
            return false;
        }
        try {
            String[] partes = almacenado.split("\\$", -1);
            if (partes.length != 4 || !"PBKDF2".equals(partes[0])) {
                return false;
            }
            int iteraciones = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            if (iteraciones < 600000 || iteraciones > 2000000 || salt.length != 16 || esperado.length != 32) {
                return false;
            }
            byte[] obtenido = derivar(password, salt, iteraciones);
            try {
                return MessageDigest.isEqual(esperado, obtenido);
            } finally {
                Arrays.fill(obtenido, (byte) 0);
            }
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(char[] password, byte[] salt, int iteraciones) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iteraciones, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
