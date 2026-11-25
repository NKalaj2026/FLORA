package online_shop.controller;

import online_shop.dto.PaymentRequestDto;
import online_shop.dto.PaymentResponseDto;
import online_shop.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders/{orderId}")
    public ResponseEntity<PaymentResponseDto> processPayment(
            @PathVariable Long orderId,
            @RequestBody PaymentRequestDto request) {

        PaymentResponseDto response =
                paymentService.processPayment(orderId, request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<List<PaymentResponseDto>> getPaymentsForOrder(
            @PathVariable Long orderId) {

        List<PaymentResponseDto> payments =
                paymentService.getPaymentsForOrder(orderId);

        return ResponseEntity.ok(payments);
    }

    @PostMapping("/orders/{orderId}/zarinpal")
    public ResponseEntity<PaymentResponseDto> startZarinPalPayment(
            @PathVariable Long orderId) {

        PaymentResponseDto response =
                paymentService.startZarinPalPayment(orderId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/zarinpal/callback")
    public ResponseEntity<PaymentResponseDto> zarinPalCallback(
            @RequestParam("Authority") String authority,
            @RequestParam("Status") String status) {

        PaymentResponseDto response =
                paymentService.handleZarinPalCallback(
                        authority,
                        status
                );

        return ResponseEntity.ok(response);
    }


}

