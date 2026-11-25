package online_shop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ProductRequestDto {


    @NotBlank(message = "{product.name.not.blank}")
    @Size(min = 2, max = 100, message = "{product.name.size}")
    private String productName;

    @NotNull(message = "{product.price.required}")
    @Min(value = 0, message = "{product.price.negative}")
    private BigDecimal productPrice;

    @NotNull(message = "{product.count.required}")
    @Min(value = 0, message = "{product.count.negative}")
    private BigDecimal productCount;

    private String productDescription;

    @NotNull(message = "{product.category.required}")
    private Long categoryId;

    // Getters and Setters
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
}

