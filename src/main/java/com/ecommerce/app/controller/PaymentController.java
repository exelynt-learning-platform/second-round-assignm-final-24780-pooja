package com.ecommerce.app.controller;

import com.ecommerce.app.dto.PaymentResponse;
import com.ecommerce.app.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-intent/{orderId}")
    @Operation(summary = "Create Stripe payment intent for an order")
    public ResponseEntity<PaymentResponse> createPaymentIntent(@AuthenticationPrincipal UserDetails userDetails,
                                                               @PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.createPaymentIntent(orderId, userDetails.getUsername()));
    }

    @PostMapping("/webhook")
    @Operation(summary = "Stripe webhook for payment events")
    public ResponseEntity<Void> handleWebhook(@RequestBody String payload,
                                              @RequestHeader("Stripe-Signature") String sigHeader) {
        // In production: verify webhook signature using Stripe.webhookSecret
        if (payload.contains("payment_intent.succeeded")) {
            String intentId = extractPaymentIntentId(payload);
            paymentService.handlePaymentSuccess(intentId);
        } else if (payload.contains("payment_intent.payment_failed")) {
            String intentId = extractPaymentIntentId(payload);
            paymentService.handlePaymentFailure(intentId);
        }
        return ResponseEntity.ok().build();
    }

    private String extractPaymentIntentId(String payload) {
        // Simplified extraction — use Stripe SDK's Event parsing in production
        int start = payload.indexOf("\"pi_");
        int end = payload.indexOf("\"", start + 1);
        return (start >= 0 && end > start) ? payload.substring(start + 1, end) : "";
    }
}
