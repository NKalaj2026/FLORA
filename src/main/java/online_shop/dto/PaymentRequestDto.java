package online_shop.dto;

public class PaymentRequestDto {

    private String paymentMethod = "MOCK";

    // Only for testing the mock payment flow
    private String simulateResult = "SUCCESS";

    public PaymentRequestDto() {
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getSimulateResult() {
        return simulateResult;
    }

    public void setSimulateResult(String simulateResult) {
        this.simulateResult = simulateResult;
    }
}




