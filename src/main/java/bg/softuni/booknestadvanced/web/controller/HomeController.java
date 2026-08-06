package bg.softuni.booknestadvanced.web.controller;

import bg.softuni.booknestadvanced.model.enums.Genre;
import bg.softuni.booknestadvanced.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class HomeController {

    private final BookService bookService;

    public HomeController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/error/403")
    public ModelAndView accessDenied() {
        ModelAndView mv = new ModelAndView("errors");

        mv.addObject("status", 403);
        mv.addObject("error", "Forbidden");
        mv.addObject(
                "message",
                "You do not have permission to access this page."
        );

        return mv;
    }

    @GetMapping("/")
    public ModelAndView viewHomePage() {
        ModelAndView mv = new ModelAndView("home");

        mv.addObject("activePage", "home");

        mv.addObject("recentlyAddedBooks", bookService.getRecentlyAddedBooks());
        mv.addObject("featuredBooks", bookService.getFeaturedBooks());
        mv.addObject("genres", Genre.values());
        mv.addObject("popularBooks", bookService.getPopularBooks());
        mv.addObject("readersChoiceBook", bookService.getReadersChoiceBook());
        mv.addObject("books", bookService.getAllBooks());

        return mv;
    }
}