package online_shop.dto;

import online_shop.Entity.CartEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class CartDto {

    private Long cartId;
    private Long userId;
    private LocalDateTime createdAt;
    private List<CartItemDto> items;

    public CartDto() {
    }

    private List<String> warnings;

    public static CartDto fromEntity(CartEntity cart) {
        CartDto dto = new CartDto();
        dto.setCartId(cart.getCartId());

        if (cart.getUser() != null) {
            dto.setUserId(cart.getUser().getUserId());
        }

        dto.setCreatedAt(cart.getCreatedAt());

        if (cart.getItems() != null) {
            dto.setItems(cart.getItems().stream()
                    .map(CartItemDto::fromEntity)
                    .collect(Collectors.toList()));
        }

        // انتقال هشدارها از Entity به Dto
        dto.setWarnings(cart.getWarnings());

        return dto;
    }

    // Getters and Setters
    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<CartItemDto> getItems() {
        return items;
    }

    public void setItems(List<CartItemDto> items) {
        this.items = items;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }
}

