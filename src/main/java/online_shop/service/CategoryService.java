package online_shop.service;

import online_shop.Entity.CategoryEntity;
import online_shop.dto.PageResponse;
import online_shop.reposiroty.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;

@Service
public class CategoryService {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle(
                    "messages",
                    Locale.forLanguageTag("fa")
            );

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // دریافت دسته‌بندی‌های فعال همراه با جست‌وجو و صفحه‌بندی
    public PageResponse<CategoryEntity> getAllCategories(
            int pageNo,
            int pageSize,
            String sortBy,
            String sortDir,
            String search) {

        if (pageNo < 0 || pageSize <= 0) {
            throw new IllegalArgumentException(
                    bundle.getString("product.search.invalid.pagination")
            );
        }

        List<String> allowedSortFields = List.of(
                "categoryId",
                "categoryName"
        );

        if (sortBy == null || !allowedSortFields.contains(sortBy)) {
            sortBy = "categoryId";
        }

        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

        Page<CategoryEntity> page;

        if (search != null && !search.isBlank()) {
            page = categoryRepository.searchActiveCategories(
                    search.trim(), pageable
            );
        } else {
            page = categoryRepository.findAllActive(pageable);
        }

        PageResponse<CategoryEntity> response = new PageResponse<>();
        response.setContent(page.getContent());
        response.setPageNo(page.getNumber());
        response.setPageSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setLast(page.isLast());

        return response;
    }

    // دریافت دسته‌بندی فعال با شناسه
    public Optional<CategoryEntity> getCategoryById(long id) {
        return categoryRepository.findActiveById(id);
    }

    // ایجاد دسته‌بندی جدید
    public CategoryEntity saveCategory(CategoryEntity category) {
        category.setCategoryId(null);
        category.setDeleted(false);
        category.setDeletedAt(null);

        return categoryRepository.save(category);
    }

    // ویرایش دسته‌بندی فعال
    public CategoryEntity updateCategory(
            long id,
            CategoryEntity categoryDetails) {

        return categoryRepository.findActiveById(id)
                .map(existing -> {
                    existing.setCategoryName(
                            categoryDetails.getCategoryName()
                    );
                    existing.setCategoryDescription(
                            categoryDetails.getCategoryDescription()
                    );

                    return categoryRepository.save(existing);
                })
                .orElse(null);
    }

    // حذف نرم‌افزاری دسته‌بندی
    @Transactional
    public boolean deleteCategory(long id) {

        CategoryEntity category = categoryRepository
                .findActiveById(id)
                .orElse(null);

        if (category == null) {
            return false;
        }

        // دسته‌بندی دارای محصول فعال حذف نمی‌شود
        if (categoryRepository.hasActiveProducts(id)) {
            throw new IllegalStateException(
                    bundle.getString("category.delete.has.active.products")
            );
        }

        category.setDeleted(true);
        category.setDeletedAt(LocalDateTime.now());

        categoryRepository.save(category);
        return true;
    }
}
