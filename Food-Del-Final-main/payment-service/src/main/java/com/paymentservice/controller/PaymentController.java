package com.paymentservice.controller;

import com.paymentservice.dto.CreatePaymentRequest;
import com.paymentservice.model.Payment;
import com.paymentservice.model.PaymentOption;
import com.paymentservice.service.PaymentOptionService;
import com.paymentservice.service.PaymentService;
import com.paymentservice.service.RazorpayService;
import com.razorpay.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService paymentService;
    private final PaymentOptionService paymentOptionService;
    private final RazorpayService razorpayService;

    @Autowired
    public PaymentController(
            PaymentService paymentService,
            PaymentOptionService paymentOptionService,
            RazorpayService razorpayService
    ) {
        this.paymentService = paymentService;
        this.paymentOptionService = paymentOptionService;
        this.razorpayService = razorpayService;
    }

    // Get all payment options (for the payment form)
    @GetMapping("/options")
    public ResponseEntity<List<PaymentOption>> getPaymentOptions() {
        return ResponseEntity.ok(paymentOptionService.getAllPaymentOptions());
    }

    // Create new payment (for demo, not Razorpay)
    @PostMapping
    public ResponseEntity<Payment> createPayment(@RequestBody CreatePaymentRequest request) {
        Payment savedPayment = paymentService.createPayment(request);
        return ResponseEntity.ok(savedPayment);
    }

    // Create a Razorpay order and return its details
    @PostMapping("/create-razorpay-order")
    public ResponseEntity<?> createRazorpayOrder(@RequestBody Map<String, Object> payload) {
        try {
            double amount = Double.parseDouble(payload.get("amount").toString());
            String receipt = payload.getOrDefault("receipt", "rcpt_" + System.currentTimeMillis()).toString();
            Order order = razorpayService.createOrder(amount, receipt);
            Map<String, Object> result = Map.of(
                    "id", order.get("id"),
                    "amount", order.get("amount"),
                    "currency", order.get("currency"),
                    "receipt", order.get("receipt"),
                    "status", order.get("status")
            );
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating Razorpay order: " + ex.getMessage());
        }
    }

    // Get payment attempt by paymentId
    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment> getPayment(@PathVariable Long paymentId) {
        Optional<Payment> paymentOpt = paymentService.getPaymentById(paymentId);
        return paymentOpt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Get all payment attempts for a specific order (user's history for that order)
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Payment>> getPaymentsByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getPaymentsByOrderId(orderId));
    }

    // (Optional for "admin/ops" - list all payments; not exposed in user UI)
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    // No update/delete endpoints for immutability and traceability
}