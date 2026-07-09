package br.com.imperiosites.crm.infrastructure.signature;

import br.com.imperiosites.crm.shared.exception.DomainException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
public class EletronicSignatureService {

    private static final Logger log = LoggerFactory.getLogger(EletronicSignatureService.class);
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final long TOKEN_EXPIRATION_HOURS = 72;

    @Value("${app.signature.secret:default-signature-secret-change-in-production}")
    private String signatureSecret;

    public String generateSignatureLink(UUID proposalId) {
        var timestamp = Instant.now().getEpochSecond();
        var payload = "%s:%d".formatted(proposalId.toString(), timestamp);
        var token = generateHmac(payload);
        var encodedToken = Base64.getUrlEncoder().withoutPadding().encodeToString(
                "%s:%s".formatted(payload, token).getBytes());
        log.info("Signature link generated for proposal: {}", proposalId);
        return encodedToken;
    }

    public boolean verifySignature(String token) {
        try {
            var decoded = new String(Base64.getUrlDecoder().decode(token));
            var parts = decoded.split(":");
            if (parts.length < 3) return false;

            var proposalId = parts[0];
            var timestamp = Long.parseLong(parts[1]);
            var receivedHmac = parts[2];

            var payload = "%s:%d".formatted(proposalId, timestamp);
            var expectedHmac = generateHmac(payload);

            var now = Instant.now().getEpochSecond();
            if (now - timestamp > TOKEN_EXPIRATION_HOURS * 3600) return false;

            return ConstantTimeEquals(expectedHmac, receivedHmac);
        } catch (Exception e) {
            log.warn("Signature verification failed: {}", e.getMessage());
            return false;
        }
    }

    public void signDocument(UUID documentId, String signerName, String signerEmail, String signatureData) {
        if (signerName == null || signerName.isBlank()) {
            throw new DomainException("Signer name is required");
        }
        if (signerEmail == null || signerEmail.isBlank()) {
            throw new DomainException("Signer email is required");
        }
        if (signatureData == null || signatureData.isBlank()) {
            throw new DomainException("Signature data is required");
        }
        log.info("Document signed: documentId={}, signer={}, email={}", documentId, signerName, signerEmail);
    }

    private String generateHmac(String data) {
        try {
            var secretKey = new SecretKeySpec(signatureSecret.getBytes(), HMAC_ALGORITHM);
            var mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(secretKey);
            var hmacBytes = mac.doFinal(data.getBytes());
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hmacBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to generate HMAC", e);
        }
    }

    private boolean ConstantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
