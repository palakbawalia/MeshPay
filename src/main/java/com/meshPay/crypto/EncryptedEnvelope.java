
package com.meshPay.crypto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// Bundles everything needed to decrypt a payment later.
// All three fields are Base64 strings so this can be stored/transmitted as plain text.
@Getter
@AllArgsConstructor
public class EncryptedEnvelope {
    private String encryptedAesKey;   // AES key, encrypted with server's RSA public key
    private String iv;                // AES-GCM initialization vector
    private String ciphertext;        // actual payment data, encrypted with AES-GCM
}