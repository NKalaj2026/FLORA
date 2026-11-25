package online_shop.dto;

import online_shop.Entity.ProductEntity;

import java.math.BigDecimal;

public class ProductDto {

    private Long productId;
    private String productName;
    private BigDecimal productPrice;
    private BigDecimal productCount;
    private String productDescription;
    // به جای کل آبجکت دسته‌بندی، فقط نام و آیدی آن را برمی‌گردانیم
    private Long categoryId;
    private String categoryName;

    private String imageUrl;


    public ProductDto() {
    }

    // متد جادویی برای تبدیل Entity به DTO
    public static ProductDto fromEntity(ProductEntity product) {
        ProductDto dto = new ProductDto();
        dto.setProductId(product.getProductId());
        dto.setProductName(product.getProductName());
        dto.setProductPrice(product.getProductPrice());
        dto.setProductCount(product.getProductCount());
        dto.setProductDescription(product.getProductDescription());
        dto.setImageUrl(product.getImageUrl());


        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getCategoryId());
            dto.setCategoryName(product.getCategory().getCategoryName());
        }

        return dto;
    }

    // Getters and Setters
    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
    }

    public BigDecimal getProductCount() {
        return productCount;
    }

    public void setProductCount(BigDecimal productCount) {
        this.productCount = productCount;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}

