
package com.meshPay.crypto;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class HybridCryptoService {

    private static final int AES_KEY_SIZE = 256;
    private static final int GCM_IV_LENGTH = 12;      // 12 bytes recommended for GCM
    private static final int GCM_TAG_LENGTH = 128;    // bits

    private final ServerKeyProvider serverKeyProvider;

    public HybridCryptoService(ServerKeyProvider serverKeyProvider) {
        this.serverKeyProvider = serverKeyProvider;
    }

    // Encrypts plaintext (e.g. the payment's JSON) using a fresh one-time AES key,
    // then wraps that AES key with the server's RSA public key.
    public EncryptedEnvelope encrypt(String plaintext) throws Exception {
        // 1. generate a brand-new AES key, used once for this payment only
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(AES_KEY_SIZE);
        SecretKey aesKey = keyGen.generateKey();

        // 2. generate a random IV -- must never repeat for a given key
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        // 3. encrypt the actual payload with AES-GCM
        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec);
        byte[] ciphertext = aesCipher.doFinal(plaintext.getBytes());

        // 4. encrypt the AES key itself with the server's RSA public key
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        rsaCipher.init(Cipher.ENCRYPT_MODE, serverKeyProvider.getPublicKey());
        byte[] encryptedAesKey = rsaCipher.doFinal(aesKey.getEncoded());

        // 5. base64-encode everything so it's safe to store/transmit as text
        return new EncryptedEnvelope(
                Base64.getEncoder().encodeToString(encryptedAesKey),
                Base64.getEncoder().encodeToString(iv),
                Base64.getEncoder().encodeToString(ciphertext)
        );
    }

    // Reverses the process: unwrap the AES key with the server's private key,
    // then decrypt (and verify) the actual payload.
    public String decrypt(EncryptedEnvelope envelope) throws Exception {
        byte[] encryptedAesKey = Base64.getDecoder().decode(envelope.getEncryptedAesKey());
        byte[] iv = Base64.getDecoder().decode(envelope.getIv());
        byte[] ciphertext = Base64.getDecoder().decode(envelope.getCiphertext());

        // 1. recover the one-time AES key using our private key
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        rsaCipher.init(Cipher.DECRYPT_MODE, serverKeyProvider.getPrivateKey());
        byte[] aesKeyBytes = rsaCipher.doFinal(encryptedAesKey);
        SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");

        // 2. decrypt the payload -- this also verifies the GCM auth tag automatically.
        // if the ciphertext was tampered with, doFinal() throws here.
        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        aesCipher.init(Cipher.DECRYPT_MODE, aesKey, gcmSpec);
        byte[] plaintextBytes = aesCipher.doFinal(ciphertext);

        return new String(plaintextBytes);
    }
}