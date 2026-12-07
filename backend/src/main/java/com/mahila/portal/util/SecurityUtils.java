package com.mahila.portal.util;

import com.mahila.portal.exception.ForbiddenException;
import com.mahila.portal.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static CustomUserDetails getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new ForbiddenException("Authenticated user context not found.");
        }
        return details;
    }

    public static Long getCurrentUserId() {
        return getCurrentUser().getId();
    }
}
