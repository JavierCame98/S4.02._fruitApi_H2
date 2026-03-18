package cat.itacademy.s04.t02.n01.fruit_api_h2.exceptions;

public class FruitAlreadyExistsException extends RuntimeException {
    public FruitAlreadyExistsException(String message) {
        super(message);
    }
}
