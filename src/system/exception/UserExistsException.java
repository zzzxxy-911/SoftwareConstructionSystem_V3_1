package system.exception;
public class UserExistsException extends BusinessException {
    public UserExistsException(String message) {
        super(message);
    }
}
