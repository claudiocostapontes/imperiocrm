package br.com.imperiosites.crm.infrastructure.integration.google;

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
public class GoogleCalendarService {

    private static final Logger log = LoggerFactory.getLogger(GoogleCalendarService.class);

    @Async
    public CompletableFuture<String> createEvent(Appointment appointment) {
        var googleEventId = "google_evt_%s".formatted(UUID.randomUUID());
        log.info("[GOOGLE CALENDAR] Creating event '{}' | id={} | start={} | end={}",
                appointment.title(), googleEventId, appointment.startAt(), appointment.endAt());
        return CompletableFuture.completedFuture(googleEventId);
    }

    @Async
    public CompletableFuture<String> updateEvent(String googleEventId, Appointment appointment) {
        log.info("[GOOGLE CALENDAR] Updating event '{}' | googleEventId={} | start={} | end={}",
                appointment.title(), googleEventId, appointment.startAt(), appointment.endAt());
        return CompletableFuture.completedFuture(googleEventId);
    }

    @Async
    public CompletableFuture<Void> deleteEvent(String googleEventId) {
        log.info("[GOOGLE CALENDAR] Deleting event | googleEventId={}", googleEventId);
        return CompletableFuture.completedFuture(null);
    }

    @Async
    public CompletableFuture<List<Appointment>> listEvents(LocalDateTime start, LocalDateTime end) {
        log.info("[GOOGLE CALENDAR] Listing events from {} to {}", start, end);
        return CompletableFuture.completedFuture(List.of());
    }
}
