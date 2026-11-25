package online_shop.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ORDER_STATUSES")
public class OrderStatusEntity {

    @Id
    @Column(name = "STATUS_ID")
    private Long statusId;

    @Column(name = "CODE", nullable = false, unique = true, length = 30)
    private String code;

    public OrderStatusEntity() {
    }

    public OrderStatusEntity(Long statusId, String code) {
        this.statusId = statusId;
        this.code = code;
    }

    public Long getStatusId() {
        return statusId;
    }

    public void setStatusId(Long statusId) {
        this.statusId = statusId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}

