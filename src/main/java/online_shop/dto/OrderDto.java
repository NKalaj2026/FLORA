package online_shop.dto;

import online_shop.Entity.OrderEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class OrderDto {

    private Long orderId;
    private Long userId;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;
    private List<OrderItemDto> items;
    private Long addressId;
    private String fullAddress;

    public OrderDto() {
    }

    public static OrderDto fromEntity(OrderEntity order) {
        OrderDto dto = new OrderDto();
        dto.setOrderId(order.getOrderId());

        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getUserId());
        }
        // مقداردهی آدرس
        if (order.getAddress() != null) {
            dto.setAddressId(order.getAddress().getAddressId());
            dto.setFullAddress(order.getAddress().getFullAddress());
        }

        dto.setOrderDate(order.getOrderDate());
        if (order.getStatus() != null) {
            dto.setStatus(order.getStatus().getCode());
        }
        dto.setTotalAmount(order.getTotalAmount());

        if (order.getItems() != null) {
            dto.setItems(order.getItems().stream()
                    .map(OrderItemDto::fromEntity)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    // Getters and Setters
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<OrderItemDto> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDto> items) {
        this.items = items;
    }

    public Long getAddressId() {
        return addressId;
    }

    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    public String getFullAddress() {
        return fullAddress;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }
}


