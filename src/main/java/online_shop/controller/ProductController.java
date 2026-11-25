package online_shop.controller;

import online_shop.Entity.ProductEntity;
import online_shop.service.FileStorageService;
import online_shop.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import online_shop.dto.ProductDto;
import online_shop.dto.ErrorResponse;
import online_shop.dto.PageResponse;
import online_shop.dto.ProductRequestDto;
import online_shop.Entity.CategoryEntity;

import java.util.stream.Collectors;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/products")
public class ProductController {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle(
                    "messages",
                    Locale.forLanguageTag("fa")
            );


    public ProductController(ProductService productService, FileStorageService fileStorageService) {
        this.productService = productService;
        this.fileStorageService = fileStorageService;
    }

    private final ProductService productService;
    private final FileStorageService fileStorageService;


    @GetMapping
    public ResponseEntity<PageResponse<ProductDto>> getAllProducts(
            @RequestParam(value = "pageNo", defaultValue = "0") int pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize
    ) {
        Page<ProductEntity> productPage =
                productService.getAllProducts(pageNo, pageSize);

        return ResponseEntity.ok(convertToPageResponse(productPage));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<ProductDto>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal minCount,
            @RequestParam(defaultValue = "productId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<ProductEntity> productPage = productService.searchProducts(
                keyword,
                categoryId,
                minPrice,
                maxPrice,
                minCount,
                sortBy,
                direction,
                page,
                size
        );

        return ResponseEntity.ok(convertToPageResponse(productPage));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable long id) {
        return productService.getProductById(id)
                .map(ProductDto::fromEntity)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse(
                                404,
                                bundle.getString("product.not.found")
                        )));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<PageResponse<ProductDto>> getProductsByCategory(
            @PathVariable long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<ProductEntity> productPage = productService.getProductsByCategoryId(categoryId, page, size);
        return ResponseEntity.ok(convertToPageResponse(productPage));
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductRequestDto request) {

        // 1. تبدیل DTO ورودی به Entity دیتابیس
        ProductEntity productEntity = new ProductEntity();
        productEntity.setProductName(request.getProductName());
        productEntity.setProductPrice(request.getProductPrice());
        productEntity.setProductCount(request.getProductCount());
        productEntity.setProductDescription(request.getProductDescription());

        CategoryEntity category = new CategoryEntity();
        category.setCategoryId(request.getCategoryId());
        productEntity.setCategory(category);

        // 2. ذخیره در دیتابیس
        ProductEntity saved = productService.saveProduct(productEntity);

        // 3. تبدیل Entity ذخیره شده به DTO خروجی
        return new ResponseEntity<>(ProductDto.fromEntity(saved), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable long id,
            @Valid @RequestBody ProductRequestDto product) {

        ProductEntity details = new ProductEntity();

        details.setProductName(product.getProductName());
        details.setProductPrice(product.getProductPrice());
        details.setProductCount(product.getProductCount());
        details.setProductDescription(product.getProductDescription());

        CategoryEntity category = new CategoryEntity();
        category.setCategoryId(product.getCategoryId());

        details.setCategory(category);

        ProductEntity updated = productService.updateProduct(id, details);

        if (updated == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            404,
                            bundle.getString("product.not.found")
                    ));
        }

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable long id) {

        if (productService.deleteProduct(id)) {
            return ResponseEntity.ok(
                    new ErrorResponse(
                            200,
                            bundle.getString("product.deleted.successfully")
                    )
            );
        }

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                        404,
                        bundle.getString("product.not.found")
                ));
    }

    // یک متد کمکی برای تبدیل Page اسپرینگ به PageResponse خودمان
    private PageResponse<ProductDto> convertToPageResponse(Page<ProductEntity> productPage) {
        List<ProductDto> content = productPage.getContent().stream()
                .map(ProductDto::fromEntity)
                .collect(Collectors.toList());

        PageResponse<ProductDto> response = new PageResponse<>();
        response.setContent(content);
        response.setPageNo(productPage.getNumber());
        response.setPageSize(productPage.getSize());
        response.setTotalElements(productPage.getTotalElements());
        response.setTotalPages(productPage.getTotalPages());
        response.setLast(productPage.isLast());

        if (productPage.isEmpty()) {
            response.setMessage(bundle.getString("product.search.empty"));
        }

        return response;
    }

    @PostMapping(value = "/{id}/image", consumes = "multipart/form-data")
    public ResponseEntity<ProductDto> uploadProductImage(
            @PathVariable long id,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {

        // ۱. ذخیره فایل در هارد دیسک
        String fileName = fileStorageService.storeFile(file);

        // ۲. ساخت آدرس URL برای دسترسی به عکس
        String fileDownloadUri = "/images/products/" + fileName;

        // ۳. ذخیره آدرس در دیتابیس
        ProductEntity updatedProduct = productService.updateProductImage(id, fileDownloadUri);

        return ResponseEntity.ok(ProductDto.fromEntity(updatedProduct));
    }
}












