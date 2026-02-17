// File: sms-academic-service/src/main/java/com/sms/academic/config/TenantFilter.java
package com.sms.academic.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class TenantFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        try {
            // Extract school ID from header (set by API Gateway or previous filter)
            String schoolIdHeader = request.getHeader("X-School-ID");
            
            if (StringUtils.hasText(schoolIdHeader)) {
                try {
                    Long schoolId = Long.parseLong(schoolIdHeader);
                    TenantContext.setTenantId(schoolId);
                    log.debug("Tenant context set from header: {}", schoolId);
                } catch (NumberFormatException e) {
                    log.error("Invalid school ID format: {}", schoolIdHeader);
                }
            }
            
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}