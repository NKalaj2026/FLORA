package online_shop.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "PERMISSIONS")
public class PermissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PERMISSION_ID")
    private Long permissionId;

    @Column(name = "PERMISSION_CODE", nullable = false, unique = true, length = 50)
    private String permissionCode;

    @Column(name = "DESCRIPTION", length = 200)
    private String description;

    public PermissionEntity() {
    }

    public Long getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(Long permissionId) {
        this.permissionId = permissionId;
    }

    public String getPermissionCode() {
        return permissionCode;
    }

    public void setPermissionCode(String permissionCode) {
        this.permissionCode = permissionCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

