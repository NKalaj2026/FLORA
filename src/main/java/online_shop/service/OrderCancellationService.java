package online_shop.service;

import online_shop.Entity.OrderEntity;
import online_shop.reposiroty.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderCancellationService {

    private static final Logger logger =
            LoggerFactory.getLogger(OrderCancellationService.class);

    private final OrderRepository orderRepository;
    private final ExpiredOrderCancellationWorker cancellationWorker;

    public OrderCancellationService(
            OrderRepository orderRepository,
            ExpiredOrderCancellationWorker cancellationWorker) {
        this.orderRepository = orderRepository;
        this.cancellationWorker = cancellationWorker;
    }

    public int cancelExpiredOrders() {

        LocalDateTime cutoffTime =
                LocalDateTime.now().minusMinutes(60);

        List<OrderEntity> expiredOrders =
                orderRepository.findByStatusAndOrderDateBefore(
                        "PENDING_PAYMENT",
                        cutoffTime
                );

        int cancelledCount = 0;

        for (OrderEntity order : expiredOrders) {
            try {
                boolean cancelled = cancellationWorker.cancelIfExpired(
                        order.getOrderId(),
                        cutoffTime
                );

                if (cancelled) {
                    cancelledCount++;
                }

            } catch (Exception exception) {
                logger.error(
                        "Failed to cancel expired order ID: {}",
                        order.getOrderId(),
                        exception
                );
            }
        }

        return cancelledCount;
    }
}



