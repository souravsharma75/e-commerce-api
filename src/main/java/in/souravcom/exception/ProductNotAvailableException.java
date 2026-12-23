package in.souravcom.exception;

public class ProductNotAvailableException extends ConflictException {
    public ProductNotAvailableException(String message) {
        super(message);
    }
}
