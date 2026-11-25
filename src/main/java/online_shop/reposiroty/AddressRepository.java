package online_shop.reposiroty;

import online_shop.Entity.AddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<AddressEntity, Long> {

    // دریافت تمام آدرس‌های یک کاربر که حذف نشده‌اند (برای لیست آدرس‌های کاربر)
    List<AddressEntity> findByUser_UserIdAndIsDeletedFalse(Long userId);

    // دریافت یک آدرس خاص به شرطی که حذف نشده باشد و متعلق به کاربر مشخصی باشد (برای ویرایش و حذف)
    Optional<AddressEntity> findByAddressIdAndUser_UserIdAndIsDeletedFalse(Long addressId, Long userId);
}

