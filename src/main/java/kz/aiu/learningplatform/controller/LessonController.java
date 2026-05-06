package kz.aiu.learningplatform.controller;

import kz.aiu.learningplatform.entity.Lesson;
import kz.aiu.learningplatform.service.EnrollmentService;
import kz.aiu.learningplatform.service.LessonProgressService;
import kz.aiu.learningplatform.service.LessonService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/lessons")
public class LessonController {

    private final LessonService lessonService;
    private final EnrollmentService enrollmentService;
    private final LessonProgressService lessonProgressService;

    public LessonController(
            LessonService lessonService,
            EnrollmentService enrollmentService,
            LessonProgressService lessonProgressService
    ) {
        this.lessonService = lessonService;
        this.enrollmentService = enrollmentService;
        this.lessonProgressService = lessonProgressService;
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        Lesson lesson = lessonService.findLesson(id);
        model.addAttribute("lesson", lesson);

        boolean enrolled = userDetails != null
                && enrollmentService.isEnrolled(userDetails.getUsername(), lesson.getCourse().getId());
        boolean completed = userDetails != null && enrolled
                && lessonProgressService.isLessonCompleted(userDetails.getUsername(), lesson.getId());

        model.addAttribute("enrolled", enrolled);
        model.addAttribute("completed", completed);
        return "lessons/details";
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        Lesson lesson = lessonService.findLesson(id);
        try {
            boolean marked = lessonProgressService.completeLesson(userDetails.getUsername(), id);
            if (marked) {
                return "redirect:/lessons/" + id + "?completed";
            }
            return "redirect:/lessons/" + id + "?alreadyCompleted";
        } catch (IllegalStateException ex) {
            return "redirect:/courses/" + lesson.getCourse().getId() + "?needsEnrollment";
        }
    }
}
