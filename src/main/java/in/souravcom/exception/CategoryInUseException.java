package in.souravcom.exception;

public class CategoryInUseException extends ConflictException {
    public CategoryInUseException(String message) {
        super(message);
    }
}
