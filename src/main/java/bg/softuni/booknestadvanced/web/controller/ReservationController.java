package bg.softuni.booknestadvanced.web.controller;

import bg.softuni.booknestadvanced.model.dto.ReservationDto;
import bg.softuni.booknestadvanced.model.security.BookNestUserDetails;
import bg.softuni.booknestadvanced.service.ReservationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/my")
    public ModelAndView getMyReservations(
            @AuthenticationPrincipal BookNestUserDetails currentUser
    ) {
        List<ReservationDto> reservations =
                reservationService.getUserReservations(currentUser.getId());

        return new ModelAndView("my-reservations")
                .addObject("reservations", reservations);
    }
}