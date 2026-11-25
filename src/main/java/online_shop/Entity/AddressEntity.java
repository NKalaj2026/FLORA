package online_shop.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ADDRESSES")
public class AddressEntity {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "address_seq_generator"
    )
    @SequenceGenerator(
            name = "address_seq_generator",
            sequenceName = "ADDRESS_SEQ",
            allocationSize = 1
    )
    @Column(name = "ADDRESS_ID")
    private Long addressId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    private UserEntity user;

    @Column(name = "PROVINCE", nullable = false, length = 50)
    private String province;

    @Column(name = "CITY", nullable = false, length = 50)
    private String city;

    @Column(name = "POSTAL_CODE", length = 20)
    private String postalCode;

    @Column(name = "FULL_ADDRESS", nullable = false, length = 500)
    private String fullAddress;

    @Column(name = "RECIPIENT_NAME", length = 100)
    private String recipientName;

    @Column(name = "RECIPIENT_PHONE", length = 20)
    private String recipientPhone;

    @Column(name = "IS_DELETED", nullable = false)
    private Boolean isDeleted = false;

    public AddressEntity() {
    }

    // Getters and Setters
    public Long getAddressId() {
        return addressId;
    }

    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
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

    public Boolean getDeleted() {
        return isDeleted;
    }

    public void setDeleted(Boolean deleted) {
        isDeleted = deleted;
    }
}


