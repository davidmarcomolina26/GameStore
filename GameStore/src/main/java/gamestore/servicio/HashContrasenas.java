/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.servicio;

/**
 *
 * @author david
 */

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Gestiona la generación y comprobación de hashes de contraseñas.
 */

public final class HashContrasenas {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 310_000;
    private static final int LONGITUD_HASH = 256;
    private static final int LONGITUD_SALT = 16;

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private HashContrasenas() {
    }

    //Genera un hash seguro para una contraseña.
     
    public static String generarHash(char[] contrasena) {

        if (contrasena == null || contrasena.length == 0) {
            throw new IllegalArgumentException(
                    "La contraseña no puede estar vacía.");
        }

        byte[] salt = new byte[LONGITUD_SALT];
        ALEATORIO.nextBytes(salt);

        byte[] hash = calcularHash(contrasena, salt, ITERACIONES);

        return ALGORITMO + "$"
                + ITERACIONES + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    //Comprueba si una contraseña coincide con un hash almacenado.
    
    public static boolean verificar(
            char[] contrasena,
            String hashAlmacenado) {

        if (contrasena == null
                || contrasena.length == 0
                || hashAlmacenado == null) {
            return false;
        }

        try {
            String[] partes = hashAlmacenado.split("\\$");

            if (partes.length != 4
                    || !ALGORITMO.equals(partes[0])) {
                return false;
            }

            int iteraciones = Integer.parseInt(partes[1]);

            if (iteraciones < 100_000 || iteraciones > 1_000_000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] hashOriginal = Base64.getDecoder().decode(partes[3]);

            if (salt.length != LONGITUD_SALT
                    || hashOriginal.length != LONGITUD_HASH / 8) {
                return false;
            }

            byte[] hashCalculado = calcularHash(
                    contrasena, salt, iteraciones);

            return MessageDigest.isEqual(hashOriginal, hashCalculado);

        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    //Calcula el hash mediante PBKDF2.
    
    private static byte[] calcularHash(
            char[] contrasena,
            byte[] salt,
            int iteraciones) {

        PBEKeySpec especificacion = new PBEKeySpec(
                contrasena,
                salt,
                iteraciones,
                LONGITUD_HASH
        );

        try {
            SecretKeyFactory fabrica =
                    SecretKeyFactory.getInstance(ALGORITMO);

            return fabrica.generateSecret(especificacion).getEncoded();

        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(
                    "No se pudo generar el hash de la contraseña.", ex);

        } finally {
            especificacion.clearPassword();
        }
    }
}
