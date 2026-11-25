package online_shop.reposiroty;


import online_shop.Entity.OrderStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderStatusRepository extends JpaRepository<OrderStatusEntity, Long> {


    Optional<OrderStatusEntity> findByCode(String code);
}


