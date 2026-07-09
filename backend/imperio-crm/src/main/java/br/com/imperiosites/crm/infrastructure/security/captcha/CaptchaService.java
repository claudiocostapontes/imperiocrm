package br.com.imperiosites.crm.infrastructure.security.captcha;

import br.com.imperiosites.crm.shared.exception.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
@EnableConfigurationProperties(CaptchaConfig.class)
public class CaptchaService {

    private static final Logger log = LoggerFactory.getLogger(CaptchaService.class);
    private static final String VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

    private final CaptchaConfig config;
    private final RestTemplate restTemplate;

    public CaptchaService(CaptchaConfig config) {
        this.config = config;
        this.restTemplate = new RestTemplate();
    }

    public CaptchaResponse verifyToken(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("CAPTCHA token is required");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("secret", config.secretKey());
        body.add("response", token);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<CaptchaResult> response = restTemplate.exchange(
                    VERIFY_URL,
                    HttpMethod.POST,
                    request,
                    CaptchaResult.class
            );

            CaptchaResult result = response.getBody();
            if (result == null) {
                throw new UnauthorizedException("Failed to verify CAPTCHA");
            }

            if (!result.success()) {
                log.warn("CAPTCHA verification failed: {}", result.errorCodes());
            }

            return new CaptchaResponse(
                    result.success(),
                    result.challengeTs(),
                    result.hostname(),
                    result.score()
            );
        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error verifying CAPTCHA token", e);
            throw new UnauthorizedException("Failed to verify CAPTCHA");
        }
    }

    public record CaptchaResponse(
            boolean success,
            String challengeTs,
            String hostname,
            Double score
    ) {}

    private record CaptchaResult(
            boolean success,
            String challenge_ts,
            String hostname,
            Double score,
            String errorCodes
    ) {
        public String challengeTs() { return challenge_ts; }
        public String errorCodes() { return errorCodes; }
    }
}
