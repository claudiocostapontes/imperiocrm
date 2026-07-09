package br.com.imperiosites.crm.infrastructure.multitenant;

import java.util.UUID;

public final class TenantContext {

    private static final ThreadLocal<UUID> currentTenantId = new ThreadLocal<>();
    private static final ThreadLocal<String> currentTenantSlug = new ThreadLocal<>();

    private TenantContext() {}

    public static void setTenantId(UUID tenantId) {
        currentTenantId.set(tenantId);
    }

    public static UUID getTenantId() {
        return currentTenantId.get();
    }

    public static void setTenantSlug(String tenantSlug) {
        currentTenantSlug.set(tenantSlug);
    }

    public static String getTenantSlug() {
        return currentTenantSlug.get();
    }

    public static void clear() {
        currentTenantId.remove();
        currentTenantSlug.remove();
    }

    public static void setTenantId(String tenantId) {
    }
}
