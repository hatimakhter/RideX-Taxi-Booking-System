package com.akhterhunt.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {

        if (authentication.getAuthorities()
                .stream()
                .anyMatch(role ->
                    role.getAuthority().equals("ROLE_ADMIN"))) {

            return "redirect:/admin/dashboard";
        }

        if (authentication.getAuthorities()
                .stream()
                .anyMatch(role ->
                    role.getAuthority().equals("ROLE_DRIVER"))) {

            return "redirect:/driver/dashboard";
        }

        return "redirect:/customer/dashboard";
    }
}