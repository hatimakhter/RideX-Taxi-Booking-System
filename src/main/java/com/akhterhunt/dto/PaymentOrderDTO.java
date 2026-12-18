package com.akhterhunt.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PaymentOrderDTO {

    private final Long bookingId;

    private final String orderId;

    private final String keyId;

    private final Long amount;

    private final String currency;

}