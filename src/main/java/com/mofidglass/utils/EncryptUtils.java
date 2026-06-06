/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mofidglass.utils;

/**
 *
 * @author r.khanlou
 */
import java.io.UnsupportedEncodingException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

public class EncryptUtils {

    private static final String KEY = "MySecretKey12345"; // باید دقیقاً 16 کاراکتر باشه

    public static String encrypt(String data) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(KEY.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encrypted = cipher.doFinal(data.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | UnsupportedEncodingException | IllegalBlockSizeException | BadPaddingException ex) {
            Logger.getLogger(EncryptUtils.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    public static String decrypt(String encryptedData)  {
        SecretKeySpec secretKey = new SecretKeySpec(KEY.getBytes(), "AES");
        Cipher cipher = null;
        try {
            cipher = Cipher.getInstance("AES");
        } catch (NoSuchAlgorithmException | NoSuchPaddingException ex) {
            Logger.getLogger(EncryptUtils.class.getName()).log(Level.SEVERE, null, ex);
        }
        try {
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
        } catch (InvalidKeyException ex) {
            Logger.getLogger(EncryptUtils.class.getName()).log(Level.SEVERE, null, ex);
        }
        byte[] decrypted = null;
        try {
            decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
        } catch (IllegalBlockSizeException | BadPaddingException ex) {
            Logger.getLogger(EncryptUtils.class.getName()).log(Level.SEVERE, null, ex);
        }
        try {
            return new String(decrypted, "UTF-8");
        } catch (UnsupportedEncodingException ex) {
            Logger.getLogger(EncryptUtils.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }
}

