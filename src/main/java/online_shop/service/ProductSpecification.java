package online_shop.service;

import online_shop.Entity.ProductEntity;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.Predicate;

public class ProductSpecification {

    public static Specification<ProductEntity> filterProducts(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            BigDecimal minCount
    ) {
        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // فقط محصولات حذف‌نشده
            predicates.add(
                    criteriaBuilder.isFalse(root.get("isDeleted"))
            );

            // جستجو در نام محصول
            if (keyword != null && !keyword.isBlank()) {
                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.get("productName")
                                ),
                                "%" + keyword.trim().toLowerCase() + "%"
                        )
                );
            }

            // فیلتر دسته‌بندی
            if (categoryId != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("category").get("categoryId"),
                                categoryId
                        )
                );
            }

            // حداقل قیمت
            if (minPrice != null) {
                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("productPrice"),
                                minPrice
                        )
                );
            }

            // حداکثر قیمت
            if (maxPrice != null) {
                predicates.add(
                        criteriaBuilder.lessThanOrEqualTo(
                                root.get("productPrice"),
                                maxPrice
                        )
                );
            }

            // حداقل موجودی
            if (minCount != null) {
                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("productCount"),
                                minCount
                        )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}

