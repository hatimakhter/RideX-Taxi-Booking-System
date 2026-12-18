"use strict";

document.addEventListener("DOMContentLoaded", function () {

    const container = document.getElementById("paymentContainer");

    // Stop if payment is already completed
    if (!container) {
        return;
    }

    const bookingId = container.dataset.bookingId;
    const fare = Number(container.dataset.fare);

    const payButton = document.getElementById("payButton");

    const payButtonText =
        document.getElementById("payButtonText");

    const payButtonIcon =
        document.getElementById("payButtonIcon");

    const paymentMessage =
        document.getElementById("paymentMessage");

    const paymentMethodNote =
        document.getElementById("paymentMethodNote");

    const securePaymentText =
        document.getElementById("securePaymentText");

    const testModeText =
        document.getElementById("testModeText");

    const paymentMethods =
        document.querySelectorAll('input[name="paymentMethod"]');


    // ==================================
    // VALIDATE REQUIRED ELEMENTS
    // ==================================

    if (!payButton ||
        !payButtonText ||
        !paymentMessage ||
        !paymentMethods.length) {

        console.error("Required payment elements are missing.");
        return;
    }


    // ==================================
    // PAYMENT STATE
    // ==================================

    let pendingVerification = null;

    let isProcessing = false;

    let paymentCompleted = false;


    // ==================================
    // DISPLAY MESSAGE
    // ==================================

    function showMessage(message, type) {

        paymentMessage.hidden = false;

        paymentMessage.className =
            "payment-message " + type;

        paymentMessage.textContent = message;
    }


    // ==================================
    // VALIDATE PAYMENT CONFIGURATION
    // ==================================

    if (!/^[1-9]\d*$/.test(bookingId || "") ||

        !Number.isSafeInteger(Number(bookingId)) ||

        !Number.isFinite(fare) ||

        fare <= 0) {

        showMessage(
            "Invalid booking or payment amount.",
            "error"
        );

        payButton.disabled = true;

        return;
    }


    if (typeof window.secureFetch !== "function") {

        showMessage(
            "Payment security could not initialize. Reload the page.",
            "error"
        );

        payButton.disabled = true;

        return;
    }


    // ==================================
    // GET SELECTED PAYMENT METHOD
    // ==================================

    function getPaymentMethod() {

        const selectedMethod = document.querySelector(
            'input[name="paymentMethod"]:checked'
        );

        return selectedMethod
            ? selectedMethod.value
            : null;
    }


    // ==================================
    // UPDATE PAYMENT BUTTON AND UI
    // ==================================

    function updateButton() {

        const selectedMethod = getPaymentMethod();

        const isCash = selectedMethod === "CASH";


        // Payment Method Information

        if (paymentMethodNote) {

            paymentMethodNote.textContent = isCash

                ? "Pay your driver directly. Your payment will remain pending until the driver confirms receiving the cash."

                : "Razorpay Checkout will open to complete your online payment.";
        }


        // Secure Payment Information

        if (securePaymentText) {

            securePaymentText.textContent = isCash

                ? "Cash payment requires driver confirmation"

                : "Online payments powered by Razorpay";
        }


        // Show Test Mode Only For Online Payment

        if (testModeText) {

            testModeText.hidden = isCash;
        }


        // Payment Completed

        if (paymentCompleted) {

            payButtonText.textContent =
                "Payment Submitted";

            payButton.disabled = true;

            if (payButtonIcon) {

                payButtonIcon.className =
                    "fa-solid fa-circle-check";
            }
        }


        // Loading State

        else if (isProcessing) {

            payButtonText.textContent =
                "Processing...";

            payButton.disabled = true;

            if (payButtonIcon) {

                payButtonIcon.className =
                    "fa-solid fa-spinner fa-spin";
            }
        }


        // Pending Verification

        else if (pendingVerification) {

            payButtonText.textContent =
                "Retry Verification";

            payButton.disabled = false;

            if (payButtonIcon) {

                payButtonIcon.className =
                    "fa-solid fa-rotate-right";
            }

            if (paymentMethodNote) {

                paymentMethodNote.textContent =
                    "Payment verification is pending. Retry verification instead of making another payment.";
            }
        }


        // Cash Payment

        else if (selectedMethod === "CASH") {

            payButtonText.textContent =
                "Request Cash Payment";

            payButton.disabled = false;

            if (payButtonIcon) {

                payButtonIcon.className =
                    "fa-solid fa-money-bill-wave";
            }
        }


        // Online Payment

        else if (selectedMethod === "ONLINE") {

            payButtonText.textContent =
                "Pay ₹" + fare.toFixed(2);

            payButton.disabled = false;

            if (payButtonIcon) {

                payButtonIcon.className =
                    "fa-solid fa-lock";
            }
        }


        // Invalid Payment Method

        else {

            payButtonText.textContent =
                "Select Payment Method";

            payButton.disabled = true;
        }
    }


    // ==================================
    // PAYMENT METHOD CHANGE EVENT
    // ==================================

    paymentMethods.forEach(method => {

        method.addEventListener("change", updateButton);

    });


    // ==================================
    // BUTTON LOADING STATE
    // ==================================

    function setLoading(loading) {

        isProcessing = loading;

        payButton.setAttribute(
            "aria-busy",
            String(loading)
        );


        // Disable Payment Method Selection

        paymentMethods.forEach(method => {

            method.disabled =

                loading ||

                pendingVerification !== null ||

                paymentCompleted;
        });

        updateButton();
    }


    // ==================================
    // SECURE POST REQUEST
    // ==================================

    async function postRequest(url, body = null) {

        const headers = {
            "Accept": "application/json"
        };

        const options = {
            method: "POST",
            headers: headers
        };


        // Add JSON Request Body

        if (body !== null) {

            headers["Content-Type"] =
                "application/json";

            options.body = JSON.stringify(body);
        }


        // Centralized CSRF Protection

        const response = await window.secureFetch(
            url,
            options
        );


        // Validate Response Type

        const contentType =
            response.headers.get("content-type") || "";


        if (!contentType.includes("application/json")) {

            throw new Error(
                "Unexpected server response. Please check your login."
            );
        }


        const data = await response.json();


        // Handle Backend Errors

        if (!response.ok) {

            throw new Error(

                data?.message ||

                "Payment request failed."
            );
        }

        return data;
    }


    // ==================================
    // VALIDATE RAZORPAY ORDER
    // ==================================

    function validateOrder(order) {

        if (!order ||

            typeof order.keyId !== "string" ||

            !order.keyId.trim() ||

            typeof order.orderId !== "string" ||

            !/^order_[a-zA-Z0-9]+$/.test(order.orderId) ||

            !Number.isSafeInteger(order.amount) ||

            order.amount <= 0 ||

            order.currency !== "INR") {

            throw new Error(
                "Invalid payment order received from server."
            );
        }


        // Validate Booking ID

        if (String(order.bookingId) !== bookingId) {

            throw new Error(
                "Payment order does not match this booking."
            );
        }


        // Validate Displayed Fare Against Server Amount

        if (order.amount !== Math.round(fare * 100)) {

            throw new Error(
                "Payment amount has changed. Reload the page before paying."
            );
        }
    }


    // ==================================
    // VERIFY RAZORPAY PAYMENT
    // ==================================

    async function verifyPayment() {

        if (!pendingVerification ||
            paymentCompleted) {

            return;
        }

        setLoading(true);

        try {

            const result = await postRequest(

                "/customer/payment/verify",

                pendingVerification
            );


            // Validate Verification Response

            if (!result || result.success !== true) {

                throw new Error(

                    result?.message ||

                    "Verification failed."
                );
            }


            // Validate Internal Payment ID

            if (!/^[1-9]\d*$/.test(
                String(result.paymentId || "")
            )) {

                throw new Error(
                    "Invalid payment confirmation received."
                );
            }


            // Payment Successfully Verified

            paymentCompleted = true;

            pendingVerification = null;


            showMessage(
                "Payment verified successfully!",
                "success"
            );

            setLoading(false);


            // Redirect To Payment Success Page

            window.location.assign(

                "/customer/payment/success/" +

                encodeURIComponent(result.paymentId)
            );


        } catch (error) {

            showMessage(

                "Payment verification pending. Do not pay again. " +

                error.message,

                "error"
            );

            setLoading(false);
        }
    }


    // ==================================
    // ONLINE PAYMENT
    // ==================================

    async function onlinePayment() {

        // Prevent Duplicate Payment Requests

        if (isProcessing ||

            paymentCompleted ||

            pendingVerification) {

            return;
        }

        setLoading(true);

        try {

            // Validate Razorpay SDK

            if (typeof window.Razorpay !== "function") {

                throw new Error(
                    "Razorpay could not load. Check your internet connection."
                );
            }


            // Create Razorpay Order From Backend

            const order = await postRequest(

                "/customer/payment/create-order/" +

                encodeURIComponent(bookingId)
            );


            // Validate Backend Order

            validateOrder(order);


            let checkoutSucceeded = false;


            // ==================================
            // RAZORPAY CHECKOUT OPTIONS
            // ==================================

            const options = {

                key: order.keyId,

                amount: order.amount,

                currency: order.currency,

                name: "RideX",

                description: "Taxi Ride Payment",

                order_id: order.orderId,


                // Modern RideX Theme

                theme: {

                    color: "#111827"
                },


                // ==================================
                // PAYMENT SUCCESS HANDLER
                // ==================================

                handler: async function (response) {

                    if (checkoutSucceeded ||

                        paymentCompleted) {

                        return;
                    }


                    checkoutSucceeded = true;


                    // Store Payment Verification Details

                    pendingVerification = {

                        bookingId: Number(bookingId),

                        razorpayOrderId:
                            response.razorpay_order_id,

                        razorpayPaymentId:
                            response.razorpay_payment_id,

                        razorpaySignature:
                            response.razorpay_signature
                    };


                    // Verify Payment On Backend

                    await verifyPayment();
                },


                // ==================================
                // CHECKOUT CLOSED
                // ==================================

                modal: {

                    ondismiss: function () {

                        if (!checkoutSucceeded &&

                            !pendingVerification &&

                            !paymentCompleted) {

                            showMessage(

                                "Checkout closed. If money was deducted, check your transactions before retrying.",

                                "info"
                            );

                            setLoading(false);
                        }
                    }
                }
            };


            // ==================================
            // INITIALIZE RAZORPAY
            // ==================================

            const razorpay =
                new window.Razorpay(options);


            // ==================================
            // PAYMENT FAILED EVENT
            // ==================================

            razorpay.on("payment.failed", function () {

                if (checkoutSucceeded ||

                    paymentCompleted) {

                    return;
                }

                showMessage(

                    "Payment failed. You can retry in checkout. If money was deducted, check your transactions first.",

                    "error"
                );
            });


            // Open Razorpay Checkout

            razorpay.open();


        } catch (error) {

            showMessage(

                error.message ||

                "Unable to initialize payment.",

                "error"
            );

            setLoading(false);
        }
    }


    // ==================================
    // CASH PAYMENT
    // ==================================

    async function cashPayment() {

        // Prevent Duplicate Payment Requests

        if (isProcessing ||

            paymentCompleted ||

            pendingVerification) {

            return;
        }


        // Confirm Cash Payment

        const confirmed = window.confirm(

            "Do you want to pay cash directly to your driver? Your payment will remain pending until the driver confirms receiving it."
        );


        if (!confirmed) {

            return;
        }


        setLoading(true);


        try {

            // Create Cash Payment Request

            const result = await postRequest(

                "/customer/payment/cash/" +

                encodeURIComponent(bookingId)
            );


            // Validate Backend Response

            if (!result || result.success !== true) {

                throw new Error(

                    result?.message ||

                    "Cash payment request failed."
                );
            }


            // Cash Payment Request Submitted

            paymentCompleted = true;


            showMessage(

                "Cash payment requested. Awaiting driver confirmation.",

                "success"
            );


            setLoading(false);


            // Redirect To Transactions

            window.location.assign(

                "/customer/payment/transactions"
            );


        } catch (error) {

            showMessage(

                error.message ||

                "Cash payment request failed.",

                "error"
            );

            setLoading(false);
        }
    }


    // ==================================
    // PAYMENT BUTTON CLICK
    // ==================================

    payButton.addEventListener("click", async function (event) {

        event.preventDefault();


        // Prevent Duplicate Clicks

        if (isProcessing || paymentCompleted) {

            return;
        }


        // Retry Existing Payment Verification

        if (pendingVerification) {

            await verifyPayment();

            return;
        }


        const selectedMethod = getPaymentMethod();


        // Online Payment

        if (selectedMethod === "ONLINE") {

            await onlinePayment();
        }


        // Cash Payment

        else if (selectedMethod === "CASH") {

            await cashPayment();
        }


        // Invalid Payment Method

        else {

            showMessage(

                "Please select a valid payment method.",

                "error"
            );
        }
    });


    // ==================================
    // INITIALIZE PAYMENT PAGE
    // ==================================

    setLoading(false);

});