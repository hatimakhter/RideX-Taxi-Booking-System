package com.akhterhunt.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.HexFormat;
import java.nio.charset.StandardCharsets;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;
import org.json.JSONException;
import org.json.JSONObject;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import com.akhterhunt.dto.PaymentOrderDTO;
import com.akhterhunt.dto.PaymentVerificationDTO;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.Payment;
import com.akhterhunt.entity.User;

import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.PaymentMethod;
import com.akhterhunt.enums.PaymentStatus;
import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.BookingRepository;
import com.akhterhunt.repository.PaymentRepository;
import com.akhterhunt.repository.UserRepository;

import com.razorpay.RazorpayClient;
import com.razorpay.OrderClient;
import com.razorpay.PaymentClient;
import com.razorpay.Order;
import com.razorpay.RazorpayException;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RazorpayClient razorpayClient;

    @Mock
    private OrderClient orderClient;

    @Mock
    private PaymentClient paymentClient;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private User customer;
    private User driver;
    private Booking booking;
    private Payment payment;

    private PaymentVerificationDTO verificationDTO;

    private static final String CUSTOMER_EMAIL =
            "customer@example.com";

    private static final String DRIVER_EMAIL =
            "driver@example.com";

    private static final String KEY_ID =
            "rzp_test_dummy";

    private static final String KEY_SECRET =
            "dummy_test_secret";

    private static final String ORDER_ID =
            "order_Test123";

    private static final String PAYMENT_ID =
            "pay_Test123";

    private static final Long BOOKING_ID = 101L;


    /* =====================================
       TEST DATA SETUP
    ===================================== */

    @BeforeEach
    void setUp() throws Exception {

        ReflectionTestUtils.setField(
                paymentService, "keyId", KEY_ID);

        ReflectionTestUtils.setField(
                paymentService, "keySecret", KEY_SECRET);

        ReflectionTestUtils.setField(
                razorpayClient, "orders", orderClient);

        ReflectionTestUtils.setField(
                razorpayClient, "payments", paymentClient);


        // Customer

        customer = new User();

        customer.setId(1L);
        customer.setName("Test Customer");
        customer.setEmail(CUSTOMER_EMAIL);
        customer.setRole(Role.CUSTOMER);
        customer.setEnabled(true);


        // Driver

        driver = new User();

        driver.setId(2L);
        driver.setName("Test Driver");
        driver.setEmail(DRIVER_EMAIL);
        driver.setRole(Role.DRIVER);
        driver.setEnabled(true);


        // Booking

        booking = new Booking();

        booking.setId(BOOKING_ID);
        booking.setCustomer(customer);
        booking.setDriver(driver);
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setFare(new BigDecimal("160.00"));


        // Payment

        payment = new Payment();

        payment.setId(501L);
        payment.setBooking(booking);
        payment.setAmount(new BigDecimal("160.00"));
        payment.setCurrency("INR");
        payment.setPaymentMethod(PaymentMethod.ONLINE);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setRazorpayOrderId(ORDER_ID);


        // Verification DTO

        verificationDTO = new PaymentVerificationDTO();

        verificationDTO.setBookingId(BOOKING_ID);
        verificationDTO.setRazorpayOrderId(ORDER_ID);
        verificationDTO.setRazorpayPaymentId(PAYMENT_ID);

        verificationDTO.setRazorpaySignature(
                generateSignature(ORDER_ID, PAYMENT_ID));
    }


    /* =====================================
       HELPER METHODS
    ===================================== */

    private void mockCustomerBooking() {

        when(userRepository.findByEmail(CUSTOMER_EMAIL))
                .thenReturn(Optional.of(customer));

        when(bookingRepository.findByIdForUpdate(BOOKING_ID))
                .thenReturn(Optional.of(booking));
    }


    private void mockDriverBooking() {

        when(userRepository.findByEmail(DRIVER_EMAIL))
                .thenReturn(Optional.of(driver));

        when(bookingRepository.findByIdForUpdate(BOOKING_ID))
                .thenReturn(Optional.of(booking));
    }


    private void mockPaymentOrder() {

        mockCustomerBooking();

        when(paymentRepository.findByRazorpayOrderId(ORDER_ID))
                .thenReturn(Optional.of(payment));
    }


    private String generateSignature(
            String orderId,
            String paymentId) throws Exception {

        String data = orderId + "|" + paymentId;

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec secretKey = new SecretKeySpec(
                KEY_SECRET.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");

        mac.init(secretKey);

        byte[] hash = mac.doFinal(
                data.getBytes(StandardCharsets.UTF_8));

        return HexFormat.of().formatHex(hash);
    }


    private void mockGatewayPayment(
            int amount,
            String status,
            String currency,
            String orderId) throws RazorpayException {

        com.razorpay.Payment gatewayPayment =
                mock(com.razorpay.Payment.class);

        when(gatewayPayment.<String>get("order_id"))
                .thenReturn(orderId);

        when(gatewayPayment.<String>get("status"))
                .thenReturn(status);

        when(gatewayPayment.<String>get("currency"))
                .thenReturn(currency);

        when(gatewayPayment.<Number>get("amount"))
                .thenReturn(amount);

        when(paymentClient.fetch(PAYMENT_ID))
                .thenReturn(gatewayPayment);
    }


    /* =====================================
       TEST 1: CREATE ONLINE PAYMENT ORDER
    ===================================== */

    @Test
    void testCreateOrderSuccess() throws RazorpayException, JSONException {

        mockCustomerBooking();

        Order order = mock(Order.class);

        when(order.<String>get("id"))
                .thenReturn(ORDER_ID);

        when(orderClient.create(any(JSONObject.class)))
                .thenReturn(order);


        PaymentOrderDTO result =
                paymentService.createOrder(
                        BOOKING_ID, CUSTOMER_EMAIL);


        assertNotNull(result);

        assertEquals(BOOKING_ID, result.getBookingId());

        assertEquals(ORDER_ID, result.getOrderId());

        assertEquals(KEY_ID, result.getKeyId());

        assertEquals(
                Long.valueOf(16000L),
                result.getAmount());

        assertEquals("INR", result.getCurrency());


        // Capture Razorpay Order Arguments

        ArgumentCaptor<JSONObject> orderCaptor =
                ArgumentCaptor.forClass(JSONObject.class);

        verify(orderClient).create(orderCaptor.capture());

        JSONObject options = orderCaptor.getValue();

        assertEquals(
                16000L,
                options.getLong("amount"));

        assertEquals(
                "INR",
                options.getString("currency"));

        assertEquals(
                "RID_101",
                options.getString("receipt"));


        // Capture Saved Payment

        ArgumentCaptor<Payment> paymentCaptor =
                ArgumentCaptor.forClass(Payment.class);

        verify(paymentRepository)
                .save(paymentCaptor.capture());

        Payment savedPayment = paymentCaptor.getValue();


        assertEquals(
                PaymentStatus.PENDING,
                savedPayment.getStatus());

        assertEquals(
                PaymentMethod.ONLINE,
                savedPayment.getPaymentMethod());

        assertEquals(
                ORDER_ID,
                savedPayment.getRazorpayOrderId());

        assertEquals(
                new BigDecimal("160.00"),
                savedPayment.getAmount());

        assertEquals(
                "INR",
                savedPayment.getCurrency());

        assertSame(
                booking,
                savedPayment.getBooking());
    }


    /* =====================================
       TEST 2: INVALID BOOKING ID
    ===================================== */

    @Test
    void testInvalidBookingId() {

        assertThrows(
                BadRequestException.class,
                () -> paymentService.createOrder(
                        -1L, CUSTOMER_EMAIL));

        verifyNoInteractions(
                userRepository,
                bookingRepository,
                paymentRepository,
                orderClient);
    }


    /* =====================================
       TEST 3: BOOKING NOT FOUND
    ===================================== */

    @Test
    void testBookingNotFound() {

        when(userRepository.findByEmail(CUSTOMER_EMAIL))
                .thenReturn(Optional.of(customer));

        when(bookingRepository.findByIdForUpdate(BOOKING_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.createOrder(
                        BOOKING_ID, CUSTOMER_EMAIL));

        verifyNoInteractions(
                paymentRepository,
                orderClient);
    }


    /* =====================================
       TEST 4: UNAUTHORIZED CUSTOMER
    ===================================== */

    @Test
    void testAnotherCustomerBooking() {

        mockCustomerBooking();

        User anotherCustomer = new User();

        anotherCustomer.setId(99L);

        booking.setCustomer(anotherCustomer);

        assertThrows(
                UnauthorizedActionException.class,
                () -> paymentService.createOrder(
                        BOOKING_ID, CUSTOMER_EMAIL));

        verifyNoInteractions(
                paymentRepository,
                orderClient);
    }


    /* =====================================
       TEST 5: INCOMPLETE RIDE
    ===================================== */

    @Test
    void testIncompleteRidePayment() {

        mockCustomerBooking();

        booking.setStatus(BookingStatus.PENDING);

        assertThrows(
                BadRequestException.class,
                () -> paymentService.createOrder(
                        BOOKING_ID, CUSTOMER_EMAIL));

        verifyNoInteractions(
                paymentRepository,
                orderClient);
    }


    /* =====================================
       TEST 6: ALREADY PAID BOOKING
    ===================================== */

    @Test
    void testAlreadyPaidBooking() {

        mockCustomerBooking();

        when(paymentRepository.existsByBookingIdAndStatus(
                BOOKING_ID, PaymentStatus.PAID))
                .thenReturn(true);

        assertThrows(
                BadRequestException.class,
                () -> paymentService.createOrder(
                        BOOKING_ID, CUSTOMER_EMAIL));

        verifyNoInteractions(orderClient);

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 7: REUSE PENDING ONLINE ORDER
    ===================================== */

    @Test
    void testReusePendingOrder() {

        mockCustomerBooking();

        when(paymentRepository
                .findByBookingIdOrderByCreatedAtDesc(BOOKING_ID))
                .thenReturn(List.of(payment));


        PaymentOrderDTO result =
                paymentService.createOrder(
                        BOOKING_ID, CUSTOMER_EMAIL);


        assertEquals(
                ORDER_ID,
                result.getOrderId());

        assertEquals(
                Long.valueOf(16000L),
                result.getAmount());

        verifyNoInteractions(orderClient);

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 8: CASH PAYMENT ALREADY PENDING
    ===================================== */

    @Test
    void testCashAlreadyPending() {

        mockCustomerBooking();

        payment.setPaymentMethod(PaymentMethod.CASH);

        when(paymentRepository
                .findByBookingIdOrderByCreatedAtDesc(BOOKING_ID))
                .thenReturn(List.of(payment));

        assertThrows(
                BadRequestException.class,
                () -> paymentService.createOrder(
                        BOOKING_ID, CUSTOMER_EMAIL));

        verifyNoInteractions(orderClient);

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 9: INVALID PAYMENT AMOUNT
    ===================================== */

    @Test
    void testInvalidPaymentAmount() {

        mockCustomerBooking();

        booking.setFare(BigDecimal.ZERO);

        assertThrows(
                BadRequestException.class,
                () -> paymentService.createOrder(
                        BOOKING_ID, CUSTOMER_EMAIL));

        verifyNoInteractions(orderClient);
    }


    /* =====================================
       TEST 10: RAZORPAY ORDER FAILURE
    ===================================== */

    @Test
    void testRazorpayOrderFailure() throws RazorpayException {

        mockCustomerBooking();

        when(orderClient.create(any(JSONObject.class)))
                .thenThrow(new RazorpayException(
                        "Test gateway failure"));

        assertThrows(
                BadRequestException.class,
                () -> paymentService.createOrder(
                        BOOKING_ID, CUSTOMER_EMAIL));

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 11: VERIFY PAYMENT SUCCESS
    ===================================== */

    @Test
    void testVerifyPaymentSuccess() throws RazorpayException {

        mockPaymentOrder();

        mockGatewayPayment(
                16000,
                "captured",
                "INR",
                ORDER_ID);

        when(paymentRepository.save(payment))
                .thenReturn(payment);


        Payment result =
                paymentService.verifyPayment(
                        verificationDTO, CUSTOMER_EMAIL);


        assertNotNull(result);

        assertEquals(
                PaymentStatus.PAID,
                result.getStatus());

        assertEquals(
                PAYMENT_ID,
                result.getRazorpayPaymentId());

        assertNotNull(result.getPaidAt());

        assertEquals(
                verificationDTO.getRazorpaySignature(),
                result.getRazorpaySignature());

        verify(paymentClient).fetch(PAYMENT_ID);

        verify(paymentRepository).save(payment);
    }


    /* =====================================
       TEST 12: INVALID PAYMENT SIGNATURE
    ===================================== */

    @Test
    void testInvalidSignature() {

        mockPaymentOrder();

        verificationDTO.setRazorpaySignature(
                "0".repeat(64));

        assertThrows(
                BadRequestException.class,
                () -> paymentService.verifyPayment(
                        verificationDTO, CUSTOMER_EMAIL));

        assertEquals(
                PaymentStatus.PENDING,
                payment.getStatus());

        verifyNoInteractions(paymentClient);

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 13: INVALID SIGNATURE FORMAT
    ===================================== */

    @Test
    void testInvalidSignatureFormat() {

        verificationDTO.setRazorpaySignature("invalid");

        assertThrows(
                BadRequestException.class,
                () -> paymentService.verifyPayment(
                        verificationDTO, CUSTOMER_EMAIL));

        verifyNoInteractions(
                userRepository,
                bookingRepository,
                paymentRepository,
                paymentClient);
    }


    /* =====================================
       TEST 14: PAYMENT AMOUNT MISMATCH
    ===================================== */

    @Test
    void testPaymentAmountMismatch() throws RazorpayException {

        mockPaymentOrder();

        mockGatewayPayment(
                100,
                "captured",
                "INR",
                ORDER_ID);

        assertThrows(
                BadRequestException.class,
                () -> paymentService.verifyPayment(
                        verificationDTO, CUSTOMER_EMAIL));

        assertEquals(
                PaymentStatus.PENDING,
                payment.getStatus());

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 15: PAYMENT NOT CAPTURED
    ===================================== */

    @Test
    void testPaymentNotCaptured() throws RazorpayException {

        mockPaymentOrder();

        mockGatewayPayment(
                16000,
                "authorized",
                "INR",
                ORDER_ID);

        assertThrows(
                BadRequestException.class,
                () -> paymentService.verifyPayment(
                        verificationDTO, CUSTOMER_EMAIL));

        assertEquals(
                PaymentStatus.PENDING,
                payment.getStatus());

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 16: PAYMENT ORDER MISMATCH
    ===================================== */

    @Test
    void testPaymentOrderMismatch() throws RazorpayException {

        mockPaymentOrder();

        mockGatewayPayment(
                16000,
                "captured",
                "INR",
                "order_Another123");

        assertThrows(
                BadRequestException.class,
                () -> paymentService.verifyPayment(
                        verificationDTO, CUSTOMER_EMAIL));

        assertEquals(
                PaymentStatus.PENDING,
                payment.getStatus());

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 17: INVALID CURRENCY
    ===================================== */

    @Test
    void testInvalidCurrency() throws RazorpayException {

        mockPaymentOrder();

        mockGatewayPayment(
                16000,
                "captured",
                "USD",
                ORDER_ID);

        assertThrows(
                BadRequestException.class,
                () -> paymentService.verifyPayment(
                        verificationDTO, CUSTOMER_EMAIL));

        assertEquals(
                PaymentStatus.PENDING,
                payment.getStatus());

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 18: IDEMPOTENT VERIFICATION
    ===================================== */

    @Test
    void testIdempotentVerification() {

        mockPaymentOrder();

        payment.setStatus(PaymentStatus.PAID);

        payment.setRazorpayPaymentId(PAYMENT_ID);


        Payment result =
                paymentService.verifyPayment(
                        verificationDTO, CUSTOMER_EMAIL);


        assertSame(payment, result);

        assertEquals(
                PaymentStatus.PAID,
                result.getStatus());

        verifyNoInteractions(paymentClient);

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 19: DUPLICATE PAYMENT ID
    ===================================== */

    @Test
    void testDuplicatePaymentId() {

        mockPaymentOrder();

        Payment existingPayment = new Payment();

        existingPayment.setId(999L);

        when(paymentRepository.findByRazorpayPaymentId(
                PAYMENT_ID))
                .thenReturn(Optional.of(existingPayment));

        assertThrows(
                BadRequestException.class,
                () -> paymentService.verifyPayment(
                        verificationDTO, CUSTOMER_EMAIL));

        verifyNoInteractions(paymentClient);

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 20: REQUEST CASH PAYMENT
    ===================================== */

    @Test
    void testRequestCashPayment() {

        mockCustomerBooking();

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> {

                    Payment saved =
                            invocation.getArgument(0);

                    saved.setId(501L);

                    return saved;
                });


        Payment result =
                paymentService.requestCashPayment(
                        BOOKING_ID, CUSTOMER_EMAIL);


        assertNotNull(result);

        assertEquals(
                PaymentMethod.CASH,
                result.getPaymentMethod());

        assertEquals(
                PaymentStatus.PENDING,
                result.getStatus());

        assertEquals(
                new BigDecimal("160.00"),
                result.getAmount());

        assertEquals("INR", result.getCurrency());

        assertNull(result.getPaidAt());

        verify(paymentRepository)
                .save(any(Payment.class));

        verifyNoInteractions(
                orderClient,
                paymentClient);
    }


    /* =====================================
       TEST 21: REUSE PENDING CASH PAYMENT
    ===================================== */

    @Test
    void testReusePendingCashPayment() {

        mockCustomerBooking();

        payment.setPaymentMethod(PaymentMethod.CASH);

        when(paymentRepository
                .findByBookingIdOrderByCreatedAtDesc(BOOKING_ID))
                .thenReturn(List.of(payment));


        Payment result =
                paymentService.requestCashPayment(
                        BOOKING_ID, CUSTOMER_EMAIL);


        assertSame(payment, result);

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 22: ONLINE PAYMENT ALREADY PENDING
    ===================================== */

    @Test
    void testOnlinePaymentAlreadyPending() {

        mockCustomerBooking();

        when(paymentRepository
                .findByBookingIdOrderByCreatedAtDesc(BOOKING_ID))
                .thenReturn(List.of(payment));

        assertThrows(
                BadRequestException.class,
                () -> paymentService.requestCashPayment(
                        BOOKING_ID, CUSTOMER_EMAIL));

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 23: DRIVER CONFIRMS CASH PAYMENT
    ===================================== */

    @Test
    void testConfirmCashPaymentSuccess() {

        mockDriverBooking();

        payment.setPaymentMethod(PaymentMethod.CASH);

        when(paymentRepository
                .findByBookingIdOrderByCreatedAtDesc(BOOKING_ID))
                .thenReturn(List.of(payment));


        paymentService.confirmCashPayment(
                BOOKING_ID, DRIVER_EMAIL);


        assertEquals(
                PaymentStatus.PAID,
                payment.getStatus());

        assertNotNull(payment.getPaidAt());

        verify(paymentRepository).save(payment);
    }


    /* =====================================
       TEST 24: UNAUTHORIZED DRIVER
    ===================================== */

    @Test
    void testUnauthorizedDriver() {

        mockDriverBooking();

        User anotherDriver = new User();

        anotherDriver.setId(99L);

        booking.setDriver(anotherDriver);

        assertThrows(
                UnauthorizedActionException.class,
                () -> paymentService.confirmCashPayment(
                        BOOKING_ID, DRIVER_EMAIL));

        verifyNoInteractions(paymentRepository);
    }


    /* =====================================
       TEST 25: NO PENDING CASH PAYMENT
    ===================================== */

    @Test
    void testNoPendingCashPayment() {

        mockDriverBooking();

        when(paymentRepository
                .findByBookingIdOrderByCreatedAtDesc(BOOKING_ID))
                .thenReturn(List.of());

        assertThrows(
                BadRequestException.class,
                () -> paymentService.confirmCashPayment(
                        BOOKING_ID, DRIVER_EMAIL));

        verify(paymentRepository, never())
                .save(any(Payment.class));
    }


    /* =====================================
       TEST 26: DISABLED CUSTOMER
    ===================================== */

    @Test
    void testDisabledCustomer() {

        customer.setEnabled(false);

        when(userRepository.findByEmail(CUSTOMER_EMAIL))
                .thenReturn(Optional.of(customer));

        assertThrows(
                UnauthorizedActionException.class,
                () -> paymentService.createOrder(
                        BOOKING_ID, CUSTOMER_EMAIL));

        verifyNoInteractions(
                bookingRepository,
                paymentRepository,
                orderClient);
    }


    /* =====================================
       TEST 27: CUSTOMER TRANSACTION HISTORY
    ===================================== */

    @Test
    void testCustomerTransactions() {

        when(userRepository.findByEmail(CUSTOMER_EMAIL))
                .thenReturn(Optional.of(customer));

        when(paymentRepository
                .findByBookingCustomerIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(payment));


        List<Payment> result =
                paymentService.getCustomerTransactions(
                        CUSTOMER_EMAIL);


        assertNotNull(result);

        assertEquals(1, result.size());

        assertEquals(
                Long.valueOf(501L),
                result.get(0).getId());

        verify(paymentRepository)
                .findByBookingCustomerIdOrderByCreatedAtDesc(1L);
    }


    /* =====================================
       TEST 28: ADMIN PAYMENT HISTORY
    ===================================== */

    @Test
    void testGetAllPayments() {

        when(paymentRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(payment));


        List<Payment> result =
                paymentService.getAllPayments();


        assertNotNull(result);

        assertEquals(1, result.size());

        verify(paymentRepository)
                .findAllByOrderByCreatedAtDesc();
    }
}