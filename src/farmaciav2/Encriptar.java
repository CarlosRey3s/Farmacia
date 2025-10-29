/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Clase: Encriptar
 * Autor: PC de ASTRID PEREZ
 * Descripción: Esta clase implementa métodos para manejar encriptación y desencriptación
 * usando algoritmos AES y RSA, además de cargar llaves desde archivos PEM mediante BouncyCastle.
 */

package farmaciav2;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Security;

import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.openssl.jcajce.JceOpenSSLPKCS8DecryptorProviderBuilder;
import org.bouncycastle.operator.InputDecryptorProvider;
import org.bouncycastle.pkcs.PKCS8EncryptedPrivateKeyInfo;

public class Encriptar {
    // Se añade el proveedor de seguridad de BouncyCastle
    static {
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
    }

    // ====================== MANEJO DE LLAVES ======================

    // Carga una llave pública desde un archivo PEM
    public static PublicKey cargarLlavePublica(String rutaPem) throws Exception {
        try (Reader reader = new FileReader(rutaPem);
             PEMParser pemParser = new PEMParser(reader)) {
            Object obj = pemParser.readObject();
            JcaPEMKeyConverter converter = new JcaPEMKeyConverter().setProvider("BC");

            if (obj instanceof org.bouncycastle.asn1.x509.SubjectPublicKeyInfo) {
                return converter.getPublicKey((org.bouncycastle.asn1.x509.SubjectPublicKeyInfo) obj);
            } else {
                throw new IllegalArgumentException("Formato de llave pública no soportado");
            }
        }
    }

    // Carga una llave privada desde un archivo PEM, con o sin contraseña
    public static PrivateKey cargarLlavePrivada(String rutaPem, char[] password) throws Exception {
        try (Reader reader = new InputStreamReader(new FileInputStream(new File(rutaPem)));
             PEMParser pemParser = new PEMParser(reader)) {

            Object obj = pemParser.readObject();
            JcaPEMKeyConverter converter = new JcaPEMKeyConverter().setProvider("BC");

            // Si la llave está sin cifrar
            if (obj instanceof PEMKeyPair) {
                KeyPair kp = converter.getKeyPair((PEMKeyPair) obj);
                return kp.getPrivate();
            }
            // Si la llave está cifrada con contraseña
            else if (obj instanceof PKCS8EncryptedPrivateKeyInfo) {
                PKCS8EncryptedPrivateKeyInfo encryptedInfo = (PKCS8EncryptedPrivateKeyInfo) obj;
                InputDecryptorProvider decryptor = new JceOpenSSLPKCS8DecryptorProviderBuilder().build(password);
                PrivateKeyInfo keyInfo = encryptedInfo.decryptPrivateKeyInfo(decryptor);
                return converter.getPrivateKey(keyInfo);
            }
            // Si es una llave privada normal
            else if (obj instanceof PrivateKeyInfo) {
                return converter.getPrivateKey((PrivateKeyInfo) obj);
            } else {
                throw new IllegalArgumentException("Formato de llave privada no soportado");
            }
        }
    }

    // Solicita una contraseña mediante un cuadro de diálogo
    public static char[] pedirContrasenia(String mensaje) {
        JPasswordField campo = new JPasswordField();
        int r = JOptionPane.showConfirmDialog(null, campo, mensaje, JOptionPane.OK_CANCEL_OPTION);
        return (r == JOptionPane.OK_OPTION) ? campo.getPassword() : new char[0];
    }

    // ====================== CIFRADO AES ======================

    // Genera una clave AES con una longitud determinada (ej. 128, 192, 256 bits)
    public static SecretKey generarClaveAES(int bits) throws Exception {
        KeyGenerator kg = KeyGenerator.getInstance("AES");
        kg.init(bits);
        return kg.generateKey();
    }

    // Genera un vector de inicialización (IV) aleatorio para AES
    public static IvParameterSpec generarIV() {
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        return new IvParameterSpec(iv);
    }

    // Cifra un texto usando AES en modo CBC con padding PKCS5
    public static String cifrarAES(String mensaje, SecretKey key, IvParameterSpec iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, iv);
        byte[] cifrado = cipher.doFinal(mensaje.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(cifrado);
    }

    // Descifra un texto cifrado con AES
    public static String descifrarAES(String cifrado, SecretKey key, IvParameterSpec iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, iv);
        byte[] bytes = Base64.getDecoder().decode(cifrado);
        byte[] descifrado = cipher.doFinal(bytes);
        return new String(descifrado, StandardCharsets.UTF_8);
    }

    // ====================== CIFRADO RSA ======================

    // Cifra datos usando una llave pública RSA (OAEP con SHA-256)
    public static byte[] cifrarRSA(byte[] datos, PublicKey pub) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding", "BC");
        cipher.init(Cipher.ENCRYPT_MODE, pub);
        return cipher.doFinal(datos);
    }

    // Descifra datos usando una llave privada RSA
    public static byte[] descifrarRSA(byte[] datos, PrivateKey priv) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding", "BC");
        cipher.init(Cipher.DECRYPT_MODE, priv);
        return cipher.doFinal(datos);
    }

    // ====================== CIFRADO HÍBRIDO (AES + RSA) PARA JSON ======================

    // Cifra un texto JSON usando AES y protege la clave AES con RSA
    public static String cifrarJSON(String json, PublicKey pub) throws Exception {
        // Genera una clave AES y un IV
        SecretKey claveAES = generarClaveAES(256);
        IvParameterSpec iv = generarIV();

        // Cifra el JSON con AES
        String datosCifrados = cifrarAES(json, claveAES, iv);

        // Cifra la clave AES con RSA
        String claveCifrada = Base64.getEncoder().encodeToString(cifrarRSA(claveAES.getEncoded(), pub));

        // Codifica el IV
        String ivBase64 = Base64.getEncoder().encodeToString(iv.getIV());

        // Retorna el resultado en formato "claveCifrada;IV;datosCifrados"
        return claveCifrada + ";" + ivBase64 + ";" + datosCifrados;
    }

    // Descifra un JSON cifrado en el formato "claveRSA;IV;AES"
    public static String descifrarJSON(String cifradoCompleto, PrivateKey priv) throws Exception {
        String[] partes = cifradoCompleto.split(";", 3);
        if (partes.length != 3) throw new IllegalArgumentException("Formato de datos incorrecto");

        // Descifra la clave AES con RSA
        byte[] claveAESBytes = descifrarRSA(Base64.getDecoder().decode(partes[0]), priv);
        SecretKey claveAES = new SecretKeySpec(claveAESBytes, "AES");

        // Obtiene el IV
        byte[] ivBytes = Base64.getDecoder().decode(partes[1]);
        IvParameterSpec iv = new IvParameterSpec(ivBytes);

        // Descifra los datos con AES
        return descifrarAES(partes[2], claveAES, iv);
    }
}
