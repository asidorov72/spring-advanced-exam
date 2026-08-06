package bg.softuni.booknestadvanced.exception;

public class BookAlreadyReservedException extends RuntimeException {

    public BookAlreadyReservedException(String message) {
        super(message);
    }
}