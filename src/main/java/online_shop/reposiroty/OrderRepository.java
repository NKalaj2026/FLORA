package online_shop.reposiroty;

import online_shop.Entity.OrderEntity;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {


    List<OrderEntity> findByUser_UserId(Long userId);

    //@Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT o
            FROM OrderEntity o
            WHERE o.status.code = :status
              AND o.orderDate < :cutoffTime
            """)
    List<OrderEntity> findByStatusAndOrderDateBefore(
            @Param("status") String status,
            @Param("cutoffTime") LocalDateTime cutoffTime
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT o
            FROM OrderEntity o
            WHERE o.orderId = :orderId
            """)
    Optional<OrderEntity> findByOrderIdForUpdate(
            @Param("orderId") Long orderId
    );

    Optional<OrderEntity> findByOrderIdAndUser_UserId(
            Long orderId,
            Long userId
    );
}
