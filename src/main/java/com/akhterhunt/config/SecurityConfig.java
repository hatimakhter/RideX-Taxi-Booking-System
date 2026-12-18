package com.akhterhunt.config;

import java.io.IOException;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import lombok.RequiredArgsConstructor;

import com.akhterhunt.repository.UserRepository;
import com.akhterhunt.security.CustomUserDetailsService;
import com.akhterhunt.security.AccountStatusFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final UserRepository userRepository;

    private static final String WEBHOOK_ENDPOINT =
            "/api/webhooks/razorpay";


    /* =====================================
       PASSWORD ENCODER
    ===================================== */

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder(12);
    }


    /* =====================================
       AUTHENTICATION PROVIDER
    ===================================== */

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(
                        customUserDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        provider.setHideUserNotFoundExceptions(true);

        return provider;
    }


    /* =====================================
       SECURITY FILTER CHAIN
    ===================================== */

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {


        var webhookMatcher =
                PathPatternRequestMatcher
                        .withDefaults()
                        .matcher(
                                HttpMethod.POST,
                                WEBHOOK_ENDPOINT);


        http

            /* AUTHENTICATION PROVIDER */

            .authenticationProvider(
                    authenticationProvider())


            /* URL AUTHORIZATION */

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(
                        DispatcherType.ERROR)
                .permitAll()


                // Razorpay Webhook

                .requestMatchers(webhookMatcher)
                .permitAll()


                // Block other webhook requests

                .requestMatchers("/api/webhooks/**")
                .denyAll()


                // Public Pages

                .requestMatchers(
                        "/",
                        "/login",
                        "/register",
                        "/error",
                        "/favicon.ico",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/fonts/**"
                )
                .permitAll()


                // Admin Module

                .requestMatchers("/admin/**")
                .hasRole("ADMIN")


                // Customer Module

                .requestMatchers("/customer/**")
                .hasRole("CUSTOMER")


                // Driver Module

                .requestMatchers("/driver/**")
                .hasRole("DRIVER")


                // Dashboard

                .requestMatchers("/dashboard")
                .authenticated()


                // Other Requests

                .anyRequest()
                .authenticated()
            )


            /* FORM LOGIN */

            .formLogin(form -> form

                .loginPage("/login")

                .loginProcessingUrl("/login")

                .usernameParameter("email")

                .passwordParameter("password")

                .defaultSuccessUrl("/dashboard", true)

                .failureUrl("/login?error")

                .permitAll()
            )


            /* SECURE LOGOUT */

            .logout(logout -> logout

                .logoutUrl("/logout")

                .logoutSuccessUrl("/login?logout")

                .invalidateHttpSession(true)

                .clearAuthentication(true)

                .deleteCookies("JSESSIONID")

                .permitAll()
            )


            /* CSRF PROTECTION */

            .csrf(csrf -> csrf

                .csrfTokenRepository(
                        new HttpSessionCsrfTokenRepository())

                // Ignore only Razorpay Webhook POST

                .ignoringRequestMatchers(webhookMatcher)
            )


            /* SESSION MANAGEMENT */

            .sessionManagement(session -> session

                .sessionCreationPolicy(
                        SessionCreationPolicy.IF_REQUIRED)

                .sessionFixation(fixation ->
                        fixation.changeSessionId())
            )


            /* HTTP BASIC DISABLED */

            .httpBasic(AbstractHttpConfigurer::disable)


            /* EXCEPTION HANDLING */

            .exceptionHandling(exception -> exception

                .authenticationEntryPoint(
                        (request, response, authException) -> {

                    if (isJsonRequest(request)) {

                        writeJsonError(
                                response,
                                401,
                                "Authentication required");

                    } else {

                        response.sendRedirect(
                                request.getContextPath()
                                        + "/login");
                    }
                })


                .accessDeniedHandler(
                        (request, response, deniedException) -> {

                    if (isJsonRequest(request)) {

                        writeJsonError(
                                response,
                                403,
                                "Access denied or invalid CSRF token");

                    } else {

                        response.sendError(
                                HttpServletResponse.SC_FORBIDDEN);
                    }
                })
            )


            /* SECURITY HEADERS */

            .headers(headers -> headers

                .frameOptions(frame -> frame.deny())

                .contentTypeOptions(content -> {})

                .cacheControl(cache -> {})

                .referrerPolicy(referrer ->
                        referrer.policy(
                            ReferrerPolicy
                                .STRICT_ORIGIN_WHEN_CROSS_ORIGIN))

                .httpStrictTransportSecurity(hsts -> hsts

                    .includeSubDomains(false)

                    .maxAgeInSeconds(31536000)
                )
            )


            /* ACCOUNT STATUS FILTER */

            .addFilterBefore(
                    new AccountStatusFilter(userRepository),
                    CsrfFilter.class
            );


        return http.build();
    }


    /* =====================================
       CHECK JSON REQUEST
    ===================================== */

    private boolean isJsonRequest(
            HttpServletRequest request) {

        String accept = request.getHeader("Accept");

        String contentType = request.getContentType();

        return (accept != null &&
                accept.contains("application/json"))

                ||

               (contentType != null &&
                contentType.contains("application/json"));
    }


    /* =====================================
       JSON ERROR RESPONSE
    ===================================== */

    private void writeJsonError(

            HttpServletResponse response,

            int status,

            String message) throws IOException {

        response.setStatus(status);

        response.setContentType("application/json");

        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                """
                {
                    "success": false,
                    "status": %d,
                    "message": "%s"
                }
                """.formatted(status, message)
        );
    }
}