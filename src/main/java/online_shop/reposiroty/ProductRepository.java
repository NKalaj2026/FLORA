package online_shop.reposiroty;

import online_shop.Entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductEntity, Long>,
        JpaSpecificationExecutor<ProductEntity> {

    Page<ProductEntity> findByCategory_CategoryId(Long categoryId, Pageable pageable);

    @Query("""
            SELECT p FROM ProductEntity p
            WHERE p.isDeleted = false
            """)
    Page<ProductEntity> findAllNotDeleted(Pageable pageable);

    @Query("""
            SELECT p FROM ProductEntity p
            WHERE p.category.categoryId = :categoryId
            AND p.isDeleted = false
            """)
    Page<ProductEntity> findActiveProductsByCategory(
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p FROM ProductEntity p
            WHERE p.productId = :productId
            """)
    Optional<ProductEntity> findByProductIdForUpdate(
            @Param("productId") Long productId
    );
}



