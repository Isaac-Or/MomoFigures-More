package com.momofigures.utiles;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Hasher {

    private static final Logger logger = LoggerFactory.getLogger(Hasher.class);

    public static String hashSimple(String password) {
        try {
            // Obtiene una instancia del algoritmo SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            
            // Aplica el hash a la contraseña, la convierte a bytes)
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            
            // Convierte el array de bytes a una representación hexadecimal legible
            StringBuilder hexString = new StringBuilder(2 * hashBytes.length);
            for (byte b : hashBytes) {
                // Formatea cada byte como un valor hexadecimal de dos dígitos
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
            
        } catch (NoSuchAlgorithmException e) {
            // Este error solo ocurriría si el sistema Java no soporta SHA-256
            logger.error("Error de algoritmo de hashing: {}", e.getMessage(), e);
            return null; // Retorna null en caso de fallo crítico
        }
    }
}