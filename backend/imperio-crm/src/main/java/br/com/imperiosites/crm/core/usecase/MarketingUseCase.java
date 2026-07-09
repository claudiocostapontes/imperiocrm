package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.CampaignRecipient;
import br.com.imperiosites.crm.core.domain.entity.EmailTemplate;
import br.com.imperiosites.crm.core.domain.entity.MarketingCampaign;
import br.com.imperiosites.crm.core.domain.repository.CampaignRecipientRepository;
import br.com.imperiosites.crm.core.domain.repository.EmailTemplateRepository;
import br.com.imperiosites.crm.core.domain.repository.MarketingCampaignRepository;
import br.com.imperiosites.crm.infrastructure.email.EmailSenderService;
import br.com.imperiosites.crm.infrastructure.dataimport.ImportResult;
import br.com.imperiosites.crm.infrastructure.dataimport.ImportService;
import br.com.imperiosites.crm.infrastructure.persistence.entity.PersonEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.PersonJpaRepository;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.web.dto.request.MarketingRequest.*;
import br.com.imperiosites.crm.infrastructure.web.dto.response.MarketingResponse.CampaignStatsResponse;
import br.com.imperiosites.crm.shared.enums.CampaignStatus;
import br.com.imperiosites.crm.shared.exception.DomainException;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MarketingUseCase {

    private static final Logger log = LoggerFactory.getLogger(MarketingUseCase.class);

    private final MarketingCampaignRepository campaignRepository;
    private final EmailTemplateRepository templateRepository;
    private final CampaignRecipientRepository recipientRepository;
    private final PersonJpaRepository personJpaRepository;
    private final ImportService importService;
    private final EmailSenderService emailSenderService;

    public MarketingUseCase(MarketingCampaignRepository campaignRepository,
                            EmailTemplateRepository templateRepository,
                            CampaignRecipientRepository recipientRepository,
                            PersonJpaRepository personJpaRepository,
                            ImportService importService,
                            EmailSenderService emailSenderService) {
        this.campaignRepository = campaignRepository;
        this.templateRepository = templateRepository;
        this.recipientRepository = recipientRepository;
        this.personJpaRepository = personJpaRepository;
        this.importService = importService;
        this.emailSenderService = emailSenderService;
    }

    public MarketingCampaign createCampaign(CreateCampaignRequest request) {
        var tenantId = getTenantId();
        var now = LocalDateTime.now();
        var campaign = new MarketingCampaign(
                UUID.randomUUID(), tenantId, request.name(), request.description(),
                request.type(), CampaignStatus.DRAFT, request.subject(),
                request.senderEmail(), request.senderName(), request.templateId(),
                request.scheduledAt(), null, 0, 0, 0, 0, 0, now, now);

        campaign = campaignRepository.save(campaign);

        if (request.personIds() != null && !request.personIds().isEmpty()) {
            createRecipientsFromPersonIds(campaign.id(), request.personIds());
        } else if (request.companyIds() != null && !request.companyIds().isEmpty()) {
            createRecipientsFromCompanyIds(campaign.id(), tenantId, request.companyIds());
        }

        var savedCampaign = campaignRepository.findById(campaign.id()).orElse(campaign);
        var recipientCount = recipientRepository.findByCampaignId(campaign.id()).size();
        var updated = new MarketingCampaign(
                savedCampaign.id(), savedCampaign.tenantId(), savedCampaign.name(),
                savedCampaign.description(), savedCampaign.type(), savedCampaign.status(),
                savedCampaign.subject(), savedCampaign.senderEmail(), savedCampaign.senderName(),
                savedCampaign.templateId(), savedCampaign.scheduledAt(), savedCampaign.sentAt(),
                recipientCount, savedCampaign.successCount(), savedCampaign.openCount(),
                savedCampaign.clickCount(), savedCampaign.bounceCount(),
                savedCampaign.createdAt(), LocalDateTime.now());
        return campaignRepository.save(updated);
    }

    public MarketingCampaign updateCampaign(UUID id, UpdateCampaignRequest request) {
        var campaign = getOrThrow(id);
        var now = LocalDateTime.now();
        var updated = new MarketingCampaign(
                campaign.id(), campaign.tenantId(),
                request.name() != null ? request.name() : campaign.name(),
                request.description() != null ? request.description() : campaign.description(),
                request.type() != null ? request.type() : campaign.type(),
                campaign.status(),
                request.subject() != null ? request.subject() : campaign.subject(),
                request.senderEmail() != null ? request.senderEmail() : campaign.senderEmail(),
                request.senderName() != null ? request.senderName() : campaign.senderName(),
                request.templateId() != null ? request.templateId() : campaign.templateId(),
                request.scheduledAt() != null ? request.scheduledAt() : campaign.scheduledAt(),
                campaign.sentAt(), campaign.totalRecipients(), campaign.successCount(),
                campaign.openCount(), campaign.clickCount(), campaign.bounceCount(),
                campaign.createdAt(), now);
        return campaignRepository.save(updated);
    }

    public void sendCampaign(UUID id) {
        var campaign = getOrThrow(id);
        if (campaign.status() != CampaignStatus.DRAFT && campaign.status() != CampaignStatus.SCHEDULED) {
            throw new DomainException("Campaign can only be sent from DRAFT or SCHEDULED status");
        }

        var sending = new MarketingCampaign(
                campaign.id(), campaign.tenantId(), campaign.name(), campaign.description(),
                campaign.type(), CampaignStatus.SENDING, campaign.subject(),
                campaign.senderEmail(), campaign.senderName(), campaign.templateId(),
                campaign.scheduledAt(), campaign.sentAt(), campaign.totalRecipients(),
                campaign.successCount(), campaign.openCount(), campaign.clickCount(),
                campaign.bounceCount(), campaign.createdAt(), LocalDateTime.now());
        campaignRepository.save(sending);

        emailSenderService.sendCampaign(sending);
    }

    public void pauseCampaign(UUID id) {
        var campaign = getOrThrow(id);
        if (campaign.status() != CampaignStatus.SENDING) {
            throw new DomainException("Only SENDING campaigns can be paused");
        }
        var paused = new MarketingCampaign(
                campaign.id(), campaign.tenantId(), campaign.name(), campaign.description(),
                campaign.type(), CampaignStatus.PAUSED, campaign.subject(),
                campaign.senderEmail(), campaign.senderName(), campaign.templateId(),
                campaign.scheduledAt(), campaign.sentAt(), campaign.totalRecipients(),
                campaign.successCount(), campaign.openCount(), campaign.clickCount(),
                campaign.bounceCount(), campaign.createdAt(), LocalDateTime.now());
        campaignRepository.save(paused);
    }

    @Transactional(readOnly = true)
    public List<MarketingCampaign> getCampaigns() {
        return campaignRepository.findByTenantId(getTenantId());
    }

    @Transactional(readOnly = true)
    public MarketingCampaign getCampaignById(UUID id) {
        return getOrThrow(id);
    }

    @Transactional(readOnly = true)
    public CampaignStatsResponse getCampaignStats(UUID id) {
        var campaign = getOrThrow(id);
        long total = campaign.totalRecipients();
        long sent = recipientRepository.countByCampaignIdAndSentTrue(id);
        long opened = recipientRepository.countByCampaignIdAndOpenedAtIsNotNull(id);
        long clicked = recipientRepository.countByCampaignIdAndClickedAtIsNotNull(id);
        long bounced = recipientRepository.countByCampaignIdAndBouncedTrue(id);
        double openRate = sent > 0 ? (double) opened / sent * 100 : 0;
        double clickRate = sent > 0 ? (double) clicked / sent * 100 : 0;
        return new CampaignStatsResponse(total, sent, opened, clicked, bounced, openRate, clickRate);
    }

    public EmailTemplate createTemplate(CreateTemplateRequest request) {
        var tenantId = getTenantId();
        var now = LocalDateTime.now();
        var template = new EmailTemplate(
                UUID.randomUUID(), tenantId, request.name(), request.description(),
                request.subject(), request.bodyHtml(), null, request.category(),
                request.variables() != null ? request.variables() : List.of(), now, now);
        return templateRepository.save(template);
    }

    public EmailTemplate updateTemplate(UUID id, UpdateTemplateRequest request) {
        var template = getTemplateOrThrow(id);
        var now = LocalDateTime.now();
        var updated = new EmailTemplate(
                template.id(), template.tenantId(),
                request.name() != null ? request.name() : template.name(),
                request.description() != null ? request.description() : template.description(),
                request.subject() != null ? request.subject() : template.subject(),
                request.bodyHtml() != null ? request.bodyHtml() : template.bodyHtml(),
                template.bodyText(),
                request.category() != null ? request.category() : template.category(),
                request.variables() != null ? request.variables() : template.variables(),
                template.createdAt(), now);
        return templateRepository.save(updated);
    }

    @Transactional(readOnly = true)
    public List<EmailTemplate> getTemplates() {
        return templateRepository.findByTenantId(getTenantId());
    }

    public void deleteTemplate(UUID id) {
        var template = getTemplateOrThrow(id);
        templateRepository.deleteById(template.id());
    }

    public ImportResult importContacts(UUID companyId, MultipartFile file, String fileType) {
        var tenantId = getTenantId();
        if ("csv".equalsIgnoreCase(fileType)) {
            return importService.importCsv(file, companyId, tenantId);
        } else if ("xlsx".equalsIgnoreCase(fileType) || "excel".equalsIgnoreCase(fileType)) {
            return importService.importExcel(file, companyId, tenantId);
        }
        throw new DomainException("Unsupported file type: " + fileType);
    }

    @Transactional(readOnly = true)
    public List<PersonEntity> segmentContacts(SegmentRequest request) {
        var tenantId = getTenantId();
        var allPersons = personJpaRepository.findByTenantId(tenantId);

        return allPersons.stream()
                .filter(p -> matchesSegment(p, request))
                .toList();
    }

    private boolean matchesSegment(PersonEntity person, SegmentRequest request) {
        if (request.tags() != null && !request.tags().isEmpty()) {
            boolean hasTag = request.tags().stream()
                    .anyMatch(tag -> person.getTags().contains(tag));
            if (!hasTag) return false;
        }
        if (request.city() != null && !request.city().isBlank()) {
            if (person.getAddressCity() == null || !person.getAddressCity().equalsIgnoreCase(request.city())) {
                return false;
            }
        }
        if (request.state() != null && !request.state().isBlank()) {
            if (person.getAddressState() == null || !person.getAddressState().equalsIgnoreCase(request.state())) {
                return false;
            }
        }
        if (request.personStatus() != null && person.getStatus() != request.personStatus()) {
            return false;
        }
        if (request.createdAfter() != null) {
            if (person.getCreatedAt() == null || person.getCreatedAt().toLocalDate().isBefore(request.createdAfter())) {
                return false;
            }
        }
        if (request.createdBefore() != null) {
            if (person.getCreatedAt() == null || person.getCreatedAt().toLocalDate().isAfter(request.createdBefore())) {
                return false;
            }
        }
        return true;
    }

    private void createRecipientsFromPersonIds(UUID campaignId, List<UUID> personIds) {
        List<CampaignRecipient> recipients = new ArrayList<>();
        for (UUID personId : personIds) {
            var person = personJpaRepository.findById(personId).orElse(null);
            if (person != null && person.getEmail() != null && !person.getEmail().isBlank()) {
                var now = LocalDateTime.now();
                recipients.add(new CampaignRecipient(
                        UUID.randomUUID(), campaignId, personId, person.getEmail(),
                        false, null, null, false, null, now));
            }
        }
        if (!recipients.isEmpty()) {
            recipientRepository.saveAll(recipients);
        }
    }

    private void createRecipientsFromCompanyIds(UUID campaignId, UUID tenantId, List<UUID> companyIds) {
        List<CampaignRecipient> recipients = new ArrayList<>();
        for (UUID companyId : companyIds) {
            var persons = personJpaRepository.findByCompanyId(companyId);
            for (var person : persons) {
                if (person.getEmail() != null && !person.getEmail().isBlank()) {
                    var now = LocalDateTime.now();
                    recipients.add(new CampaignRecipient(
                            UUID.randomUUID(), campaignId, person.getId(), person.getEmail(),
                            false, null, null, false, null, now));
                }
            }
        }
        if (!recipients.isEmpty()) {
            recipientRepository.saveAll(recipients);
        }
    }

    private MarketingCampaign getOrThrow(UUID id) {
        return campaignRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("MarketingCampaign", id));
    }

    private EmailTemplate getTemplateOrThrow(UUID id) {
        return templateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("EmailTemplate", id));
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }
}
