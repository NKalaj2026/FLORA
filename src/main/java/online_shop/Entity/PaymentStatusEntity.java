package online_shop.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "PAYMENT_STATUS")
public class PaymentStatusEntity {

    @Id
    @Column(name = "STATUS_ID")
    private Long statusId;

    @Column(name = "STATUS_CODE", nullable = false, unique = true)
    private String statusCode;

    @Column(name = "DESCRIPTION")
    private String description;

    public PaymentStatusEntity() {
    }

    public Long getStatusId() {
        return statusId;
    }

    public void setStatusId(Long statusId) {
        this.statusId = statusId;
    }

    public String getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

