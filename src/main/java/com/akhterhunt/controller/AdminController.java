package com.akhterhunt.controller;

import java.security.Principal;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.akhterhunt.entity.User;
import com.akhterhunt.entity.DriverProfile;

import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.AdminService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminController.class);

    private final AdminService adminService;

    private final UserRepository userRepository;


    /* =====================================
       VERIFY AUTHENTICATED ADMIN
    ===================================== */

    private User getAuthenticatedAdmin(
            Principal principal) {

        if (principal == null ||
                principal.getName() == null ||
                principal.getName().isBlank()) {

            throw new UnauthorizedActionException(
                    "Authentication required");
        }

        User admin = userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                    new UnauthorizedActionException(
                            "Admin account not found"));

        if (admin.getRole() != Role.ADMIN) {

            throw new UnauthorizedActionException(
                    "Admin access required");
        }

        if (!admin.isEnabled()) {

            throw new UnauthorizedActionException(
                    "Your account is disabled");
        }

        return admin;
    }


    /* =====================================
       VALIDATE USER ID
    ===================================== */

    private void validateUserId(Long userId) {

        if (userId == null || userId <= 0) {

            throw new BadRequestException(
                    "Invalid user ID");
        }
    }


    /* =====================================
       VALIDATE REDIRECT PAGE
    ===================================== */

    private String getRedirectPage(String page) {

        if ("drivers".equals(page)) {

            return "redirect:/admin/drivers";
        }

        if ("customers".equals(page)) {

            return "redirect:/admin/customers";
        }

        throw new BadRequestException(
                "Invalid management page");
    }


    /* =====================================
       ADMIN DASHBOARD
    ===================================== */

    @GetMapping("/dashboard")
    public String dashboard(

            Principal principal,

            Model model) {

        User admin =
                getAuthenticatedAdmin(principal);


        // Admin Name

        model.addAttribute(
                "adminName",
                admin.getName());


        // Dashboard Statistics

        model.addAllAttributes(
                adminService.getDashboardStats());


        // Recent Five Bookings

        model.addAttribute(
                "bookings",

                adminService.getAllBookings()
                    .stream()
                    .limit(5)
                    .toList());

        return "admin/dashboard";
    }


    /* =====================================
       MANAGE CUSTOMERS
    ===================================== */

    @GetMapping("/customers")
    public String customers(

            Principal principal,

            Model model) {

        getAuthenticatedAdmin(principal);


        // Fetch All Customers

        model.addAttribute(
                "customers",
                adminService.getAllCustomers());

        return "admin/customers";
    }


    /* =====================================
       MANAGE DRIVERS
    ===================================== */

    @GetMapping("/drivers")
    public String drivers(

            Principal principal,

            Model model) {

        getAuthenticatedAdmin(principal);


        // Fetch All Drivers

        List<User> drivers =
                adminService.getAllDrivers();


        // Driver Profile Map

        Map<Long, DriverProfile> profiles =
                new HashMap<>();


        // Fetch Driver Profiles

        for (User driver : drivers) {

            adminService
                .getDriverProfile(driver.getId())

                .ifPresent(profile ->

                    profiles.put(
                            driver.getId(),
                            profile));
        }


        // Send Data To Frontend

        model.addAttribute(
                "drivers",
                drivers);

        model.addAttribute(
                "profiles",
                profiles);

        return "admin/drivers";
    }


    /* =====================================
       MANAGE BOOKINGS
    ===================================== */

    @GetMapping("/bookings")
    public String bookings(

            Principal principal,

            Model model) {

        getAuthenticatedAdmin(principal);


        // Fetch All Bookings

        model.addAttribute(
                "bookings",
                adminService.getAllBookings());

        return "admin/bookings";
    }


    /* =====================================
       ENABLE / DISABLE USER ACCOUNT
    ===================================== */

    @PostMapping("/users/{id}/status")
    public String updateUserStatus(

            @PathVariable("id")
            Long id,

            @RequestParam("enabled")
            boolean enabled,

            @RequestParam("page")
            String page,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        User admin =
                getAuthenticatedAdmin(principal);


        // Validate Redirect Before Updating Account

        String redirectPage =
                getRedirectPage(page);


        try {

            validateUserId(id);


            // Update User Account Status

            adminService.updateUserStatus(
                    id,
                    enabled);


            // Success Message

            redirectAttributes.addFlashAttribute(

                    "success",

                    enabled

                        ? "Account enabled successfully"

                        : "Account disabled successfully"
            );


            logger.info(
                "Account status updated. Admin ID: {}, User ID: {}, Enabled: {}",
                admin.getId(),
                id,
                enabled
            );

        } catch (BadRequestException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return redirectPage;
    }

}