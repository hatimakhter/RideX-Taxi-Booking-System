package com.akhterhunt.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.akhterhunt.dto.RegisterDTO;
import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.service.UserService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;


    /* =====================================
       SHOW REGISTRATION FORM
    ===================================== */

    @GetMapping("/register")
    public String showRegisterForm(Model model) {

        model.addAttribute(
                "user", new RegisterDTO());

        return "register";
    }


    /* =====================================
       REGISTER NEW USER
    ===================================== */

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("user") RegisterDTO dto,
            BindingResult result,
            Model model) {


        // Validate Registration Form

        if (result.hasErrors()) {

            dto.setPassword(null);

            logger.debug(
                    "Registration form validation failed");

            return "register";
        }


        try {

            // Register Customer or Driver

            userService.registerUser(dto);

        } catch (BadRequestException e) {

            dto.setPassword(null);

            model.addAttribute(
                    "error", e.getMessage());

            return "register";
        }


        // Redirect After Successful Registration

        return "redirect:/login?registered";
    }


    /* =====================================
       SHOW LOGIN FORM
    ===================================== */

    @GetMapping("/login")
    public String showLoginForm() {

        return "login";
    }
}