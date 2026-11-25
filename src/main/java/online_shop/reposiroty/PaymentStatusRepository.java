package online_shop.reposiroty;

import online_shop.Entity.PaymentStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentStatusRepository extends JpaRepository<PaymentStatusEntity, Long> {


    Optional<PaymentStatusEntity> findByStatusCode(String statusCode);
}

