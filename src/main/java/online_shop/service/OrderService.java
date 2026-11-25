package online_shop.service;

import online_shop.Entity.*;

import online_shop.reposiroty.*;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

@Service
public class OrderService {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle(
                    "messages",
                    Locale.forLanguageTag("fa")
            );

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final CurrentUserService currentUserService;
    private final OrderStatusRepository orderStatusRepository;

    public OrderService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            AddressRepository addressRepository,
            CurrentUserService currentUserService,
            OrderStatusRepository orderStatusRepository) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.currentUserService = currentUserService;
        this.orderStatusRepository = orderStatusRepository;
    }

    @Transactional
    public OrderEntity createOrder(Long userId, Long addressId) {

        // دریافت کاربر احراز هویت‌شده
        UserEntity currentUser = currentUserService.getCurrentUser();

        // بررسی نقش مدیر
        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        // بررسی مالکیت شناسه کاربر
        if (!isAdmin && !userId.equals(currentUser.getUserId())) {
            throw new AccessDeniedException(
                    bundle.getString("user.access.denied.order.ownership.mismatch")
            );
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("user.not.found")
                        ));

        // بررسی وجود و اعتبار آدرس
        AddressEntity address = addressRepository.findByAddressIdAndUser_UserIdAndIsDeletedFalse(addressId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("address.not.found")
                        ));

        CartEntity cart = cartRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("cart.not.found")
                        ));

        List<CartItemEntity> cartItems =
                cartItemRepository.findByCart_CartId(cart.getCartId());

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException(
                    bundle.getString("cart.empty")
            );
        }

        OrderEntity order = new OrderEntity();
        order.setUser(user);
        order.setAddress(address);
        order.setStatus(getStatusByCode("PENDING_PAYMENT"));

        BigDecimal totalAmount = BigDecimal.ZERO;

        cartItems.sort(
                java.util.Comparator.comparing(
                        item -> item.getProduct().getProductId()
                )
        );

        for (CartItemEntity cartItem : cartItems) {
            ProductEntity product = productRepository
                    .findByProductIdForUpdate(
                            cartItem.getProduct().getProductId()
                    )
                    .orElseThrow(() -> new IllegalArgumentException(
                            bundle.getString("product.not.found")
                    ));

            if (product.isDeleted()) {
                throw new IllegalArgumentException(
                        MessageFormat.format(
                                bundle.getString("cart.product.unavailable"),
                                product.getProductName())
                );
            }

            Integer quantity = cartItem.getQuantity();

            if (quantity == null || quantity <= 0) {
                throw new IllegalArgumentException(
                        bundle.getString("cart.item.quantity.invalid")
                );
            }

            BigDecimal stock = product.getProductCount();

            if (stock == null || stock.compareTo(BigDecimal.valueOf(quantity)) < 0) {
                throw new IllegalArgumentException(
                        MessageFormat.format(
                                bundle.getString("cart.product.insufficient.stock"),
                                product.getProductName())
                );
            }

            BigDecimal unitPrice = product.getProductPrice();

            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

            OrderItemEntity orderItem = new OrderItemEntity();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setProductName(product.getProductName());
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(unitPrice);
            orderItem.setLineTotal(lineTotal);

            order.getItems().add(orderItem);
            totalAmount = totalAmount.add(lineTotal);

            // کاهش موجودی محصول
            product.setProductCount(stock.subtract(BigDecimal.valueOf(quantity)));
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);

        OrderEntity savedOrder = orderRepository.save(order);

        // خالی کردن سبد خرید پس از ثبت موفق سفارش
        cartItemRepository.deleteAll(cartItems);

        return savedOrder;
    }

    @Transactional(readOnly = true)
    public List<OrderEntity> getOrdersByUserId(Long userId) {

        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        UserEntity currentUser = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("user.not.found")
                        ));

        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !userId.equals(currentUser.getUserId())) {
            throw new AccessDeniedException(
                    bundle.getString("user.access.denied.order.ownership.mismatch")
            );

        }

        return orderRepository.findByUser_UserId(userId);
    }

    @Transactional(readOnly = true)
    public OrderEntity getOrderById(Long orderId) {

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("order.not.found")
                        ));

        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        UserEntity currentUser = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("user.not.found")));

        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin &&
                !order.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new AccessDeniedException(
                    bundle.getString("user.access.denied.order.ownership.mismatch"));
        }
        return order;
    }

    @Transactional
    public OrderEntity updateOrderStatus(Long orderId, String newStatus) {

        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException(
                    bundle.getString("order.status.invalid")
            );
        }

        newStatus = newStatus.trim().toUpperCase();

//        List<String> allowedStatuses = List.of(
//                "PENDING_PAYMENT",
//                "CONFIRMED",
//                "PREPARING",
//                "SHIPPED",
//                "DELIVERED",
//                "CANCELLED"
//        );
//
//        if (!allowedStatuses.contains(newStatus)) {
//            throw new IllegalArgumentException(
//                    bundle.getString("order.status.invalid")
//            );
//        }

        OrderEntity order = orderRepository
                .findByOrderIdForUpdate(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                bundle.getString("order.not.found")
                        ));

        OrderStatusEntity newStatusEntity = getStatusByCode(newStatus);
        String currentStatus = order.getStatus().getCode();

        if ("CANCELLED".equals(currentStatus)) {
            throw new IllegalArgumentException(
                    bundle.getString("order.canceled.cannot.charge"));
        }

        if ("DELIVERED".equals(currentStatus)) {
            throw new IllegalArgumentException(
                    bundle.getString("order.delivered.cannot.cancel")
            );
        }

        // لغو سفارش پرداخت‌نشده
        if ("CANCELLED".equals(newStatus)) {

            if (!"PENDING_PAYMENT".equals(currentStatus)) {
                throw new IllegalArgumentException(
                        bundle.getString("order.cancel.only.unpaid")
                );
            }

            restoreStock(order);
            order.setStatus(newStatusEntity);

            return orderRepository.save(order);
        }

        // سایر تغییر وضعیت‌ها
        boolean validTransition =
                ("CONFIRMED".equals(currentStatus) && "PREPARING".equals(newStatus))
                        || ("PREPARING".equals(currentStatus) && "SHIPPED".equals(newStatus))
                        || ("SHIPPED".equals(currentStatus) && "DELIVERED".equals(newStatus));

        if (!validTransition) {
            throw new IllegalArgumentException(
                    MessageFormat.format(
                            bundle.getString("order.status.change.invalid"),
                            currentStatus,
                            newStatus
                    )
            );
        }

        order.setStatus(newStatusEntity);

        return orderRepository.save(order);

    }

    private void restoreStock(OrderEntity order) {

        List<OrderItemEntity> sortedItems = order.getItems()
                .stream()
                .sorted(java.util.Comparator.comparing(
                        item -> item.getProduct().getProductId()
                ))
                .toList();

        for (OrderItemEntity item : sortedItems) {

            ProductEntity product = productRepository
                    .findByProductIdForUpdate(
                            item.getProduct().getProductId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    bundle.getString("product.not.found")
                            ));

            BigDecimal stock = product.getProductCount() == null
                    ? BigDecimal.ZERO
                    : product.getProductCount();

            product.setProductCount(
                    stock.add(BigDecimal.valueOf(item.getQuantity())));

            productRepository.save(product);
        }
    }

    private OrderStatusEntity getStatusByCode(String code) {
        return orderStatusRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException(
                        bundle.getString("order.status.invalid")
                ));
    }


}



