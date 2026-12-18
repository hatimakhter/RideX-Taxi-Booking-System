package com.akhterhunt.security;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import com.akhterhunt.entity.User;
import com.akhterhunt.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AccountStatusFilter
        extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    AccountStatusFilter.class);

    private final UserRepository userRepository;

    private static final String WEBHOOK_ENDPOINT =
            "/api/webhooks/razorpay";


    /* =====================================
       SKIP PUBLIC RESOURCES AND WEBHOOK
    ===================================== */

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request) {

        String path = request.getServletPath();

        return path.startsWith("/css/") ||
               path.startsWith("/js/") ||
               path.startsWith("/images/") ||
               path.startsWith("/fonts/") ||
               path.equals("/favicon.ico") ||
               path.equals("/error") ||
               path.equals("/logout") ||

               // Skip Razorpay Webhook POST Request

               (
                   "POST".equals(request.getMethod()) &&
                   WEBHOOK_ENDPOINT.equals(path)
               );
    }


    /* =====================================
       VALIDATE AUTHENTICATED ACCOUNT
    ===================================== */

    @Override
    protected void doFilterInternal(

            HttpServletRequest request,

            HttpServletResponse response,

            FilterChain filterChain)

            throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder
                    .getContext()
                    .getAuthentication();


        // Skip Unauthenticated Requests

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof
                    AnonymousAuthenticationToken) {

            filterChain.doFilter(request, response);

            return;
        }


        // Validate Email

        String email = authentication.getName();

        if (email == null || email.isBlank()) {

            terminateSession(
                    request,
                    response,
                    authentication);

            return;
        }


        // Fetch Current Account

        Optional<User> optionalUser =
                userRepository.findByEmail(
                    email.trim().toLowerCase(Locale.ROOT));


        // Check Account Status

        if (optionalUser.isEmpty() ||
                !optionalUser.get().isEnabled() ||
                optionalUser.get().getRole() == null) {

            logger.warn(
                    "Session terminated: account unavailable");

            terminateSession(
                    request,
                    response,
                    authentication);

            return;
        }


        // Check Current Role

        User user = optionalUser.get();

        String expectedAuthority =
                "ROLE_" + user.getRole().name();

        boolean validRole =
                authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                        expectedAuthority.equals(
                            authority.getAuthority()));


        if (!validRole) {

            logger.warn(
                    "Session terminated: account role changed");

            terminateSession(
                    request,
                    response,
                    authentication);

            return;
        }


        // Continue Request

        filterChain.doFilter(request, response);
    }


    /* =====================================
       TERMINATE INVALID SESSION
    ===================================== */

    private void terminateSession(

            HttpServletRequest request,

            HttpServletResponse response,

            Authentication authentication)

            throws IOException {

        SecurityContextLogoutHandler logoutHandler =
                new SecurityContextLogoutHandler();

        logoutHandler.setInvalidateHttpSession(true);

        logoutHandler.setClearAuthentication(true);

        logoutHandler.logout(
                request,
                response,
                authentication);


        String accept =
                request.getHeader("Accept");

        String contentType =
                request.getContentType();

        boolean jsonRequest =

                (accept != null &&
                    accept.contains("application/json"))

                ||

                (contentType != null &&
                    contentType.contains("application/json"));


        if (jsonRequest) {

            response.setStatus(
                    HttpServletResponse.SC_UNAUTHORIZED);

            response.setContentType(
                    "application/json");

            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(
                """
                {
                    "success": false,
                    "status": 401,
                    "message": "Session invalid. Please login again."
                }
                """
            );

            return;
        }


        response.sendRedirect(
                request.getContextPath()
                    + "/login?accountInvalid");
    }
}