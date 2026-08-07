package bg.softuni.booknestadvanced.web.advice;

import bg.softuni.booknestadvanced.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BookNotAvailableException.class)
    public String handleBookNotAvailable(
            BookNotAvailableException ex,
            Model model
    ) {
        return buildErrorPage(
                model,
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(BookNotFoundException.class)
    public String handleBookNotFound(
            BookNotFoundException ex,
            Model model
    ) {
        return buildErrorPage(
                model,
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    public String handleReservationNotFound(
            ReservationNotFoundException ex,
            Model model
    ) {
        return buildErrorPage(
                model,
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFound(
            UserNotFoundException ex,
            Model model
    ) {
        return buildErrorPage(
                model,
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public String handleUserAlreadyExists(
            UserAlreadyExistsException ex,
            Model model
    ) {
        return buildErrorPage(
                model,
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(BookAlreadyReservedException.class)
    public String handleBookAlreadyReserved(
            BookAlreadyReservedException ex,
            Model model
    ) {
        return buildErrorPage(
                model,
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(TransactionServiceException.class)
    public String handleTransactionService(
            TransactionServiceException ex,
            Model model
    ) {
        return buildErrorPage(
                model,
                HttpStatus.BAD_GATEWAY,
                ex.getMessage()
        );
    }

    private String buildErrorPage(
            Model model,
            HttpStatus status,
            String message
    ) {
        LOGGER.error(
                "HTTP {} {} - {}",
                status.value(),
                status.getReasonPhrase(),
                message
        );

        model.addAttribute("status", status.value());
        model.addAttribute("error", status.getReasonPhrase());
        model.addAttribute("message", message);

        return "errors";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public String handleNoResourceFound(
            NoResourceFoundException ex,
            Model model
    ) {
        return buildErrorPage(
                model,
                HttpStatus.NOT_FOUND,
                "The requested resource was not found."
        );
    }
}