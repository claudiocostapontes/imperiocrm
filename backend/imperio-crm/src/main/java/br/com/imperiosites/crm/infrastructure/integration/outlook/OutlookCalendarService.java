package br.com.imperiosites.crm.infrastructure.integration.outlook;

import br.com.imperiosites.crm.core.domain.entity.Appointment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class OutlookCalendarService {

    private static final Logger log = LoggerFactory.getLogger(OutlookCalendarService.class);

    @Async
    public CompletableFuture<String> createEvent(Appointment appointment) {
        var outlookEventId = "outlook_evt_%s".formatted(UUID.randomUUID());
        log.info("[OUTLOOK CALENDAR] Creating event '{}' | id={} | start={} | end={}",
                appointment.title(), outlookEventId, appointment.startAt(), appointment.endAt());
        return CompletableFuture.completedFuture(outlookEventId);
    }

    @Async
    public CompletableFuture<String> updateEvent(String outlookEventId, Appointment appointment) {
        log.info("[OUTLOOK CALENDAR] Updating event '{}' | outlookEventId={} | start={} | end={}",
                appointment.title(), outlookEventId, appointment.startAt(), appointment.endAt());
        return CompletableFuture.completedFuture(outlookEventId);
    }

    @Async
    public CompletableFuture<Void> deleteEvent(String outlookEventId) {
        log.info("[OUTLOOK CALENDAR] Deleting event | outlookEventId={}", outlookEventId);
        return CompletableFuture.completedFuture(null);
    }

    @Async
    public CompletableFuture<List<Appointment>> listEvents(LocalDateTime start, LocalDateTime end) {
        log.info("[OUTLOOK CALENDAR] Listing events from {} to {}", start, end);
        return CompletableFuture.completedFuture(List.of());
    }
}
