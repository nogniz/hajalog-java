package hajalog.model;

/** 필수 입력이 빠졌거나 잘못된 값이 들어왔을 때 던지는 예외 */
public class InvalidInputException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
