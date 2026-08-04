package bg.softuni.booknestadvanced.web.controller;

import bg.softuni.booknestadvanced.model.dto.BookDto;
import bg.softuni.booknestadvanced.model.security.BookNestUserDetails;
import bg.softuni.booknestadvanced.service.BookService;
import bg.softuni.booknestadvanced.service.ReservationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final ReservationService reservationService;

    public BookController(
            BookService bookService,
            ReservationService reservationService
    ) {
        this.bookService = bookService;
        this.reservationService = reservationService;
    }

    @GetMapping
    public ModelAndView viewBooksPage(
            @RequestParam(required = false) String query
    ) {
        ModelAndView mv = new ModelAndView("books");

        mv.addObject("activePage", "books");
        mv.addObject("books", bookService.searchActiveBooks(query));
        mv.addObject("query", query);

        return mv;
    }

    @GetMapping("/{id}")
    public ModelAndView viewBookDetails(
            @PathVariable UUID id,
            @AuthenticationPrincipal BookNestUserDetails currentUser
    ) {
        BookDto book = bookService.getBookById(id);

        boolean reservedByCurrentUser = currentUser != null
                && reservationService.isReservedByCurrentUser(
                id,
                currentUser.getId()
        );

        return new ModelAndView("book-details")
                .addObject("book", book)
                .addObject("activePage", "books")
                .addObject("reservedByCurrentUser", reservedByCurrentUser);
    }

    @PostMapping("/{id}/reserve")
    public String reserveBook(
            @PathVariable UUID id,
            @AuthenticationPrincipal BookNestUserDetails currentUser,
            RedirectAttributes redirectAttributes
    ) {
        try {
            reservationService.reserveBook(id, currentUser.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Book reserved successfully!"
            );
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/books/" + id;
    }
}