package com.cosmosboard.gohealth.util;

import com.cosmosboard.gohealth.exception.CipherUtilException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;

@Component
public final class CipherUtil {
    private static final String ALGORITHM = "AES";

    @Value("${app.secret}")
    private static String appSecret;

    private static Key aesKey;

    private CipherUtil() {}

    private static Cipher getCipher() {
        try {
            aesKey = new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), ALGORITHM);

            return Cipher.getInstance(ALGORITHM);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
            throw new CipherUtilException(e.getMessage());
        }
    }

    public static String encrypt(String value) {
        try {
            Cipher cipher = getCipher();
            cipher.init(Cipher.ENCRYPT_MODE, aesKey);
            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));

            return new String(encrypted, StandardCharsets.UTF_8);
        } catch (InvalidKeyException | IllegalBlockSizeException | BadPaddingException e) {
            throw new CipherUtilException(e.getMessage());
        }
    }

    public static String decrypt(String value) {
        try {
            Cipher cipher = getCipher();
            cipher.init(Cipher.DECRYPT_MODE, aesKey);

            return new String(cipher.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (InvalidKeyException | IllegalBlockSizeException | BadPaddingException e) {
            throw new CipherUtilException(e.getMessage());
        }
    }
}
