package com.akhterhunt.security;

import java.security.Principal;
import java.util.Locale;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.akhterhunt.entity.User;
import com.akhterhunt.enums.Role;
import com.akhterhunt.exception.UnauthorizedActionException;
import com.akhterhunt.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountAuthorizationService {

    private final UserRepository userRepository;


    @Transactional(readOnly = true)
    public User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder
                    .getContext()
                    .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof
                    AnonymousAuthenticationToken) {

            throw new UnauthorizedActionException(
                    "Authentication required");
        }

        String email = authentication.getName();

        if (email == null || email.isBlank()) {

            throw new UnauthorizedActionException(
                    "Invalid authentication");
        }

        User user = userRepository
                .findByEmail(
                    email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                    new UnauthorizedActionException(
                            "Account not found"));

        if (!user.isEnabled() ||
                user.getRole() == null) {

            throw new UnauthorizedActionException(
                    "Account unavailable");
        }

        String expectedRole =
                "ROLE_" + user.getRole().name();

        boolean validRole =
                authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                        expectedRole.equals(
                            authority.getAuthority()));

        if (!validRole) {

            throw new UnauthorizedActionException(
                    "Invalid account role");
        }

        return user;
    }


    @Transactional(readOnly = true)
    public User getAuthenticatedUser(
            Principal principal) {

        if (principal == null) {

            throw new UnauthorizedActionException(
                    "Authentication required");
        }

        User user = getAuthenticatedUser();

        if (!user.getEmail().equalsIgnoreCase(
                principal.getName())) {

            throw new UnauthorizedActionException(
                    "Invalid authentication");
        }

        return user;
    }


    @Transactional(readOnly = true)
    public User requireRole(Role requiredRole) {

        User user = getAuthenticatedUser();

        validateRole(user, requiredRole);

        return user;
    }


    @Transactional(readOnly = true)
    public User requireRole(
            Principal principal,
            Role requiredRole) {

        User user =
                getAuthenticatedUser(principal);

        validateRole(user, requiredRole);

        return user;
    }


    private void validateRole(
            User user,
            Role requiredRole) {

        if (requiredRole == null ||
                user.getRole() != requiredRole) {

            throw new UnauthorizedActionException(
                    "Access denied");
        }
    }
}