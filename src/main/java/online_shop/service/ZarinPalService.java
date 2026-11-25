package online_shop.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import online_shop.config.ZarinPalConfig;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

@Service
public class ZarinPalService {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle("messages", Locale.forLanguageTag("fa"));

    private final ZarinPalConfig config;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public ZarinPalService(ZarinPalConfig config) {
        this.config = config;
        this.restClient = RestClient.create();
        this.objectMapper = new ObjectMapper();
    }

    public String getPaymentUrl(String authority) {
        return config.getStartPayUrl() + authority;
    }

    public PaymentRequestResult requestPayment(BigDecimal amountToman, Long orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException(
                    bundle.getString("payment.zarinpal.amount.invalid")
            );
        }

        long amount = toExactAmount(amountToman);

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("order_id", orderId.toString());

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("merchant_id", config.getMerchantId());
        requestBody.put("amount", amount);
        requestBody.put("currency", config.getCurrency());
        requestBody.put("callback_url", config.getCallbackUrl());
        requestBody.put("description", "پرداخت سفارش شماره " + orderId);
        requestBody.put("metadata", metadata);

        try {
            String responseBody = postJson(config.getRequestUrl(), requestBody);
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode data = root.path("data");

            int code = data.path("code").asInt(-1);
            if (code != 100) {
                throw new IllegalStateException(
                        bundle.getString("payment.zarinpal.request.failed")
                                + " " + root.path("errors")
                );
            }

            String authority = data.path("authority").asText(null);
            if (authority == null || authority.isBlank()) {
                throw new IllegalStateException(
                        bundle.getString("payment.zarinpal.authority.missing")
                );
            }

            return new PaymentRequestResult(authority, getPaymentUrl(authority));

        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    bundle.getString("payment.zarinpal.request.invalid"),
                    exception
            );
        } catch (RestClientException exception) {
            throw new IllegalStateException(
                    bundle.getString("payment.zarinpal.connection.failed"),
                    exception
            );
        }
    }

    public VerifyResult verifyPayment(String authority, BigDecimal amountToman) {
        if (authority == null || authority.isBlank()) {
            throw new IllegalArgumentException(
                    bundle.getString("payment.zarinpal.authority.required")
            );
        }

        long amount = toExactAmount(amountToman);

        Map<String, Object> requestBody = Map.of(
                "merchant_id", config.getMerchantId(),
                "amount", amount,
                "authority", authority
        );

        try {
            String responseBody = postJson(config.getVerifyUrl(), requestBody);
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode data = root.path("data");
            JsonNode errors = root.path("errors");

            // پاسخ موفق (کد 100 یا 101) داخل data قرار دارد
            if (data.isObject() && data.has("code")) {
                int code = data.path("code").asInt();
                String refId = data.path("ref_id").asText(null);
                String message = data.path("message").asText("");
                return new VerifyResult(code, refId, message);
            }

            // پاسخ خطا در نسخه ۴ (مثل -50، -51، -54) داخل errors قرار دارد
            if (errors.isObject() && errors.has("code")) {
                int errorCode = errors.path("code").asInt();
                String errorMessage = errors.path("message").asText("");
                return new VerifyResult(errorCode, null, errorMessage);
            }

            throw new IllegalStateException(
                    bundle.getString("payment.zarinpal.verify.invalid")
            );

        } catch (JsonProcessingException | RestClientException e) {
            throw new IllegalStateException(
                    bundle.getString("payment.zarinpal.verify.failed")
                            + " جزئیات: " + e.getMessage(),
                    e
            );
        }
    }

    private long toExactAmount(BigDecimal amountToman) {
        if (amountToman == null || amountToman.signum() <= 0) {
            throw new IllegalArgumentException(
                    bundle.getString("payment.zarinpal.amount.invalid")
            );
        }
        try {
            return amountToman
                    .setScale(0, RoundingMode.UNNECESSARY)
                    .longValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    bundle.getString("payment.zarinpal.amount.integer")
            );
        }
    }

    private String postJson(String url, Object requestBody) {
        return restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .exchange((request, response) -> {
                    String body = new String(
                            response.getBody().readAllBytes(),
                            StandardCharsets.UTF_8
                    );
                    if (response.getStatusCode().is5xxServerError()) {
                        throw new IllegalStateException(
                                "ZarinPal Server Error: "
                                        + response.getStatusCode()
                                        + " | Response: " + body
                        );
                    }
                    return body;
                });
    }

    public record PaymentRequestResult(String authority, String paymentUrl) {
    }

    public record VerifyResult(int code, String refId, String message) {
    }
}