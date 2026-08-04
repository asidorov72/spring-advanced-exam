package bg.softuni.booknestadvanced.web.controller;

import bg.softuni.booknestadvanced.model.dto.UserLoginRequest;
import bg.softuni.booknestadvanced.model.dto.UserRegisterRequest;
import bg.softuni.booknestadvanced.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public ModelAndView getLoginPage() {
        return new ModelAndView("login")
                .addObject("userLoginRequest", new UserLoginRequest());
    }

    @GetMapping("/register")
    public ModelAndView getRegisterPage() {
        return new ModelAndView("register")
                .addObject("userRegisterRequest", new UserRegisterRequest());
    }

    @PostMapping("/register")
    public ModelAndView register(
            @Valid UserRegisterRequest userRegisterRequest,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return new ModelAndView("register")
                    .addObject("userRegisterRequest", userRegisterRequest);
        }

        boolean registered = userService.register(userRegisterRequest);

        if (!registered) {
            return new ModelAndView("register")
                    .addObject("userRegisterRequest", userRegisterRequest)
                    .addObject("registerError", true);
        }

        return new ModelAndView("redirect:/login");
    }
}