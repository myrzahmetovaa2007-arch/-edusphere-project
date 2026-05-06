package kz.aiu.learningplatform.controller;

import kz.aiu.learningplatform.dto.RegistrationRequest;
import kz.aiu.learningplatform.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserAccountService userAccountService;

    public AuthController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegistrationRequest());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationRequest form, BindingResult bindingResult) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Пароли не совпадают.");
        }

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            userAccountService.registerStudent(form);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("email", "email.duplicate", ex.getMessage());
            return "auth/register";
        }

        return "redirect:/login?registered";
    }
}
