package br.com.imperiosites.crm.infrastructure.security.mfa;

import br.com.imperiosites.crm.infrastructure.persistence.entity.UserEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.UserJpaRepository;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import br.com.imperiosites.crm.shared.exception.UnauthorizedException;
import org.apache.commons.codec.binary.Base32;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class MfaService {

    private static final int SECRET_LENGTH = 20;
    private static final int CODE_DIGITS = 6;
    private static final int TIME_STEP_SECONDS = 30;
    private static final int ALLOWED_DRIFT_STEPS = 1;
    private static final String HMAC_ALGORITHM = "HmacSHA1";
    private static final String ISSUER = "Império CRM";

    private final UserJpaRepository userRepository;

    public MfaService(UserJpaRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String generateSecret() {
        byte[] buffer = new byte[SECRET_LENGTH];
        new SecureRandom().nextBytes(buffer);
        Base32 base32 = new Base32();
        return base32.encodeToString(buffer);
    }

    public String generateQrCodeUrl(String secret, String email) {
        String encodedIssuer = urlEncode(ISSUER);
        String encodedEmail = urlEncode(email);
        return "otpauth://totp/" + encodedIssuer + ":" + encodedEmail
                + "?secret=" + secret
                + "&issuer=" + encodedIssuer
                + "&algorithm=SHA1"
                + "&digits=" + CODE_DIGITS
                + "&period=" + TIME_STEP_SECONDS;
    }

    public boolean verifyCode(String secret, int code) {
        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        long currentTimeSteps = currentTimeSeconds / TIME_STEP_SECONDS;

        for (long i = -ALLOWED_DRIFT_STEPS; i <= ALLOWED_DRIFT_STEPS; i++) {
            long candidateStep = currentTimeSteps + i;
            int expectedCode = computeTotp(secret, candidateStep);
            if (expectedCode == code) {
                return true;
            }
        }
        return false;
    }

    @Transactional
    public void enableMfa(UUID userId, int code) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User", userId));

        if (user.isMfaEnabled()) {
            throw new UnauthorizedException("MFA is already enabled");
        }

        String secret = user.getMfaSecret();
        if (secret == null || secret.isBlank()) {
            throw new UnauthorizedException("MFA setup not initiated. Call /setup first.");
        }

        if (!verifyCode(secret, code)) {
            throw new UnauthorizedException("Invalid MFA code");
        }

        user.setMfaEnabled(true);
        userRepository.save(user);
    }

    @Transactional
    public void disableMfa(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User", userId));

        user.setMfaEnabled(false);
        user.setMfaSecret(null);
        userRepository.save(user);
    }

    public boolean isMfaEnabled(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User", userId));
        return user.isMfaEnabled();
    }

    @Transactional
    public String setupMfa(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User", userId));

        String secret = generateSecret();
        user.setMfaSecret(secret);
        userRepository.save(user);

        return generateQrCodeUrl(secret, user.getEmail());
    }

    public boolean validateLoginCode(UUID userId, int code) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User", userId));

        if (!user.isMfaEnabled()) {
            return true;
        }

        String secret = user.getMfaSecret();
        if (secret == null || secret.isBlank()) {
            throw new UnauthorizedException("MFA secret not configured");
        }

        return verifyCode(secret, code);
    }

    private int computeTotp(String secret, long timeStep) {
        try {
            byte[] secretBytes = decodeBase32(secret);
            byte[] timeStepBytes = ByteBuffer.allocate(8).putLong(timeStep).array();

            SecretKeySpec keySpec = new SecretKeySpec(secretBytes, HMAC_ALGORITHM);
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(keySpec);
            byte[] hash = mac.doFinal(timeStepBytes);

            int offset = hash[hash.length - 1] & 0x0F;
            int binary = ((hash[offset] & 0x7F) << 24)
                    | ((hash[offset + 1] & 0xFF) << 16)
                    | ((hash[offset + 2] & 0xFF) << 8)
                    | (hash[offset + 3] & 0xFF);

            int otp = binary % (int) Math.pow(10, CODE_DIGITS);
            return otp;
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to compute TOTP", e);
        }
    }

    private byte[] decodeBase32(String secret) {
        Base32 base32 = new Base32();
        return base32.decode(secret);
    }

    private String urlEncode(String value) {
        try {
            return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8)
                    .replace("+", "%20");
        } catch (Exception e) {
            return value;
        }
    }
}
