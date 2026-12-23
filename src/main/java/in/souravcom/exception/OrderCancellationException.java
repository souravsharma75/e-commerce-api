package in.souravcom.exception;

public class OrderCancellationException extends ResourceNotFoundException {
    public OrderCancellationException(String message) {
        super(message);
    }
}
