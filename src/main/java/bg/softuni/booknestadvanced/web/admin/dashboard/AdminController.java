package bg.softuni.booknestadvanced.web.admin.dashboard;

import bg.softuni.booknestadvanced.client.TransactionServiceClient;
import bg.softuni.booknestadvanced.service.BookService;
import bg.softuni.booknestadvanced.service.ReservationService;
import bg.softuni.booknestadvanced.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final BookService bookService;
    private final ReservationService reservationService;
    private final TransactionServiceClient transactionServiceClient;

    public AdminController(
            UserService userService,
            BookService bookService,
            ReservationService reservationService,
            TransactionServiceClient transactionServiceClient
    ) {
        this.userService = userService;
        this.bookService = bookService;
        this.reservationService = reservationService;
        this.transactionServiceClient = transactionServiceClient;
    }

    @GetMapping
    public ModelAndView dashboard() {
        ModelAndView mv = new ModelAndView("admin/dashboard");

        mv.addObject("activePage", "dashboard");

        mv.addObject("usersCount", userService.getUsersCount());
        mv.addObject("booksCount", bookService.getBooksCount());
        mv.addObject("reservationsCount", reservationService.getReservationsCount());
        mv.addObject(
                "transactionsCount",
                transactionServiceClient.getAllTransactions().size()
        );

        return mv;
    }
}