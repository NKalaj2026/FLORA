package online_shop.service;

import online_shop.Entity.AddressEntity;
import online_shop.Entity.UserEntity;
import online_shop.dto.AddressRequestDto;
import online_shop.reposiroty.AddressRepository;
import online_shop.reposiroty.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

@Service
public class AddressService {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle(
                    "messages",
                    Locale.forLanguageTag("fa")
            );

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public AddressService(AddressRepository addressRepository, UserRepository userRepository, CurrentUserService currentUserService) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    private void verifyOwnership(Long requestedUserId) {
        UserEntity currentUser = currentUserService.getCurrentUser();

        // بررسی نقش ادمین
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getRoleName().equals("ADMIN") || role.getRoleName().equals("ROLE_ADMIN"));

        // اگر کاربر ادمین نیست و آیدی او با آیدی درخواستی همخوانی ندارد، خطا بده
        if (!isAdmin && !currentUser.getUserId().equals(requestedUserId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    bundle.getString("user.access.denied")
            );
        }
    }

    @Transactional
    public AddressEntity createAddress(Long userId, AddressRequestDto request) {
        verifyOwnership(userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        bundle.getString("user.not.found")
                ));

        AddressEntity address = new AddressEntity();
        address.setUser(user);
        address.setProvince(request.getProvince());
        address.setCity(request.getCity());
        address.setPostalCode(request.getPostalCode());
        address.setFullAddress(request.getFullAddress());
        address.setRecipientName(request.getRecipientName());
        address.setRecipientPhone(request.getRecipientPhone());
        address.setDeleted(false);

        return addressRepository.save(address);
    }

    @Transactional(readOnly = true)
    public List<AddressEntity> getUserAddresses(Long userId) {
        verifyOwnership(userId);
        return addressRepository.findByUser_UserIdAndIsDeletedFalse(userId);
    }

    @Transactional(readOnly = true)
    public AddressEntity getAddressById(Long userId, Long addressId) {
        verifyOwnership(userId);
        return addressRepository.findByAddressIdAndUser_UserIdAndIsDeletedFalse(addressId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        bundle.getString("address.not.found")
                ));
    }

    @Transactional
    public AddressEntity updateAddress(Long userId, Long addressId, AddressRequestDto request) {
        verifyOwnership(userId);

        AddressEntity address = getAddressById(userId, addressId);

        address.setProvince(request.getProvince());
        address.setCity(request.getCity());
        address.setPostalCode(request.getPostalCode());
        address.setFullAddress(request.getFullAddress());
        address.setRecipientName(request.getRecipientName());
        address.setRecipientPhone(request.getRecipientPhone());

        return addressRepository.save(address);
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        verifyOwnership(userId);

        AddressEntity address = getAddressById(userId, addressId);
        address.setDeleted(true); // Soft delete
        addressRepository.save(address);
    }
}

