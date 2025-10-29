/*
 * Clase SHA256: se encarga de generar un hash seguro a partir de una cadena de texto.
 * Autor: PC de ASTRID PEREZ
 * Utiliza el algoritmo criptográfico SHA-256 para asegurar la integridad de los datos.
 * Pertenece al paquete farmaciav2.blockchain.
 */
package farmaciav2.blockchain;

import java.security.MessageDigest; // Clase que permite usar funciones hash seguras (como SHA-256)

/**
 * Clase utilitaria que implementa el algoritmo SHA-256.
 * Se usa en la blockchain para generar los hashes de cada bloque.
 * Autor: PC
 */
public class SHA256 {

    /**
     * Aplica el algoritmo SHA-256 a una cadena de texto dada.
     * @param input Cadena de entrada que se desea encriptar (por ejemplo, los datos del bloque)
     * @return Una cadena hexadecimal de 64 caracteres que representa el hash SHA-256
     */
    public static String applySHA256(String input) {
        try {
            // Crea una instancia del algoritmo SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Convierte la cadena de texto en bytes y aplica el algoritmo hash
            byte[] hash = digest.digest(input.getBytes("UTF-8"));

            // StringBuilder para construir el resultado hexadecimal del hash
            StringBuilder hexString = new StringBuilder();

            // Recorre cada byte del resultado
            for (byte b : hash) {
                // Convierte el byte a hexadecimal (0xff & b asegura que sea un valor positivo)
                String hex = Integer.toHexString(0xff & b);

                // Si el resultado tiene solo un dígito, se agrega un '0' al inicio para mantener 2 caracteres
                if (hex.length() == 1) hexString.append('0');

                // Agrega el valor hexadecimal al resultado final
                hexString.append(hex);
            }

            // Devuelve el hash final como cadena en formato hexadecimal
            return hexString.toString();

        } catch (Exception e) {
            // Si ocurre un error (por ejemplo, el algoritmo no está disponible), lanza una excepción
            throw new RuntimeException(e);
        }
    }
}
