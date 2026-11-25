package online_shop.controller;

import jakarta.validation.Valid;
import online_shop.dto.AddressDto;
import online_shop.dto.AddressRequestDto;
import online_shop.service.AddressService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users/{userId}/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    public ResponseEntity<AddressDto> createAddress(
            @PathVariable Long userId,
            @Valid @RequestBody AddressRequestDto request) {

        AddressDto response = AddressDto.fromEntity(addressService.createAddress(userId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AddressDto>> getUserAddresses(@PathVariable Long userId) {
        List<AddressDto> addresses = addressService.getUserAddresses(userId)
                .stream()
                .map(AddressDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(addresses);
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressDto> getAddressById(
            @PathVariable Long userId,
            @PathVariable Long addressId) {

        AddressDto response = AddressDto.fromEntity(addressService.getAddressById(userId, addressId));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressDto> updateAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequestDto request) {

        AddressDto response = AddressDto.fromEntity(addressService.updateAddress(userId, addressId, request));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId) {

        addressService.deleteAddress(userId, addressId);
        return ResponseEntity.noContent().build();
    }
}

