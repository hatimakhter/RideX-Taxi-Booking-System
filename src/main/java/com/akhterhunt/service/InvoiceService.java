package com.akhterhunt.service;

import java.io.ByteArrayOutputStream;
import java.awt.Color;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.Payment;
import com.akhterhunt.entity.User;

import com.akhterhunt.enums.PaymentStatus;
import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.PaymentRepository;
import com.akhterhunt.security.AccountAuthorizationService;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private static final Logger logger =
            LoggerFactory.getLogger(InvoiceService.class);

    private final PaymentRepository paymentRepository;

    private final AccountAuthorizationService
            accountAuthorizationService;


    /* =====================================
       GENERATE PAYMENT INVOICE
    ===================================== */

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER')")
    public byte[] generateInvoice(
            Long paymentId, String email) {


        // Validate Authenticated Customer

        User authenticatedCustomer =
                accountAuthorizationService
                    .requireRole(Role.CUSTOMER);


        // Validate Email

        if (email == null ||
                email.isBlank() ||
                !authenticatedCustomer.getEmail()
                    .equalsIgnoreCase(email.trim())) {

            throw new UnauthorizedActionException(
                    "Access denied");
        }


        // Validate Payment ID

        if (paymentId == null || paymentId <= 0) {

            throw new BadRequestException(
                    "Invalid payment ID");
        }


        // Fetch Payment

        Payment payment = paymentRepository
                .findById(paymentId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Payment not found"));


        // Validate Booking

        Booking booking = payment.getBooking();

        if (booking == null ||
                booking.getCustomer() == null) {

            throw new ResourceNotFoundException(
                    "Booking details not found");
        }


        User customer = booking.getCustomer();


        // Verify Customer Ownership

        if (!authenticatedCustomer.getId()
                .equals(customer.getId())) {

            logger.warn(
                    "Unauthorized invoice access: customerId={}, paymentId={}",
                    authenticatedCustomer.getId(),
                    paymentId);

            throw new UnauthorizedActionException(
                    "Access denied");
        }


        // Only Paid Invoices Are Allowed

        if (payment.getStatus() != PaymentStatus.PAID) {

            throw new BadRequestException(
                    "Payment is not completed");
        }


        // Validate Payment Amount

        if (payment.getAmount() == null ||
                payment.getAmount().signum() <= 0) {

            throw new BadRequestException(
                    "Invalid payment amount");
        }


        /* =================================
           PDF DOCUMENT CONFIGURATION
        ================================= */

        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        Document document = new Document(
                PageSize.A4, 40, 40, 40, 40);

        try {

            PdfWriter.getInstance(document, output);

            document.open();


            // PDF Metadata

            document.addTitle(
                    "RideX Invoice - INV-" + payment.getId());

            document.addAuthor("RideX");

            document.addSubject("Ride Payment Invoice");


            /* =================================
               FONT CONFIGURATION
            ================================= */

            Font titleFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD,
                    30,
                    new Color(20, 20, 20));

            Font headingFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD,
                    18);

            Font normalFont = FontFactory.getFont(
                    FontFactory.HELVETICA,
                    11);

            Font boldFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD,
                    12);


            /* =================================
               COMPANY INFORMATION
            ================================= */

            Paragraph company =
                    new Paragraph("RideX.", titleFont);

            document.add(company);

            document.add(new Paragraph(
                    "Taxi Booking System", normalFont));

            document.add(new Paragraph(" "));


            /* =================================
               INVOICE HEADING
            ================================= */

            Paragraph heading = new Paragraph(
                    "PAYMENT INVOICE", headingFont);

            heading.setAlignment(Element.ALIGN_CENTER);

            document.add(heading);

            document.add(new Paragraph(" "));


            /* =================================
               INVOICE INFORMATION
            ================================= */

            document.add(new Paragraph(
                    "Invoice ID: INV-" + payment.getId(),
                    normalFont));

            document.add(new Paragraph(
                    "Ride ID: RX" + booking.getId(),
                    normalFont));

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern(
                            "dd MMM yyyy, hh:mm a");

            if (payment.getPaidAt() != null) {

                document.add(new Paragraph(
                        "Payment Date: " +
                        payment.getPaidAt().format(formatter),
                        normalFont));
            }

            document.add(new Paragraph(" "));


            /* =================================
               CUSTOMER DETAILS
            ================================= */

            document.add(new Paragraph(
                    "CUSTOMER DETAILS", boldFont));

            document.add(new Paragraph(
                    "Name: " + safeText(customer.getName()),
                    normalFont));

            document.add(new Paragraph(
                    "Email: " + safeText(customer.getEmail()),
                    normalFont));

            document.add(new Paragraph(
                    "Phone: " + safeText(customer.getPhone()),
                    normalFont));

            document.add(new Paragraph(" "));


            /* =================================
               RIDE DETAILS
            ================================= */

            document.add(new Paragraph(
                    "RIDE DETAILS", boldFont));

            document.add(new Paragraph(" "));


            // Create Invoice Table

            PdfPTable table = new PdfPTable(2);

            table.setWidthPercentage(100);

            table.setWidths(new float[]{1, 2});

            table.setHeaderRows(1);


            // Table Headers

            addHeader(table, "Description");

            addHeader(table, "Details");


            // Pickup Location

            addRow(
                    table,
                    "Pickup Location",
                    booking.getPickupLocation());


            // Drop Location

            addRow(
                    table,
                    "Drop Location",
                    booking.getDropLocation());


            // Vehicle Type

            addRow(
                    table,
                    "Vehicle Type",
                    booking.getVehicleType() != null
                        ? booking.getVehicleType().name()
                        : "N/A");


            // Distance

            addRow(
                    table,
                    "Distance",
                    booking.getDistance() != null
                        ? booking.getDistance() + " km"
                        : "N/A");


            // Driver Name

            if (booking.getDriver() != null) {

                addRow(
                        table,
                        "Driver Name",
                        booking.getDriver().getName());
            }


            // Payment Method

            addRow(
                    table,
                    "Payment Method",
                    payment.getPaymentMethod() != null
                        ? payment.getPaymentMethod().name()
                        : "N/A");


            // Payment Status

            addRow(
                    table,
                    "Payment Status",
                    payment.getStatus().name());


            // Razorpay Payment ID

            if (payment.getRazorpayPaymentId() != null &&
                    !payment.getRazorpayPaymentId().isBlank()) {

                addRow(
                        table,
                        "Razorpay Payment ID",
                        payment.getRazorpayPaymentId());
            }


            // Currency And Amount

            String currency =
                    payment.getCurrency() != null &&
                    !payment.getCurrency().isBlank()
                        ? payment.getCurrency()
                        : "INR";

            String totalAmount =
                    currency + " " +
                    payment.getAmount().toPlainString();


            // Total Paid Amount

            addRow(
                    table,
                    "Total Amount Paid",
                    totalAmount);


            document.add(table);

            document.add(new Paragraph(" "));


            /* =================================
               TOTAL PAYMENT
            ================================= */

            Paragraph total = new Paragraph(
                    "Total Paid: " + totalAmount,
                    headingFont);

            total.setAlignment(Element.ALIGN_RIGHT);

            document.add(total);

            document.add(new Paragraph(" "));


            /* =================================
               THANK YOU MESSAGE
            ================================= */

            Paragraph thanks = new Paragraph(
                    "Thank you for riding with RideX!",
                    boldFont);

            thanks.setAlignment(Element.ALIGN_CENTER);

            document.add(thanks);


            /* =================================
               INVOICE FOOTER
            ================================= */

            Paragraph footer = new Paragraph(
                    "This is a computer-generated invoice.",
                    normalFont);

            footer.setAlignment(Element.ALIGN_CENTER);

            document.add(footer);


        } catch (DocumentException e) {

            logger.error(
                    "Invoice generation failed: paymentId={}",
                    paymentId,
                    e);

            throw new IllegalStateException(
                    "Unable to generate invoice", e);

        } finally {

            if (document.isOpen()) {

                document.close();
            }
        }


        logger.info(
                "Invoice generated: paymentId={}, customerId={}",
                paymentId,
                authenticatedCustomer.getId());


        return output.toByteArray();
    }


    /* =====================================
       ADD TABLE HEADER
    ===================================== */

    private void addHeader(
            PdfPTable table,
            String text) {

        Font font = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                12);

        PdfPCell cell = new PdfPCell(
                new Phrase(safeText(text), font));

        cell.setBackgroundColor(
                new Color(250, 204, 21));

        cell.setPadding(12);

        table.addCell(cell);
    }


    /* =====================================
       ADD TABLE ROW
    ===================================== */

    private void addRow(
            PdfPTable table,
            String label,
            String value) {

        PdfPCell labelCell = new PdfPCell(
                new Phrase(safeText(label)));

        labelCell.setPadding(10);

        labelCell.setBackgroundColor(
                new Color(245, 245, 245));


        PdfPCell valueCell = new PdfPCell(
                new Phrase(safeText(value)));

        valueCell.setPadding(10);


        table.addCell(labelCell);

        table.addCell(valueCell);
    }


    /* =====================================
       NULL SAFE TEXT
    ===================================== */

    private String safeText(String value) {

        return value == null || value.isBlank()
                ? "N/A"
                : value;
    }
}