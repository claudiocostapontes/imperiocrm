package br.com.imperiosites.crm.infrastructure.security.captcha;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.captcha")
public record CaptchaConfig(
        String siteKey,
        String secretKey
) {}
