package online_shop.reposiroty;

import online_shop.Entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {

    List<PaymentEntity> findByOrder_OrderIdOrderByCreatedAtDesc(Long orderId);

    Optional<PaymentEntity> findFirstByOrder_OrderIdAndPaymentStatus_StatusIdOrderByCreatedAtDesc(
            Long orderId,
            Long statusId
    );

    Optional<PaymentEntity> findByAuthority(String authority);
}