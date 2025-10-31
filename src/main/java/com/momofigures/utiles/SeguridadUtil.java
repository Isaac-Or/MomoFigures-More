package com.momofigures.utiles;

public class SeguridadUtil {
    public static String hashPassword(String password) {
        // En un proyecto real, usarías BCrypt. Aquí solo simulamos.
        return new StringBuilder(password).reverse().toString() + "_HASH"; 
    }

    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        String calculatedHash = hashPassword(plainPassword);
        return calculatedHash.equals(hashedPassword);
    }
}
