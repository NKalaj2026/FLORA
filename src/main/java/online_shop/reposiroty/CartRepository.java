package online_shop.reposiroty;

import online_shop.Entity.CartEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

import jakarta.persistence.LockModeType;

public interface CartRepository extends JpaRepository<CartEntity, Long> {

    Optional<CartEntity> findByUser_UserId(Long userId);

    boolean existsByUser_UserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c FROM CartEntity c
            WHERE c.user.userId = :userId
            """)
    Optional<CartEntity> findByUserIdForUpdate(
            @Param("userId") Long userId
    );

}

