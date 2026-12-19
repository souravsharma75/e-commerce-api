package in.souravcom.exception;

public class CategoryAlreadyExistsException extends ConflictException {
    public CategoryAlreadyExistsException(String message) {
        super(message);
    }
}
