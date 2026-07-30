package com.meshPay.crypto;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

// Holds the server's RSA keypair for the lifetime of the app.
// Generated once and persisted to disk so restarts don't invalidate
// payments that were encrypted with the old key.
@Component
public class ServerKeyProvider {

    @Value("${meshpay.crypto.keys-dir:./keys}")
    private String keysDir;

    private PublicKey publicKey;
    private PrivateKey privateKey;

    @PostConstruct
    public void init() throws Exception {
        Path dir = Paths.get(keysDir);
        Files.createDirectories(dir);

        Path publicKeyPath = dir.resolve("server_public.key");
        Path privateKeyPath = dir.resolve("server_private.key");

        if (Files.exists(publicKeyPath) && Files.exists(privateKeyPath)) {
            loadKeys(publicKeyPath, privateKeyPath);
        } else {
            generateAndSaveKeys(publicKeyPath, privateKeyPath);
        }
    }

    private void generateAndSaveKeys(Path publicKeyPath, Path privateKeyPath) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();

        publicKey = keyPair.getPublic();
        privateKey = keyPair.getPrivate();

        // getEncoded() gives us the standard X.509 / PKCS8 byte format automatically
        Files.write(publicKeyPath, publicKey.getEncoded());
        Files.write(privateKeyPath, privateKey.getEncoded());
    }

    private void loadKeys(Path publicKeyPath, Path privateKeyPath) throws Exception {
        byte[] publicBytes = Files.readAllBytes(publicKeyPath);
        byte[] privateBytes = Files.readAllBytes(privateKeyPath);

        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(publicBytes));
        privateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(privateBytes));
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }
}