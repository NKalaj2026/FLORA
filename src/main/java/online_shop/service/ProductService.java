package online_shop.service;

import online_shop.Entity.CategoryEntity;
import online_shop.reposiroty.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import online_shop.Entity.ProductEntity;
import online_shop.reposiroty.ProductRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;


@Service
public class ProductService {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle(
                    "messages",
                    Locale.forLanguageTag("fa")
            );

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public Page<ProductEntity> getAllProducts(int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return productRepository.findAllNotDeleted(pageable);

    }

    public Optional<ProductEntity> getProductById(long id) {
        return productRepository.findById(id)
                .filter(product -> !product.isDeleted());
    }


    public Page<ProductEntity> getProductsByCategoryId(
            long categoryId,
            int pageNo,
            int pageSize
    ) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return productRepository.findActiveProductsByCategory(
                categoryId, pageable
        );
    }

    public Page<ProductEntity> searchProducts(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            BigDecimal minCount,
            String sortBy,
            String direction,
            int pageNo,
            int pageSize
    ) {
        if (pageNo < 0 || pageSize <= 0) {
            throw new IllegalArgumentException(
                    bundle.getString("product.search.invalid.pagination")
            );
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    bundle.getString("product.search.invalid.price.range")
            );
        }

        if (minPrice != null && minPrice.signum() < 0
                || maxPrice != null && maxPrice.signum() < 0
                || minCount != null && minCount.signum() < 0) {
            throw new IllegalArgumentException(
                    bundle.getString("product.search.negative.filter")
            );
        }

        List<String> allowedSortFields = List.of(
                "productId",
                "productName",
                "productPrice",
                "productCount"
        );

        if (sortBy == null || sortBy.isBlank()) {
            sortBy = "productId";
        }

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field."
            );
        }

        Sort.Direction sortDirection =
                "desc".equalsIgnoreCase(direction)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                pageNo,
                pageSize,
                Sort.by(sortDirection, sortBy)
        );

        Specification<ProductEntity> specification =
                ProductSpecification.filterProducts(
                        keyword,
                        categoryId,
                        minPrice,
                        maxPrice,
                        minCount
                );

        return productRepository.findAll(specification, pageable);
    }

    public ProductEntity saveProduct(ProductEntity product) {

        if (product.getCategory() == null
                || product.getCategory().getCategoryId() == null) {
            throw new IllegalArgumentException(
                    bundle.getString("product.category.required")
            );
        }

        Long categoryId = product.getCategory().getCategoryId();

        CategoryEntity category = categoryRepository
                .findActiveById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        bundle.getString("product.category.not.found")
                ));

        product.setCategory(category);
        product.setDeleted(false);
        product.setDeletedAt(null);

        return productRepository.save(product);
    }

    public ProductEntity updateProduct(long id, ProductEntity details) {
        ProductEntity existing = productRepository.findById(id)
                .filter(product -> !product.isDeleted())
                .orElse(null);

        if (existing == null) {
            return null;
        }

        existing.setProductName(details.getProductName());
        existing.setProductPrice(details.getProductPrice());
        existing.setProductCount(details.getProductCount());
        existing.setProductDescription(details.getProductDescription());

        if (details.getCategory() == null
                || details.getCategory().getCategoryId() == null) {
            throw new IllegalArgumentException(
                    bundle.getString("product.category.required")
            );
        }

        Long categoryId = details.getCategory().getCategoryId();

        CategoryEntity category = categoryRepository
                .findActiveById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        bundle.getString("product.category.not.found")
                ));

        existing.setCategory(category);

        return productRepository.save(existing);
    }

    @Transactional
    public boolean deleteProduct(Long id) {
        ProductEntity product = productRepository.findById(id)
                .orElse(null);

        if (product == null || product.isDeleted()) {
            return false;
        }

        product.setDeleted(true);
        product.setDeletedAt(LocalDateTime.now());

        productRepository.save(product);

        return true;
    }

    @Transactional
    public ProductEntity updateProductImage(long id, String imageUrl) {
        ProductEntity product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        bundle.getString("product.not.found")));
        product.setImageUrl(imageUrl);
        return productRepository.save(product);
    }

}








