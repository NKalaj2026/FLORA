package online_shop.dto;

import online_shop.Entity.AddressEntity;

public class AddressDto {

    private Long addressId;
    private Long userId;
    private String province;
    private String city;
    private String postalCode;
    private String fullAddress;
    private String recipientName;
    private String recipientPhone;

    public AddressDto() {
    }

    public static AddressDto fromEntity(AddressEntity entity) {
        AddressDto dto = new AddressDto();
        dto.setAddressId(entity.getAddressId());

        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getUserId());
        }

        dto.setProvince(entity.getProvince());
        dto.setCity(entity.getCity());
        dto.setPostalCode(entity.getPostalCode());
        dto.setFullAddress(entity.getFullAddress());
        dto.setRecipientName(entity.getRecipientName());
        dto.setRecipientPhone(entity.getRecipientPhone());
        return dto;
    }

    // Getters and Setters
    public Long getAddressId() {
        return addressId;
    }

    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getFullAddress() {
        return fullAddress;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getRecipientPhone() {
        return recipientPhone;
    }

    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }
}

