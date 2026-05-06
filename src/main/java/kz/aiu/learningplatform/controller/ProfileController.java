package kz.aiu.learningplatform.controller;

import kz.aiu.learningplatform.service.EnrollmentService;
import kz.aiu.learningplatform.service.UserAccountService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    private final EnrollmentService enrollmentService;
    private final UserAccountService userAccountService;

    public ProfileController(EnrollmentService enrollmentService, UserAccountService userAccountService) {
        this.enrollmentService = enrollmentService;
        this.userAccountService = userAccountService;
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("currentUser", userAccountService.findRequiredByEmail(userDetails.getUsername()));
        model.addAttribute("enrollments", enrollmentService.findUserEnrollments(userDetails.getUsername()));
        return "profile";
    }
}
