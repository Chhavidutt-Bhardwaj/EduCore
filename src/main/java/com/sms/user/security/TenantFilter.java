package com.sms.user.security;

import com.sms.user.entity.School;
import com.sms.user.repository.SchoolRepository;
import com.sms.user.security.jwt.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class TenantFilter extends OncePerRequestFilter {
    
    private final SchoolRepository schoolRepository;
    private final JwtTokenProvider jwtTokenProvider;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        try {
            // Extract subdomain from request
            String subdomain = extractSubdomain(request);
            
            if (StringUtils.hasText(subdomain)) {
                Optional<School> school = schoolRepository.findBySubdomain(subdomain);
                if (school.isPresent()) {
                    TenantContext.setTenantId(school.get().getId());
                    log.debug("Tenant context set from subdomain: {} -> ID: {}", subdomain, school.get().getId());
                }
            } else {
                // Try to extract from JWT token
                String jwt = getJwtFromRequest(request);
                if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                    Long schoolId = jwtTokenProvider.getSchoolIdFromToken(jwt);
                    TenantContext.setTenantId(schoolId);
                    log.debug("Tenant context set from JWT: {}", schoolId);
                }
            }
            
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
    
    private String extractSubdomain(HttpServletRequest request) {
        String serverName = request.getServerName();
        
        // Example: school1.sms.com -> extract "school1"
        // For localhost testing: Accept X-Tenant-ID header
        String tenantHeader = request.getHeader("X-Tenant-ID");
        if (StringUtils.hasText(tenantHeader)) {
            return tenantHeader;
        }
        
        if (serverName != null && serverName.contains(".")) {
            String[] parts = serverName.split("\\.");
            if (parts.length > 2) {
                return parts[0]; // Return subdomain
            }
        }
        
        return null;
    }
    
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}