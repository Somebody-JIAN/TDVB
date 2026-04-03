package cn.tdvb.security;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;

@Service
public class RsaCryptoService {

    private PrivateKey privateKey;
    private String publicKeyBase64;
    private String publicKeyPem;

    @PostConstruct
    public void init() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair keyPair = generator.generateKeyPair();
            this.privateKey = keyPair.getPrivate();
            this.publicKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
            this.publicKeyPem = toPem(keyPair.getPublic().getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to initialize RSA key pair", e);
        }
    }

    public String getPublicKeyBase64() {
        return publicKeyBase64;
    }

    public String getPublicKeyPem() {
        return publicKeyPem;
    }

    public String decryptBase64(String cipherTextBase64) {
        byte[] encryptedBytes = decodeBase64(cipherTextBase64);
        IllegalArgumentException lastException = null;
        for (String transformation : new String[] {
            "RSA/ECB/PKCS1Padding",
            "RSA",
            "RSA/ECB/OAEPWithSHA-256AndMGF1Padding"
        }) {
            try {
                return decryptWithTransformation(encryptedBytes, transformation);
            } catch (IllegalArgumentException e) {
                lastException = e;
            }
        }
        throw (lastException == null ? new IllegalArgumentException("Invalid encrypted password") : lastException);
    }

    public String decryptOrRaw(String encryptedOrRaw) {
        try {
            return decryptBase64(encryptedOrRaw);
        } catch (Exception e) {
            // 对齐 Cordys 行为：解密失败时回退为原始值
            return encryptedOrRaw;
        }
    }

    private byte[] decodeBase64(String input) {
        try {
            return Base64.getDecoder().decode(input);
        } catch (IllegalArgumentException ignored) {
            return Base64.getUrlDecoder().decode(input);
        }
    }

    private String decryptWithTransformation(byte[] encryptedBytes, String transformation) {
        try {
            Cipher cipher = Cipher.getInstance(transformation);
            if ("RSA/ECB/OAEPWithSHA-256AndMGF1Padding".equals(transformation)) {
                OAEPParameterSpec oaep256 = new OAEPParameterSpec(
                    "SHA-256",
                    "MGF1",
                    MGF1ParameterSpec.SHA256,
                    PSource.PSpecified.DEFAULT
                );
                cipher.init(Cipher.DECRYPT_MODE, privateKey, oaep256);
            } else {
                cipher.init(Cipher.DECRYPT_MODE, privateKey);
            }
            byte[] decrypted = cipher.doFinal(encryptedBytes);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid encrypted password", e);
        }
    }

    private String toPem(byte[] encoded) {
        String base64 = Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.UTF_8)).encodeToString(encoded);
        return "-----BEGIN PUBLIC KEY-----\n" + base64 + "\n-----END PUBLIC KEY-----";
    }
}
