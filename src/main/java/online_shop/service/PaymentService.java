package online_shop.service;

import online_shop.Entity.OrderEntity;
import online_shop.Entity.PaymentEntity;
import online_shop.Entity.PaymentStatusCode;
import online_shop.Entity.PaymentStatusEntity;
import online_shop.Entity.UserEntity;
import online_shop.dto.PaymentRequestDto;
import online_shop.dto.PaymentResponseDto;
import online_shop.reposiroty.OrderRepository;
import online_shop.reposiroty.PaymentRepository;
import online_shop.reposiroty.PaymentStatusRepository;
import online_shop.Entity.OrderStatusEntity;
import online_shop.reposiroty.OrderStatusRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.UUID;

@Service
public class PaymentService {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle("messages", Locale.forLanguageTag("fa"));

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentStatusRepository paymentStatusRepository;
    private final ZarinPalService zarinPalService;
    private final CurrentUserService currentUserService;
    private final OrderStatusRepository orderStatusRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            PaymentStatusRepository paymentStatusRepository,
            OrderStatusRepository orderStatusRepository,
            ZarinPalService zarinPalService,
            CurrentUserService currentUserService) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.paymentStatusRepository = paymentStatusRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.zarinPalService = zarinPalService;
        this.currentUserService = currentUserService;
    }

    private PaymentStatusEntity getPaymentStatus(PaymentStatusCode status) {
        return paymentStatusRepository
                .findById(status.getStatusId())
                .orElseThrow(() -> new IllegalStateException(
                        "وضعیت پرداخت در دیتابیس پیدا نشد. شناسه: " + status.getStatusId()
                ));
    }

    private OrderStatusEntity getOrderStatus(String code) {
        return orderStatusRepository
                .findByCode(code)
                .orElseThrow(() -> new IllegalStateException(
                        "وضعیت سفارش در دیتابیس پیدا نشد. کد: " + code
                ));
    }

    private boolean isAdmin() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    @Transactional
    public PaymentResponseDto startZarinPalPayment(Long orderId) {
        UserEntity currentUser = currentUserService.getCurrentUser();

        OrderEntity order = orderRepository
                .findByOrderIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        bundle.getString("order.not.found")
                ));

        if (!isAdmin() && !order.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new AccessDeniedException(
                    bundle.getString("user.access.denied.order.ownership.mismatch")
            );
        }

        if (order.getStatus() == null || !"PENDING_PAYMENT".equalsIgnoreCase(order.getStatus().getCode())) {
            throw new IllegalArgumentException(
                    bundle.getString("payment.order.not.payable")
            );
        }

        if (order.getOrderDate() == null ||
                order.getOrderDate().plusMinutes(60).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    bundle.getString("order.payment.expired")
            );
        }

        if (order.getTotalAmount() == null || order.getTotalAmount().signum() <= 0) {
            throw new IllegalArgumentException(
                    bundle.getString("order.amount.invalid")
            );
        }

        boolean alreadyPaid = paymentRepository.findFirstByOrder_OrderIdAndPaymentStatus_StatusIdOrderByCreatedAtDesc(
                        orderId, PaymentStatusCode.SUCCESS.getStatusId())
                .isPresent();

        if (alreadyPaid) {
            throw new IllegalArgumentException(
                    bundle.getString("payment.already.completed")
            );
        }

        // بررسی آخرین تلاش پرداخت PENDING در زرین‌پال
        PaymentEntity existingPayment = paymentRepository.findFirstByOrder_OrderIdAndPaymentStatus_StatusIdOrderByCreatedAtDesc(
                        orderId, PaymentStatusCode.PENDING.getStatusId())
                .filter(payment -> "ZARINPAL".equalsIgnoreCase(payment.getPaymentMethod()))
                .orElse(null);

        if (existingPayment != null && existingPayment.getAuthority() != null) {
            ZarinPalService.VerifyResult oldResult = zarinPalService.verifyPayment(
                    existingPayment.getAuthority(),
                    existingPayment.getAmount()
            );

            if (oldResult.code() == 100 || oldResult.code() == 101) {
                existingPayment.setPaymentStatus(getPaymentStatus(PaymentStatusCode.SUCCESS));
                existingPayment.setTransactionRef(oldResult.refId());
                existingPayment.setPaidAt(LocalDateTime.now());
                existingPayment.setFailureReason(null);

                order.setStatus(getOrderStatus("CONFIRMED"));
                orderRepository.save(order);

                return toResponseDto(paymentRepository.save(existingPayment));
            }

            // در صورت تایید نشدن تلاش قبلی (-51، -54 و...)، آن را FAILED می‌کنیم تا امکان تلاش مجدد وجود داشته باشد
            existingPayment.setPaymentStatus(getPaymentStatus(PaymentStatusCode.FAILED));
            existingPayment.setFailureReason(
                    "تلاش قبلی پرداخت ناموفق یا منقضی شد. کد زرین‌پال: "
                            + oldResult.code()
                            + (oldResult.message().isBlank() ? "" : " - " + oldResult.message())
            );
            paymentRepository.save(existingPayment);
        }

        // ثبت رکورد جدید با وضعیت PENDING (کد 1)
        PaymentEntity payment = new PaymentEntity();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod("ZARINPAL");
        payment.setPaymentStatus(getPaymentStatus(PaymentStatusCode.PENDING));

        PaymentEntity savedPayment = paymentRepository.saveAndFlush(payment);

        // دریافت authority از زرین‌پال
        ZarinPalService.PaymentRequestResult result = zarinPalService.requestPayment(
                order.getTotalAmount(),
                orderId
        );

        savedPayment.setAuthority(result.authority());
        paymentRepository.save(savedPayment);

        PaymentResponseDto response = toResponseDto(savedPayment);
        response.setPaymentUrl(result.paymentUrl());
        return response;
    }

    @Transactional
    public PaymentResponseDto handleZarinPalCallback(String authority, String status) {
        if (authority == null || authority.isBlank()) {
            throw new IllegalArgumentException("شناسه پرداخت معتبر نیست.");
        }

        PaymentEntity payment = paymentRepository
                .findByAuthority(authority)
                .orElseThrow(() -> new IllegalArgumentException("پرداخت موردنظر پیدا نشد."));

        // جلوگیری از پردازش تکراری برای وضعیت‌های نهایی (SUCCESS، FAILED، CANCELLED)
        Long currentStatusId = payment.getPaymentStatus().getStatusId();
        if (PaymentStatusCode.SUCCESS.getStatusId().equals(currentStatusId) ||
                PaymentStatusCode.FAILED.getStatusId().equals(currentStatusId) ||
                PaymentStatusCode.CANCELLED.getStatusId().equals(currentStatusId)) {
            return toResponseDto(payment);
        }

        if (!"ZARINPAL".equalsIgnoreCase(payment.getPaymentMethod())) {
            throw new IllegalArgumentException("روش پرداخت معتبر نیست.");
        }

        OrderEntity order = orderRepository
                .findByOrderIdForUpdate(payment.getOrder().getOrderId())
                .orElseThrow(() -> new IllegalArgumentException(
                        bundle.getString("order.not.found")
                ));

        // انصراف کاربر در درگاه -> وضعیت CANCELLED (کد 4)
        if ("NOK".equalsIgnoreCase(status)) {
            payment.setPaymentStatus(getPaymentStatus(PaymentStatusCode.CANCELLED));
            payment.setFailureReason("پرداخت توسط کاربر در درگاه لغو شد.");
            return toResponseDto(paymentRepository.save(payment));
        }

        if (!"OK".equalsIgnoreCase(status)) {
            throw new IllegalArgumentException("وضعیت بازگشتی درگاه معتبر نیست.");
        }

        ZarinPalService.VerifyResult result = zarinPalService.verifyPayment(
                authority,
                payment.getAmount()
        );

        if (result.code() == 100 || result.code() == 101) {
            payment.setPaymentStatus(getPaymentStatus(PaymentStatusCode.SUCCESS));
            payment.setTransactionRef(result.refId());
            payment.setPaidAt(LocalDateTime.now());
            payment.setFailureReason(null);

            if (order.getStatus() != null && "PENDING_PAYMENT".equalsIgnoreCase(order.getStatus().getCode())) {
                order.setStatus(getOrderStatus("CONFIRMED"));
                orderRepository.save(order);
            }
        } else {
            payment.setPaymentStatus(getPaymentStatus(PaymentStatusCode.FAILED));
            payment.setFailureReason(
                    "تأیید پرداخت توسط زرین‌پال انجام نشد. کد: "
                            + result.code()
                            + (result.message().isBlank() ? "" : " - " + result.message())
            );
        }

        return toResponseDto(paymentRepository.save(payment));
    }

    @Transactional
    public PaymentResponseDto processPayment(Long orderId, PaymentRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException(bundle.getString("payment.request.required"));
        }

        String method = request.getPaymentMethod();
        if (method == null || !"MOCK".equalsIgnoreCase(method.trim())) {
            throw new IllegalArgumentException(bundle.getString("payment.method.unsupported"));
        }

        String result = request.getSimulateResult();
        if (result == null) {
            throw new IllegalArgumentException(bundle.getString("payment.result.required"));
        }

        result = result.trim().toUpperCase(Locale.ROOT);
        if (!result.equals("SUCCESS") && !result.equals("FAILED")) {
            throw new IllegalArgumentException(bundle.getString("payment.result.invalid"));
        }

        UserEntity currentUser = currentUserService.getCurrentUser();

        OrderEntity order = orderRepository
                .findByOrderIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        bundle.getString("order.not.found")
                ));

        if (!isAdmin() && !order.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new AccessDeniedException(
                    bundle.getString("user.access.denied.order.ownership.mismatch")
            );
        }

        if (order.getStatus() == null || !"PENDING_PAYMENT".equalsIgnoreCase(order.getStatus().getCode())) {
            throw new IllegalArgumentException(bundle.getString("payment.order.not.payable"));
        }

        if (order.getOrderDate() == null ||
                order.getOrderDate().plusMinutes(60).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(bundle.getString("order.payment.expired"));
        }

        boolean alreadyPaid = paymentRepository.findFirstByOrder_OrderIdAndPaymentStatus_StatusIdOrderByCreatedAtDesc(
                        orderId, PaymentStatusCode.SUCCESS.getStatusId())
                .isPresent();

        if (alreadyPaid) {
            throw new IllegalArgumentException(bundle.getString("payment.already.completed"));
        }

        if (order.getTotalAmount() == null || order.getTotalAmount().signum() <= 0) {
            throw new IllegalArgumentException(bundle.getString("order.amount.invalid"));
        }

        PaymentEntity payment = new PaymentEntity();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod("MOCK");

        if ("SUCCESS".equals(result)) {
            payment.setPaymentStatus(getPaymentStatus(PaymentStatusCode.SUCCESS));
            payment.setTransactionRef("MOCK-" + UUID.randomUUID());
            payment.setPaidAt(LocalDateTime.now());

            order.setStatus(getOrderStatus("CONFIRMED"));
            orderRepository.save(order);
        } else {
            payment.setPaymentStatus(getPaymentStatus(PaymentStatusCode.FAILED));
            payment.setFailureReason(bundle.getString("payment.failed"));
        }

        return toResponseDto(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponseDto> getPaymentsForOrder(Long orderId) {
        UserEntity currentUser = currentUserService.getCurrentUser();

        if (isAdmin()) {
            orderRepository.findById(orderId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            bundle.getString("order.not.found")
                    ));
        } else {
            orderRepository.findByOrderIdAndUser_UserId(orderId, currentUser.getUserId())
                    .orElseThrow(() -> new AccessDeniedException(
                            bundle.getString("user.access.denied.order.ownership.mismatch")
                    ));
        }

        return paymentRepository
                .findByOrder_OrderIdOrderByCreatedAtDesc(orderId)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    private PaymentResponseDto toResponseDto(PaymentEntity payment) {
        PaymentResponseDto response = new PaymentResponseDto();
        response.setPaymentId(payment.getPaymentId());
        response.setOrderId(payment.getOrder().getOrderId());
        response.setAmount(payment.getAmount());
        response.setPaymentStatus(payment.getPaymentStatus().getStatusCode());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setTransactionRef(payment.getTransactionRef());
        response.setCreatedAt(payment.getCreatedAt());
        response.setPaidAt(payment.getPaidAt());
        response.setFailureReason(payment.getFailureReason());
        return response;
    }
}