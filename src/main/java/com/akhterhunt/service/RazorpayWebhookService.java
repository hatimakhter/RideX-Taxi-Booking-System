package com.akhterhunt.service;

public interface RazorpayWebhookService {

    void processWebhook(
            byte[] payload,
            String signature);
}