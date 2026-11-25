package online_shop.dto;

import online_shop.Entity.CartItemEntity;
import online_shop.Entity.ProductEntity;

import java.math.BigDecimal;

public class CartItemDto {

    private Long cartItemId;
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private boolean availableForPurchase;

    public CartItemDto() {
    }

    public static CartItemDto fromEntity(CartItemEntity item) {
        CartItemDto dto = new CartItemDto();

        dto.setCartItemId(item.getCartItemId());
        dto.setQuantity(item.getQuantity());

        ProductEntity product = item.getProduct();

        if (product != null) {
            dto.setProductId(product.getProductId());
            dto.setProductName(product.getProductName());
            dto.setUnitPrice(product.getProductPrice());

            boolean available = !product.isDeleted();
            dto.setAvailableForPurchase(available);

            if (available
                    && product.getProductPrice() != null
                    && item.getQuantity() != null) {

                dto.setTotalPrice(
                        product.getProductPrice().multiply(
                                BigDecimal.valueOf(item.getQuantity())
                        )
                );
            } else {
                dto.setTotalPrice(null);
            }
        } else {
            dto.setAvailableForPurchase(false);
            dto.setTotalPrice(null);
        }

        return dto;
    }

    public Long getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(Long cartItemId) {
        this.cartItemId = cartItemId;
    }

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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public boolean isAvailableForPurchase() {
        return availableForPurchase;
    }

    public void setAvailableForPurchase(boolean availableForPurchase) {
        this.availableForPurchase = availableForPurchase;
    }
}




