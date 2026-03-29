package com.ecommerce.controller;

import com.ecommerce.dto.PaymentResponse;
import com.ecommerce.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-intent/{orderId}")
    @Operation(summary = "Create Stripe payment intent for an order")
    public ResponseEntity<PaymentResponse> createPaymentIntent(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.createPaymentIntent(orderId));
    }

    @PostMapping("/success/{orderId}")
    @Operation(summary = "Mark order as PAID")
    public ResponseEntity<Void> paymentSuccess(@PathVariable Long orderId) {
        paymentService.handlePaymentSuccess(orderId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/failure/{orderId}")
    @Operation(summary = "Mark order as FAILED")
    public ResponseEntity<Void> paymentFailure(@PathVariable Long orderId) {
        paymentService.handlePaymentFailure(orderId);
        return ResponseEntity.ok().build();
    }
}
