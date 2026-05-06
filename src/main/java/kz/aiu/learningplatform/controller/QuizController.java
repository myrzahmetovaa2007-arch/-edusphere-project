package kz.aiu.learningplatform.controller;

import java.util.HashMap;
import java.util.Map;
import kz.aiu.learningplatform.entity.CourseQuiz;
import kz.aiu.learningplatform.service.EnrollmentService;
import kz.aiu.learningplatform.service.QuizService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/quizzes")
public class QuizController {

    private final QuizService quizService;
    private final EnrollmentService enrollmentService;

    public QuizController(QuizService quizService, EnrollmentService enrollmentService) {
        this.quizService = quizService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        CourseQuiz quiz = quizService.findQuiz(id);
        model.addAttribute("quiz", quiz);

        boolean enrolled = userDetails != null
                && enrollmentService.isEnrolled(userDetails.getUsername(), quiz.getCourse().getId());
        model.addAttribute("enrolled", enrolled);

        if (userDetails != null && enrolled) {
            model.addAttribute("latestAttempt", quizService.findLatestAttempt(userDetails.getUsername(), id).orElse(null));
        }

        return "quizzes/details";
    }

    @PostMapping("/{id}/submit")
    public String submit(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Map<String, String> requestParams
    ) {
        CourseQuiz quiz = quizService.findQuiz(id);
        if (!enrollmentService.isEnrolled(userDetails.getUsername(), quiz.getCourse().getId())) {
            return "redirect:/courses/" + quiz.getCourse().getId() + "?needsEnrollment";
        }
        if (quiz.getQuestions().isEmpty()) {
            return "redirect:/quizzes/" + id + "?unavailable";
        }

        quizService.submitQuiz(userDetails.getUsername(), id, extractAnswers(requestParams));
        return "redirect:/quizzes/" + id + "?submitted";
    }

    private Map<Long, Integer> extractAnswers(Map<String, String> requestParams) {
        Map<Long, Integer> answers = new HashMap<>();
        for (Map.Entry<String, String> entry : requestParams.entrySet()) {
            String key = entry.getKey();
            if (!key.startsWith("question-")) {
                continue;
            }
            try {
                Long questionId = Long.parseLong(key.substring("question-".length()));
                Integer answer = Integer.parseInt(entry.getValue());
                answers.put(questionId, answer);
            } catch (NumberFormatException ignored) {
                // Ignore malformed fields from the client.
            }
        }
        return answers;
    }
}
