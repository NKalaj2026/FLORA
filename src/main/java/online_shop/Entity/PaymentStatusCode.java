package online_shop.Entity;

public enum PaymentStatusCode {

        PENDING(1L, "PENDING"),
        SUCCESS(2L, "SUCCESS"),
        FAILED(3L, "FAILED"),
        CANCELLED(4L, "CANCELLED");

        private final Long statusId;
        private final String code;

        PaymentStatusCode(Long statusId, String code) {
            this.statusId = statusId;
            this.code = code;
        }

        public Long getStatusId() {
            return statusId;
        }

        public String getCode() {
            return code;
        }
    }

