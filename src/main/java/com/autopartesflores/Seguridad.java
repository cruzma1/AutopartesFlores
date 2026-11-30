package com.autopartesflores;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Almacena un hash con sal aleatoria; no conserva la contraseña original. */
public final class Seguridad {
    private static final int ITERACIONES = 600_000;
    private Seguridad() {}

    public static String crearHash(char[] clave) {
        if (clave.length < 8) throw new IllegalArgumentException("Usa al menos 8 caracteres.");
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal) + ":" + Base64.getEncoder().encodeToString(derivar(clave, sal));
    }

    public static boolean verificar(char[] clave, String guardado) {
        String[] partes = guardado.split(":");
        byte[] sal = Base64.getDecoder().decode(partes[0]);
        return MessageDigest.isEqual(Base64.getDecoder().decode(partes[1]), derivar(clave, sal));
    }

    private static byte[] derivar(char[] clave, byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(clave, sal, ITERACIONES, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception ex) { throw new IllegalStateException("No se pudo proteger la contraseña", ex); }
        finally { spec.clearPassword(); }
    }
}
