package kz.aiu.learningplatform.controller;

import kz.aiu.learningplatform.service.CourseService;
import kz.aiu.learningplatform.service.EnrollmentService;
import kz.aiu.learningplatform.service.LessonProgressService;
import kz.aiu.learningplatform.service.QuizService;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final LessonProgressService lessonProgressService;
    private final QuizService quizService;

    public CourseController(
            CourseService courseService,
            EnrollmentService enrollmentService,
            LessonProgressService lessonProgressService,
            QuizService quizService
    ) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.lessonProgressService = lessonProgressService;
        this.quizService = quizService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("courses", courseService.findAllCourses());
        return "courses/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("course", courseService.findCourse(id));
        model.addAttribute("enrollmentCount", enrollmentService.countCourseEnrollments(id));
        boolean enrolled = userDetails != null && enrollmentService.isEnrolled(userDetails.getUsername(), id);
        List<Long> completedLessonIds = enrolled
                ? lessonProgressService.findCompletedLessonIds(userDetails.getUsername(), id)
                : List.of();
        Map<Long, ?> latestQuizAttempts = enrolled
                ? quizService.findLatestAttemptsByCourse(userDetails.getUsername(), id)
                : Map.of();
        model.addAttribute("enrolled", enrolled);
        model.addAttribute("completedLessonIds", completedLessonIds);
        model.addAttribute("quizzes", quizService.findCourseQuizzes(id));
        model.addAttribute("latestQuizAttempts", latestQuizAttempts);
        return "courses/details";
    }

    @PostMapping("/{id}/enroll")
    public String enroll(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        boolean created = enrollmentService.enroll(userDetails.getUsername(), id);
        if (created) {
            return "redirect:/profile?enrolled";
        }
        return "redirect:/courses/" + id + "?alreadyEnrolled";
    }
}
