package com.carrental.system.controller;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.PaymentDTO;
import com.carrental.system.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllPayments() {
        return respond(paymentService.getAllPayments(0), true);
    }

    // Declared before "/{paymentId}" so Spring's more-specific literal path matches first
    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<?>> getTotalRevenue() {
        return respond(paymentService.getTotalRevenue(), false);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse<?>> getPayment(@PathVariable int paymentId) {
        return respond(paymentService.getAllPayments(paymentId), true);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> addPayment(@RequestBody PaymentDTO payment) {
        return respond(paymentService.addPayment(payment), false);
    }

    @PutMapping("/status/{paymentId}/{status}")
    public ResponseEntity<ApiResponse<?>> updatePaymentStatus(@PathVariable int paymentId, @PathVariable String status) {
        return respond(paymentService.updatePaymentStatus(paymentId, status), false);
    }

    @DeleteMapping("/{paymentId}")
    public ResponseEntity<ApiResponse<?>> deletePayment(@PathVariable int paymentId) {
        return respond(paymentService.deletePayment(paymentId), false);
    }

    private ResponseEntity<ApiResponse<?>> respond(ApiResponse<?> result, boolean notFoundOnFail) {
        if (result.isStatus()) {
            return ResponseEntity.ok(result);
        }
        return notFoundOnFail ? ResponseEntity.status(404).body(result) : ResponseEntity.badRequest().body(result);
    }
}
