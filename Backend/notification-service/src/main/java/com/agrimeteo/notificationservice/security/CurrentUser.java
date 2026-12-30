package com.agrimeteo.notificationservice.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Utilisateur du JWT. L'identifiant commun a tous les services est le nom d'utilisateur Keycloak. */
@Component
public class CurrentUser {

    public String id() {
        return authentication().getName();
    }

    public boolean isAdmin() {
        return authentication().getAuthorities().stream().anyMatch(a -> "ROLE_admin".equals(a.getAuthority()));
    }

    /** Un agriculteur n'accede qu'a ses propres donnees ; l'administrateur accede a tout. */
    public void checkOwner(String ownerId) {
        if (!isAdmin() && !id().equals(ownerId)) {
            throw new AccessDeniedException("Cette ressource appartient a un autre utilisateur.");
        }
    }

    private Authentication authentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
