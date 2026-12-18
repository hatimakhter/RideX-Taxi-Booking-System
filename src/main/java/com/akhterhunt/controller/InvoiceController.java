package com.akhterhunt.controller;

import java.security.Principal;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.akhterhunt.service.InvoiceService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/customer/invoice")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping("/download/{paymentId}")
    public ResponseEntity<byte[]> downloadInvoice(
            @PathVariable Long paymentId,
            Principal principal) {

        try {

            byte[] pdf = invoiceService.generateInvoice(
                    paymentId,
                    principal.getName());

            return ResponseEntity.ok()

                    .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=RideX-Invoice-"
                        + paymentId + ".pdf")

                    .header(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store")

                    .contentType(MediaType.APPLICATION_PDF)

                    .body(pdf);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().build();
        }
    }
}