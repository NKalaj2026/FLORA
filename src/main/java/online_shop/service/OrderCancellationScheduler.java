package online_shop.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderCancellationScheduler {

    private final OrderCancellationService orderCancellationService;

    public OrderCancellationScheduler(
            OrderCancellationService orderCancellationService) {
        this.orderCancellationService = orderCancellationService;
    }

    @Scheduled(fixedRate = 60000)
    public void cancelExpiredOrders() {

        //System.out.println("Order cancellation scheduler is running...");

        int cancelledCount =
                orderCancellationService.cancelExpiredOrders();

        if (cancelledCount > 0) {
            System.out.println(
                    "Automatically cancelled "
                            + cancelledCount
                            + " expired orders."
            );
        }
    }
}

