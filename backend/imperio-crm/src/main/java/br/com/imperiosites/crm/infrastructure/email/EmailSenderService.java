package br.com.imperiosites.crm.infrastructure.email;

import br.com.imperiosites.crm.core.domain.entity.CampaignRecipient;
import br.com.imperiosites.crm.core.domain.entity.EmailTemplate;
import br.com.imperiosites.crm.core.domain.entity.MarketingCampaign;
import br.com.imperiosites.crm.core.domain.repository.CampaignRecipientRepository;
import br.com.imperiosites.crm.infrastructure.persistence.repository.CampaignRecipientJpaRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class EmailSenderService {

    private static final Logger log = LoggerFactory.getLogger(EmailSenderService.class);
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\$\\{(.+?)\\}");

    private final JavaMailSender mailSender;
    private final CampaignRecipientRepository recipientRepository;
    private final CampaignRecipientJpaRepository recipientJpaRepository;
    private final TrackingPixelService trackingPixelService;

    public EmailSenderService(JavaMailSender mailSender,
                              CampaignRecipientRepository recipientRepository,
                              CampaignRecipientJpaRepository recipientJpaRepository,
                              TrackingPixelService trackingPixelService) {
        this.mailSender = mailSender;
        this.recipientRepository = recipientRepository;
        this.recipientJpaRepository = recipientJpaRepository;
        this.trackingPixelService = trackingPixelService;
    }

    public void sendEmail(String to, String subject, String bodyHtml) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(bodyHtml, true);
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            throw new br.com.imperiosites.crm.shared.exception.DomainException("Failed to send email", e);
        }
    }

    public void sendTemplateEmail(String to, EmailTemplate template, Map<String, String> variables) {
        String bodyHtml = renderTemplate(template.bodyHtml(), variables);
        String subject = renderTemplate(template.subject(), variables);
        sendEmail(to, subject, bodyHtml);
    }

    @Async
    public void sendCampaign(MarketingCampaign campaign) {
        var recipients = recipientRepository.findByCampaignId(campaign.id());
        int success = 0;
        int bounced = 0;

        for (var recipient : recipients) {
            try {
                String openPixelUrl = trackingPixelService.generateOpenPixel(campaign.id(), recipient.id());
                String trackedBody = injectTrackingPixel(recipient.email(), campaign.id(), recipient.id(), campaign.senderName(), openPixelUrl);

                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
                helper.setTo(recipient.email());
                helper.setSubject(campaign.subject());
                helper.setText(trackedBody, true);

                if (campaign.senderEmail() != null) {
                    helper.setFrom(campaign.senderEmail(), campaign.senderName());
                }

                mailSender.send(message);
                success++;

                var entity = recipientJpaRepository.findById(recipient.id()).orElseThrow();
                entity.setSent(true);
                recipientJpaRepository.save(entity);

            } catch (Exception e) {
                bounced++;
                log.warn("Failed to send email to {} for campaign {}: {}",
                        recipient.email(), campaign.id(), e.getMessage());
                var entity = recipientJpaRepository.findById(recipient.id()).orElseThrow();
                entity.setSent(false);
                entity.setBounced(true);
                entity.setErrorMessage(e.getMessage());
                recipientJpaRepository.save(entity);
            }
        }

        log.info("Campaign {} finished: {}/{} emails sent, {} bounced",
                campaign.id(), success, recipients.size(), bounced);
    }

    private String injectTrackingPixel(String toEmail, UUID campaignId, UUID recipientId,
                                        String senderName, String openPixelUrl) {
        String html = """
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px;">
                <p>Obrigado por ler este email!</p>
                <img src="%s" width="1" height="1" alt="" style="display:none;" />
                </body>
                </html>
                """.formatted(openPixelUrl);
        return html;
    }

    public String renderTemplate(String template, Map<String, String> variables) {
        if (template == null) return "";
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String varName = matcher.group(1);
            String value = variables.getOrDefault(varName, "");
            matcher.appendReplacement(sb, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
