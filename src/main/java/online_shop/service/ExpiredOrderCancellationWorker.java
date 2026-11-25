package online_shop.service;

import online_shop.Entity.OrderEntity;
import online_shop.reposiroty.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ExpiredOrderCancellationWorker {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public ExpiredOrderCancellationWorker(
            OrderRepository orderRepository,
            OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean cancelIfExpired(
            Long orderId,
            LocalDateTime cutoffTime) {

        OrderEntity order = orderRepository
                .findByOrderIdForUpdate(orderId)
                .orElse(null);

        if (order == null) {
            return false;
        }

        if (order.getStatus() == null || !"PENDING_PAYMENT"
                .equals(order.getStatus().getCode())) {
            return false;
        }

        if (order.getOrderDate() == null ||
                !order.getOrderDate().isBefore(cutoffTime)) {
            return false;
        }

        orderService.updateOrderStatus(
                orderId,
                "CANCELLED"
        );

        return true;
    }
}

