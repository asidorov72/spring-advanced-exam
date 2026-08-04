package bg.softuni.booknestadvanced.web.advice;

import bg.softuni.booknestadvanced.model.security.BookNestUserDetails;
import bg.softuni.booknestadvanced.service.ReservationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final ReservationService reservationService;

    public GlobalModelAttributes(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @ModelAttribute("reservationCount")
    public long reservationCount(
            @AuthenticationPrincipal BookNestUserDetails currentUser
    ) {
        if (currentUser == null) {
            return 0;
        }

        return reservationService.getReservationCount(currentUser.getId());
    }
}