package com.akhterhunt.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import com.akhterhunt.service.RazorpayWebhookService;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class RazorpayWebhookController {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    RazorpayWebhookController.class);

    private final RazorpayWebhookService webhookService;

    private static final int MAX_PAYLOAD_SIZE =
            1024 * 1024;


    /* =====================================
       RAZORPAY WEBHOOK ENDPOINT
    ===================================== */

    @PostMapping(
            value = "/razorpay",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>> receiveWebhook(

            @RequestBody(required = false)
            byte[] payload,

            @RequestHeader(
                    value = "X-Razorpay-Signature",
                    required = false
            )
            String signature) {


        // Step 1: Validate request body

        if (payload == null || payload.length == 0) {

            return buildResponse(
                    HttpStatus.BAD_REQUEST,
                    false,
                    "Empty webhook payload");
        }


        // Step 2: Validate payload size

        if (payload.length > MAX_PAYLOAD_SIZE) {

            return buildResponse(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    false,
                    "Webhook payload too large");
        }


        // Step 3: Validate signature header

        if (signature == null || signature.isBlank()) {

            return buildResponse(
                    HttpStatus.UNAUTHORIZED,
                    false,
                    "Missing webhook signature");
        }


        try {

            // Step 4: Process webhook

            webhookService.processWebhook(
                    payload,
                    signature);


            // Step 5: Return success response

            return buildResponse(
                    HttpStatus.OK,
                    true,
                    "Webhook processed successfully");


        } catch (UnauthorizedActionException exception) {

            logger.warn(
                    "Unauthorized Razorpay webhook request");

            return buildResponse(
                    HttpStatus.UNAUTHORIZED,
                    false,
                    "Invalid webhook signature");


        } catch (ResourceNotFoundException exception) {

            logger.warn(
                    "Webhook payment resource not found");

            return buildResponse(
                    HttpStatus.NOT_FOUND,
                    false,
                    "Payment resource not found");


        } catch (BadRequestException exception) {

            logger.warn(
                    "Invalid Razorpay webhook request");

            return buildResponse(
                    HttpStatus.BAD_REQUEST,
                    false,
                    "Invalid webhook request");


        } catch (Exception exception) {

            logger.error(
                    "Razorpay webhook processing failed",
                    exception);

            return buildResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    false,
                    "Webhook processing failed");
        }
    }


    /* =====================================
       BUILD JSON RESPONSE
    ===================================== */

    private ResponseEntity<Map<String, Object>> buildResponse(

            HttpStatus status,
            boolean success,
            String message) {

        return ResponseEntity
                .status(status)
                .body(Map.of(
                        "success", success,
                        "status", status.value(),
                        "message", message
                ));
    }
}