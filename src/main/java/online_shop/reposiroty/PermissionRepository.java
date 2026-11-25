package online_shop.reposiroty;

import online_shop.Entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PermissionRepository extends JpaRepository<PermissionEntity, Long> {


    Optional<PermissionEntity> findByPermissionCode(String permissionCode);
}

