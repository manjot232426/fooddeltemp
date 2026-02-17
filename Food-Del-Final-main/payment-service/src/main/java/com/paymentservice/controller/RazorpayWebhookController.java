package com.paymentservice.controller;

import com.paymentservice.model.PaymentStatus;
import com.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.util.stream.Collectors;
import org.json.JSONObject;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/payments")
public class RazorpayWebhookController {

    private final PaymentService paymentService;

    @Value("${razorpay.webhook.secret:}")
    private String webhookSecret;

    public RazorpayWebhookController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/razorpay-webhook")
    public ResponseEntity<String> handleWebhook(
            HttpServletRequest request,
            @RequestHeader("X-Razorpay-Signature") String signature) {
        try {
            // Read request body
            String payload;
            try (BufferedReader reader = request.getReader()) {
                payload = reader.lines().collect(Collectors.joining(System.lineSeparator()));
            }

            // Verify signature
            if (!verifySignature(payload, signature, webhookSecret)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid signature");
            }

            // Parse webhook data
            JSONObject webhookJson = new JSONObject(payload);
            String event = webhookJson.optString("event");
            JSONObject payloadEntity = webhookJson.getJSONObject("payload");
            String razorpayOrderId = null;
            String razorpayPaymentId = null;

            if (payloadEntity.has("payment")) {
                JSONObject payment = payloadEntity.getJSONObject("payment").getJSONObject("entity");
                razorpayOrderId = payment.optString("order_id");
                razorpayPaymentId = payment.optString("id");
            }

            if (razorpayOrderId != null) {
                PaymentStatus status = PaymentStatus.FAILED;
                if ("payment.captured".equals(event)) {
                    status = PaymentStatus.SUCCESS;
                } else if ("payment.failed".equals(event)) {
                    status = PaymentStatus.FAILED;
                }
                // You should implement this service method to update by Razorpay order ID
                paymentService.updatePaymentStatusByRazorpayOrderId(razorpayOrderId, status, razorpayPaymentId);
            }

            return ResponseEntity.ok("Webhook handled");
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Webhook error");
        }
    }

    // HMAC SHA256 signature check for Razorpay webhook
    private boolean verifySignature(String payload, String actualSignature, String secret) {
        try {
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
            sha256_HMAC.init(secret_key);
            byte[] hash = sha256_HMAC.doFinal(payload.getBytes());
            String generatedSignature = new String(Base64.getEncoder().encode(hash));
            return actualSignature.equals(generatedSignature);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    // private boolean verifySignature(String payload, String actualSignature, String secret) {
    // // For local/Postman tests ONLY
    // return true;
//}
}