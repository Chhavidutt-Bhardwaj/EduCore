// File: sms-academic-service/src/main/java/com/sms/academic/config/TenantContext.java
package com.sms.academic.config;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TenantContext {
    
    private static final ThreadLocal<Long> currentTenant = new ThreadLocal<>();
    
    public static void setTenantId(Long tenantId) {
        log.debug("Setting tenant ID: {}", tenantId);
        currentTenant.set(tenantId);
    }
    
    public static Long getTenantId() {
        Long tenantId = currentTenant.get();
        log.debug("Getting tenant ID: {}", tenantId);
        return tenantId;
    }
    
    public static void clear() {
        log.debug("Clearing tenant context");
        currentTenant.remove();
    }
}