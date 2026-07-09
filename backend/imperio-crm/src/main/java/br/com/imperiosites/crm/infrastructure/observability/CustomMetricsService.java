package br.com.imperiosites.crm.infrastructure.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class CustomMetricsService {

    private final Counter apiRequestCounter;
    private final AtomicInteger activeUsers = new AtomicInteger(0);
    private final Gauge activeUsersGauge;
    private final DistributionSummary requestSizeSummary;
    private final Timer apiResponseTimer;
    private final MeterRegistry meterRegistry;

    public CustomMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.apiRequestCounter = Counter.builder("imperio_crm_api_requests_total")
            .description("Total API requests")
            .register(meterRegistry);
        this.activeUsersGauge = Gauge.builder("imperio_crm_active_users", activeUsers, AtomicInteger::get)
            .description("Currently active users")
            .register(meterRegistry);
        this.requestSizeSummary = DistributionSummary.builder("imperio_crm_request_size_bytes")
            .description("API request sizes in bytes")
            .baseUnit("bytes")
            .register(meterRegistry);
        this.apiResponseTimer = Timer.builder("imperio_crm_api_response_time")
            .description("API response times")
            .register(meterRegistry);
    }

    public void incrementApiRequest(String method, String endpoint, int status) {
        apiRequestCounter.increment();
        meterRegistry.counter("imperio_crm_api_requests",
            "method", method,
            "endpoint", endpoint,
            "status", String.valueOf(status)
        ).increment();
    }

    public void setActiveUsers(int count) {
        activeUsers.set(count);
    }

    public void recordResponseTime(long millis) {
        apiResponseTimer.record(java.time.Duration.ofMillis(millis));
    }

    public void recordRequestSize(long bytes) {
        requestSizeSummary.record(bytes);
    }

    public int getActiveUsers() {
        return activeUsers.get();
    }
}
