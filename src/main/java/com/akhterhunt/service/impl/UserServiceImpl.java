package com.akhterhunt.service.impl;

import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;

import com.akhterhunt.dto.RegisterDTO;
import com.akhterhunt.entity.User;
import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;

import com.akhterhunt.repository.UserRepository;
import com.akhterhunt.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Logger logger =
            LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
            );


    /* =====================================
       REGISTER NEW USER
    ===================================== */

    @Override
    @Transactional
    public User registerUser(RegisterDTO dto) {

        // Validate Registration Information

        validateRegistration(dto);


        // Normalize User Information

        String name = dto.getName().trim();

        String email = dto.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String phone = dto.getPhone().trim();


        // Check Duplicate Email

        if (userRepository.existsByEmail(email)) {

            throw new BadRequestException(
                    "Email already registered");
        }


        // Check Duplicate Phone Number

        if (userRepository.existsByPhone(phone)) {

            throw new BadRequestException(
                    "Phone number already registered");
        }


        // Create User Object

        User user = new User();

        user.setName(name);

        user.setEmail(email);

        user.setPhone(phone);


        // Hash Password Using BCrypt

        user.setPassword(
                passwordEncoder.encode(
                        dto.getPassword()));


        // Assign Registration Role

        user.setRole(dto.getRole());

        user.setEnabled(true);


        // Save User Into Database

        try {

            User savedUser =
                    userRepository.saveAndFlush(user);

            logger.info(
                    "User registration saved. User ID: {}, Role: {}",
                    savedUser.getId(),
                    savedUser.getRole());

            return savedUser;

        } catch (DataIntegrityViolationException e) {

            logger.warn(
                    "Registration rejected due to database constraint");

            throw new BadRequestException(
                    "Registration could not be completed. "
                    + "Please check your information.");
        }
    }


    /* =====================================
       VALIDATE REGISTRATION
    ===================================== */

    private void validateRegistration(RegisterDTO dto) {

        // Validate DTO

        if (dto == null) {

            throw new BadRequestException(
                    "Registration information is required");
        }


        // Validate Name

        if (dto.getName() == null ||
                dto.getName().isBlank()) {

            throw new BadRequestException(
                    "Full name is required");
        }

        if (dto.getName().trim().length() > 100) {

            throw new BadRequestException(
                    "Name cannot exceed 100 characters");
        }


        // Validate Email

        if (dto.getEmail() == null ||
                dto.getEmail().isBlank()) {

            throw new BadRequestException(
                    "Email address is required");
        }

        String email = dto.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (email.length() > 254 ||
                !EMAIL_PATTERN.matcher(email).matches()) {

            throw new BadRequestException(
                    "Please enter a valid email address");
        }


        // Validate Phone Number

        if (dto.getPhone() == null ||
                dto.getPhone().isBlank()) {

            throw new BadRequestException(
                    "Phone number is required");
        }

        if (!dto.getPhone()
                .trim()
                .matches("[6-9][0-9]{9}")) {

            throw new BadRequestException(
                    "Please enter a valid 10-digit Indian mobile number");
        }


        // Validate Password

        if (dto.getPassword() == null ||
                dto.getPassword().isBlank()) {

            throw new BadRequestException(
                    "Password is required");
        }

        if (dto.getPassword().length() < 8 ||
                dto.getPassword().length() > 64) {

            throw new BadRequestException(
                    "Password must contain 8 to 64 characters");
        }


        // BCrypt Maximum Password Length

        if (dto.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadRequestException(
                    "Password cannot exceed 72 bytes");
        }


        // Validate Registration Role

        if (dto.getRole() != Role.CUSTOMER &&
                dto.getRole() != Role.DRIVER) {

            throw new BadRequestException(
                    "Only Customer and Driver registration is allowed");
        }
    }
}