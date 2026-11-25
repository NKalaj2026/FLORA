package online_shop.reposiroty;

import online_shop.Entity.CategoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    // جستجو در نام دسته‌بندی‌ها همراه با صفحه‌بندی
    Page<CategoryEntity> findByCategoryNameContainingIgnoreCase(String name, Pageable pageable);

    // دریافت دسته‌بندی‌های حذف‌نشده
    @Query("""
            SELECT c FROM CategoryEntity c
            WHERE c.isDeleted = false
            """)
    Page<CategoryEntity> findAllActive(Pageable pageable);

    // جست‌وجو فقط در دسته‌بندی‌های حذف‌نشده
    @Query("""
            SELECT c FROM CategoryEntity c
            WHERE c.isDeleted = false
            AND LOWER(c.categoryName) LIKE LOWER(CONCAT('%', :name, '%'))
            """)
    Page<CategoryEntity> searchActiveCategories(
            @Param("name") String name,
            Pageable pageable
    );

    // دریافت یک دسته‌بندی فعال با شناسه
    @Query("""
            SELECT c FROM CategoryEntity c
            WHERE c.categoryId = :id
            AND c.isDeleted = false
            """)
    java.util.Optional<CategoryEntity> findActiveById(@Param("id") Long id);

    // بررسی وجود دسته‌بندی فعال با شناسه
    boolean existsByCategoryIdAndIsDeletedFalse(Long categoryId);

    // بررسی وجود محصول فعال در یک دسته‌بندی
    @Query("""
            SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
            FROM ProductEntity p
            WHERE p.category.categoryId = :categoryId
            AND p.isDeleted = false
            """)
    boolean hasActiveProducts(@Param("categoryId") Long categoryId);
}

