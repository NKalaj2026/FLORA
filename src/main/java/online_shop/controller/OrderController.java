package online_shop.controller;

import online_shop.Entity.OrderEntity;
import online_shop.service.OrderService;
import online_shop.dto.OrderDto;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ثبت سفارش از روی سبد خرید
    @PostMapping("/users/{userId}")
    public ResponseEntity<OrderDto> createOrder(
            @PathVariable Long userId,
            @RequestParam Long addressId) {

        return ResponseEntity.status(201)
                .body(OrderDto.fromEntity(orderService.createOrder(userId, addressId)));
    }

    // دریافت تمام سفارش‌های یک کاربر
    @GetMapping("/users/{userId}")
    public ResponseEntity<List<OrderDto>> getOrdersByUserId(@PathVariable Long userId) {
        List<OrderDto> orders = orderService.getOrdersByUserId(userId)
                .stream()
                .map(OrderDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(orders);
    }

    // دریافت سفارش با شناسه سفارش
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(
                OrderDto.fromEntity(orderService.getOrderById(orderId))
        );
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody Map<String, String> request) {

        return ResponseEntity.ok(
                OrderDto.fromEntity(orderService.updateOrderStatus(orderId, request.get("status")))
        );
    }

}



