package online_shop.controller;

import online_shop.Entity.CartEntity;
import online_shop.service.CartService;
import online_shop.dto.CartDto;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Map;

@RestController
@RequestMapping("/carts")
public class CartController {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle(
                    "messages",
                    Locale.forLanguageTag("fa")
            );

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Create a cart for a user
    @PostMapping("/users/{userId}")
    public ResponseEntity<Map<String, Object>> createCart
    (@PathVariable Long userId) {
        CartDto cart = CartDto.fromEntity(cartService.createCart(userId));

        String message = ResourceBundle
                .getBundle("messages", Locale.forLanguageTag("fa"))
                .getString("cart.created");

        return ResponseEntity.status(201).body(
                Map.of(
                        "message", message,
                        "cart", cart
                )
        );
    }

    // Get a user's cart
    @GetMapping("/users/{userId}")
    public ResponseEntity<CartDto> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(
                CartDto.fromEntity(cartService.getCartByUserId(userId))
        );
    }

    // Add a product to the cart
    @PostMapping("/users/{userId}/items")
    public ResponseEntity<Map<String, Object>> addProduct(
            @PathVariable Long userId,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {

        CartDto cart = CartDto.fromEntity(
                cartService.addProduct(userId, productId, quantity)
        );

        String message = ResourceBundle
                .getBundle("messages", Locale.forLanguageTag("fa"))
                .getString("cart.product.added");

        return ResponseEntity.ok(
                Map.of(
                        "message", message,
                        "cart", cart
                )
        );
    }

    // Update product quantity in cart
    @PutMapping("/users/{userId}/items/{productId}")
    public ResponseEntity<Map<String, Object>> updateProductQuantity(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        CartDto cart = CartDto.fromEntity(
                cartService.updateProductQuantity(
                        userId,
                        productId,
                        quantity
                )
        );

        String message = bundle.getString("cart.product.quantity.updated");

        return ResponseEntity.ok(
                Map.of(
                        "message", message,
                        "cart", cart
                )
        );
    }

    // Remove a product from the cart
    @DeleteMapping("/users/{userId}/items/{productId}")
    public ResponseEntity<Map<String, String>> removeProduct(
            @PathVariable Long userId,
            @PathVariable Long productId) {

        cartService.removeProduct(userId, productId);
        String message = ResourceBundle
                .getBundle("messages", Locale.forLanguageTag("fa"))
                .getString("cart.product.removed");

        return ResponseEntity.ok(Map.of("message", message));
    }

    // Clear the cart
    @DeleteMapping("/users/{userId}/items")
    public ResponseEntity<Map<String, String>> clearCart(
            @PathVariable Long userId) {

        cartService.clearCart(userId);
        String message = ResourceBundle
                .getBundle("messages", Locale.forLanguageTag("fa"))
                .getString("cart.cleared");

        return ResponseEntity.ok(Map.of("message", message));
    }

    //calculator
    @GetMapping("/users/{userId}/total")
    public ResponseEntity<java.math.BigDecimal> getCartTotal(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                cartService.calculateCartTotal(userId)
        );
    }
}

