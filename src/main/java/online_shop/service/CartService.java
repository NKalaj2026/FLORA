package online_shop.service;

import online_shop.Entity.CartEntity;
import online_shop.Entity.CartItemEntity;
import online_shop.Entity.ProductEntity;
import online_shop.Entity.UserEntity;
import online_shop.reposiroty.CartRepository;
import online_shop.reposiroty.CartItemRepository;
import online_shop.reposiroty.ProductRepository;
import online_shop.reposiroty.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;


@Service
public class CartService {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle(
                    "messages",
                    Locale.forLanguageTag("fa")
            );

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    // Create a cart for a user
    @Transactional
    public CartEntity createCart(Long userId) {
        checkCartOwnership(userId);

        if (cartRepository.existsByUser_UserId(userId)) {
            throw new IllegalArgumentException(
                    bundle.getString("cart.user.already.has")
            );
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("user.not.found"))
                );

        CartEntity cart = new CartEntity();
        cart.setUser(user);

        return cartRepository.save(cart);
    }

    // Get a user's cart
    @Transactional
    public CartEntity getCartByUserId(Long userId) {
        checkCartOwnership(userId);

        CartEntity cart = cartRepository.findByUser_UserId(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                bundle.getString("cart.not.found")
                        )
                );

        List<CartItemEntity> items =
                cartItemRepository.findByCart_CartId(cart.getCartId());

        List<String> warnings = new ArrayList<>();

        java.util.Iterator<CartItemEntity> iterator = items.iterator();

        while (iterator.hasNext()) {
            CartItemEntity item = iterator.next();
            ProductEntity product = item.getProduct();

            String productName = (product != null)
                    ? product.getProductName()
                    : "محصول نامشخص";

            // Product was deleted
            if (product == null || product.isDeleted()) {
                warnings.add(
                        MessageFormat.format(
                                bundle.getString("cart.product.removed.admin"),
                                productName
                        )
                );

                iterator.remove();
                cart.getItems().remove(item);
                cartItemRepository.delete(item);
                continue;
            }

            // Invalid stock
            if (product.getProductCount() == null ||
                    product.getProductCount().compareTo(
                            java.math.BigDecimal.ZERO
                    ) < 0) {

                warnings.add(
                        MessageFormat.format(
                                bundle.getString("cart.product.stock.invalid"),
                                productName
                        )
                );
                continue;
            }

            // Out of stock
            if (product.getProductCount().compareTo(
                    java.math.BigDecimal.ZERO
            ) == 0) {

                warnings.add(
                        MessageFormat.format(
                                bundle.getString("cart.product.out.of.stock"),
                                productName
                        )
                );

                iterator.remove();
                cart.getItems().remove(item);
                cartItemRepository.delete(item);
                continue;
            }

            // Cart quantity exceeds available stock
            if (java.math.BigDecimal.valueOf(item.getQuantity())
                    .compareTo(product.getProductCount()) > 0) {

                warnings.add(
                        MessageFormat.format(
                                bundle.getString("cart.product.stock.insufficient"),
                                productName,
                                product.getProductCount(),
                                item.getQuantity()
                        )
                );
            }
        }

        cart.setWarnings(warnings);

        return cart;
    }


    // Add a product to the cart
    @Transactional
    public CartEntity addProduct(
            Long userId,
            Long productId,
            Integer quantity) {

        checkCartOwnership(userId);

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    bundle.getString("cart.quantity.greater.than.zero")
            );
        }

        //CartEntity cart = cartRepository.findByUser_UserId(userId)
        CartEntity cart = cartRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("cart.not.found"))
                );

        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("product.not.found"))
                );

        if (product.isDeleted()) {
            throw new IllegalArgumentException(
                    bundle.getString("product.no.longer.available")
            );
        }

        if (product.getProductCount() == null ||
                product.getProductCount().compareTo(
                        java.math.BigDecimal.ZERO
                ) < 0) {

            throw new IllegalArgumentException(
                    bundle.getString("product.stock.invalid")
            );
        }

        CartItemEntity item =
                cartItemRepository
                        .findByCart_CartIdAndProduct_ProductId(
                                cart.getCartId(),
                                productId
                        )
                        .orElse(null);

        int currentQuantity = (item == null) ? 0 : item.getQuantity();

        int requestedTotal = currentQuantity + quantity;

        if (java.math.BigDecimal.valueOf(requestedTotal)
                .compareTo(product.getProductCount()) > 0) {
            throw new IllegalArgumentException(
                    MessageFormat.format(
                            bundle.getString("product.stock.insufficient.req"),
                            product.getProductCount(),
                            requestedTotal
                    )
            );
        }

        if (item != null) {
            item.setQuantity(requestedTotal);
        } else {
            item = new CartItemEntity();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(quantity);
        }

        cartItemRepository.save(item);

        return cart;
    }

    // Update cart item quantity
    @Transactional
    public CartEntity updateProductQuantity(
            Long userId,
            Long productId,
            Integer quantity) {

        checkCartOwnership(userId);

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    bundle.getString("cart.quantity.greater.than.zero")
            );
        }

        CartEntity cart = cartRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("cart.not.found")
                        )
                );

        CartItemEntity item = cartItemRepository
                .findByCart_CartIdAndProduct_ProductId(
                        cart.getCartId(),
                        productId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("cart.product.not.found")
                        )
                );

        ProductEntity product = item.getProduct();

        if (product == null || product.isDeleted()) {
            throw new IllegalArgumentException(
                    bundle.getString("product.no.longer.available")
            );
        }

        if (product.getProductCount() == null ||
                product.getProductCount().compareTo(
                        java.math.BigDecimal.ZERO
                ) < 0) {

            throw new IllegalArgumentException(
                    bundle.getString("product.stock.invalid")
            );
        }

        if (java.math.BigDecimal.valueOf(quantity)
                .compareTo(product.getProductCount()) > 0) {

            throw new IllegalArgumentException(
                    MessageFormat.format(
                            bundle.getString("product.stock.insufficient.req"),
                            product.getProductCount(),
                            quantity
                    )
            );
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);

        return cart;
    }

    //calculate cart total
    @Transactional(readOnly = true)
    public java.math.BigDecimal calculateCartTotal(Long userId) {

        checkCartOwnership(userId);

        CartEntity cart = cartRepository.findByUser_UserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("cart.not.found")
                        )
                );

        List<CartItemEntity> items =
                cartItemRepository.findByCart_CartId(cart.getCartId());

        java.math.BigDecimal total = java.math.BigDecimal.ZERO;

        for (CartItemEntity item : items) {

            ProductEntity product = item.getProduct();

            // Product is missing or deleted
            if (product == null || product.isDeleted()) {
                throw new IllegalArgumentException(
                        bundle.getString("product.no.longer.available")
                );
            }

            // Product stock is invalid
            if (product.getProductCount() == null ||
                    product.getProductCount().compareTo(
                            java.math.BigDecimal.ZERO
                    ) < 0) {

                throw new IllegalArgumentException(
                        MessageFormat.format(
                                bundle.getString("cart.product.stock.invalid"),
                                product.getProductName()
                        )
                );
            }

            // Product is out of stock
            if (product.getProductCount().compareTo(
                    java.math.BigDecimal.ZERO
            ) == 0) {

                throw new IllegalArgumentException(
                        MessageFormat.format(
                                bundle.getString("cart.product.out.of.stock"),
                                product.getProductName()
                        )
                );
            }

            // Cart quantity exceeds available stock
            if (java.math.BigDecimal.valueOf(item.getQuantity())
                    .compareTo(product.getProductCount()) > 0) {

                throw new IllegalArgumentException(
                        MessageFormat.format(
                                bundle.getString("cart.product.stock.insufficient"),
                                product.getProductName(),
                                product.getProductCount(),
                                item.getQuantity()
                        )
                );
            }

            // Validate product price
            if (product.getProductPrice() == null ||
                    product.getProductPrice().compareTo(
                            java.math.BigDecimal.ZERO
                    ) < 0) {

                throw new IllegalArgumentException(
                        bundle.getString("product.price.unavailable")
                );
            }

            java.math.BigDecimal price = product.getProductPrice();

            java.math.BigDecimal quantity =
                    java.math.BigDecimal.valueOf(item.getQuantity());

            java.math.BigDecimal itemTotal = price.multiply(quantity);

            total = total.add(itemTotal);
        }

        return total;
    }

    // Remove a product from the cart
    @Transactional
    public void removeProduct(Long userId, Long productId) {

        checkCartOwnership(userId);

        //CartEntity cart = cartRepository.findByUser_UserId(userId)
        CartEntity cart = cartRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("cart.not.found"))
                );

        CartItemEntity item =
                cartItemRepository
                        .findByCart_CartIdAndProduct_ProductId(
                                cart.getCartId(),
                                productId
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        bundle.getString("cart.product.not.found")
                                )
                        );

        cartItemRepository.delete(item);
    }

    // Clear the cart
    @Transactional
    public void clearCart(Long userId) {

        checkCartOwnership(userId);

        // CartEntity cart = cartRepository.findByUser_UserId(userId)
        CartEntity cart = cartRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("cart.not.found"))
                );

        List<CartItemEntity> items =
                cartItemRepository.findByCart_CartId(cart.getCartId());

        cartItemRepository.deleteAll(items);
    }

    private void checkCartOwnership(Long requestedUserId) {

        UserEntity currentUser = currentUserService.getCurrentUser();

        if (!currentUser.getUserId().equals(requestedUserId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    bundle.getString("cart.access.denied")
            );
        }
    }


}


