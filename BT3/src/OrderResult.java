public class OrderResult {
    private final OrderStatus status;
    private final String message;

    public OrderResult(OrderStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}