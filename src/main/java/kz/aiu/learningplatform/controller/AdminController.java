package kz.aiu.learningplatform.controller;

import jakarta.validation.Valid;
import kz.aiu.learningplatform.dto.CourseForm;
import kz.aiu.learningplatform.dto.LessonForm;
import kz.aiu.learningplatform.dto.QuizForm;
import kz.aiu.learningplatform.dto.QuizQuestionForm;
import kz.aiu.learningplatform.entity.Course;
import kz.aiu.learningplatform.entity.CourseQuiz;
import kz.aiu.learningplatform.entity.Lesson;
import kz.aiu.learningplatform.entity.QuizQuestion;
import kz.aiu.learningplatform.service.CourseManagementService;
import kz.aiu.learningplatform.service.CourseService;
import kz.aiu.learningplatform.service.QuizManagementService;
import kz.aiu.learningplatform.service.QuizService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CourseService courseService;
    private final CourseManagementService courseManagementService;
    private final QuizService quizService;
    private final QuizManagementService quizManagementService;

    public AdminController(
            CourseService courseService,
            CourseManagementService courseManagementService,
            QuizService quizService,
            QuizManagementService quizManagementService
    ) {
        this.courseService = courseService;
        this.courseManagementService = courseManagementService;
        this.quizService = quizService;
        this.quizManagementService = quizManagementService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("courses", courseService.findAllCourses());
        return "admin/dashboard";
    }

    @GetMapping("/courses/new")
    public String newCourseForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new CourseForm());
        }
        model.addAttribute("pageTitle", "Новый курс");
        model.addAttribute("submitLabel", "Создать курс");
        model.addAttribute("formAction", "/admin/courses");
        return "admin/course-form";
    }

    @PostMapping("/courses")
    public String createCourse(@Valid @ModelAttribute("form") CourseForm form, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Новый курс");
            model.addAttribute("submitLabel", "Создать курс");
            model.addAttribute("formAction", "/admin/courses");
            return "admin/course-form";
        }

        Course course = courseManagementService.createCourse(form);
        return "redirect:/admin/courses/" + course.getId() + "?created";
    }

    @GetMapping("/courses/{id}")
    public String courseDetails(@PathVariable Long id, Model model) {
        model.addAttribute("course", courseManagementService.findCourse(id));
        model.addAttribute("quizzes", quizService.findCourseQuizzes(id));
        return "admin/course-details";
    }

    @GetMapping("/courses/{id}/edit")
    public String editCourseForm(@PathVariable Long id, Model model) {
        Course course = courseManagementService.findCourse(id);
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", courseManagementService.toCourseForm(course));
        }
        model.addAttribute("course", course);
        model.addAttribute("pageTitle", "Редактирование курса");
        model.addAttribute("submitLabel", "Сохранить изменения");
        model.addAttribute("formAction", "/admin/courses/" + id);
        return "admin/course-form";
    }

    @PostMapping("/courses/{id}")
    public String updateCourse(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") CourseForm form,
            BindingResult bindingResult,
            Model model
    ) {
        Course course = courseManagementService.findCourse(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", course);
            model.addAttribute("pageTitle", "Редактирование курса");
            model.addAttribute("submitLabel", "Сохранить изменения");
            model.addAttribute("formAction", "/admin/courses/" + id);
            return "admin/course-form";
        }

        courseManagementService.updateCourse(id, form);
        return "redirect:/admin/courses/" + id + "?updated";
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id) {
        courseManagementService.deleteCourse(id);
        return "redirect:/admin?courseDeleted";
    }

    @GetMapping("/courses/{courseId}/lessons/new")
    public String newLessonForm(@PathVariable Long courseId, Model model) {
        Course course = courseManagementService.findCourse(courseId);
        if (!model.containsAttribute("form")) {
            LessonForm form = new LessonForm();
            form.setOrderNumber(course.getLessons().size() + 1);
            model.addAttribute("form", form);
        }
        model.addAttribute("course", course);
        model.addAttribute("pageTitle", "Новый урок");
        model.addAttribute("submitLabel", "Создать урок");
        model.addAttribute("formAction", "/admin/courses/" + courseId + "/lessons");
        return "admin/lesson-form";
    }

    @PostMapping("/courses/{courseId}/lessons")
    public String createLesson(
            @PathVariable Long courseId,
            @Valid @ModelAttribute("form") LessonForm form,
            BindingResult bindingResult,
            Model model
    ) {
        Course course = courseManagementService.findCourse(courseId);
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", course);
            model.addAttribute("pageTitle", "Новый урок");
            model.addAttribute("submitLabel", "Создать урок");
            model.addAttribute("formAction", "/admin/courses/" + courseId + "/lessons");
            return "admin/lesson-form";
        }

        courseManagementService.createLesson(courseId, form);
        return "redirect:/admin/courses/" + courseId + "?lessonCreated";
    }

    @GetMapping("/lessons/{id}/edit")
    public String editLessonForm(@PathVariable Long id, Model model) {
        Lesson lesson = courseManagementService.findLesson(id);
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", courseManagementService.toLessonForm(lesson));
        }
        model.addAttribute("lesson", lesson);
        model.addAttribute("course", lesson.getCourse());
        model.addAttribute("pageTitle", "Редактирование урока");
        model.addAttribute("submitLabel", "Сохранить урок");
        model.addAttribute("formAction", "/admin/lessons/" + id);
        return "admin/lesson-form";
    }

    @PostMapping("/lessons/{id}")
    public String updateLesson(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") LessonForm form,
            BindingResult bindingResult,
            Model model
    ) {
        Lesson lesson = courseManagementService.findLesson(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("lesson", lesson);
            model.addAttribute("course", lesson.getCourse());
            model.addAttribute("pageTitle", "Редактирование урока");
            model.addAttribute("submitLabel", "Сохранить урок");
            model.addAttribute("formAction", "/admin/lessons/" + id);
            return "admin/lesson-form";
        }

        courseManagementService.updateLesson(id, form);
        return "redirect:/admin/courses/" + lesson.getCourse().getId() + "?lessonUpdated";
    }

    @PostMapping("/lessons/{id}/delete")
    public String deleteLesson(@PathVariable Long id) {
        Long courseId = courseManagementService.deleteLesson(id);
        return "redirect:/admin/courses/" + courseId + "?lessonDeleted";
    }

    @GetMapping("/courses/{courseId}/quizzes/new")
    public String newQuizForm(@PathVariable Long courseId, Model model) {
        Course course = courseManagementService.findCourse(courseId);
        if (!model.containsAttribute("form")) {
            QuizForm form = new QuizForm();
            form.setPassingScorePercent(60);
            form.setOrderNumber(quizService.findCourseQuizzes(courseId).size() + 1);
            model.addAttribute("form", form);
        }
        model.addAttribute("course", course);
        model.addAttribute("pageTitle", "Новый тест");
        model.addAttribute("submitLabel", "Создать тест");
        model.addAttribute("formAction", "/admin/courses/" + courseId + "/quizzes");
        return "admin/quiz-form";
    }

    @PostMapping("/courses/{courseId}/quizzes")
    public String createQuiz(
            @PathVariable Long courseId,
            @Valid @ModelAttribute("form") QuizForm form,
            BindingResult bindingResult,
            Model model
    ) {
        Course course = courseManagementService.findCourse(courseId);
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", course);
            model.addAttribute("pageTitle", "Новый тест");
            model.addAttribute("submitLabel", "Создать тест");
            model.addAttribute("formAction", "/admin/courses/" + courseId + "/quizzes");
            return "admin/quiz-form";
        }

        CourseQuiz quiz = quizManagementService.createQuiz(courseId, form);
        return "redirect:/admin/quizzes/" + quiz.getId() + "?created";
    }

    @GetMapping("/quizzes/{id}")
    public String quizDetails(@PathVariable Long id, Model model) {
        model.addAttribute("quiz", quizManagementService.findQuiz(id));
        model.addAttribute("attemptCount", quizManagementService.countAttempts(id));
        return "admin/quiz-details";
    }

    @GetMapping("/quizzes/{id}/edit")
    public String editQuizForm(@PathVariable Long id, Model model) {
        CourseQuiz quiz = quizManagementService.findQuiz(id);
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", quizManagementService.toQuizForm(quiz));
        }
        model.addAttribute("quiz", quiz);
        model.addAttribute("course", quiz.getCourse());
        model.addAttribute("pageTitle", "Редактирование теста");
        model.addAttribute("submitLabel", "Сохранить тест");
        model.addAttribute("formAction", "/admin/quizzes/" + id);
        return "admin/quiz-form";
    }

    @PostMapping("/quizzes/{id}")
    public String updateQuiz(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") QuizForm form,
            BindingResult bindingResult,
            Model model
    ) {
        CourseQuiz quiz = quizManagementService.findQuiz(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("quiz", quiz);
            model.addAttribute("course", quiz.getCourse());
            model.addAttribute("pageTitle", "Редактирование теста");
            model.addAttribute("submitLabel", "Сохранить тест");
            model.addAttribute("formAction", "/admin/quizzes/" + id);
            return "admin/quiz-form";
        }

        quizManagementService.updateQuiz(id, form);
        return "redirect:/admin/quizzes/" + id + "?updated";
    }

    @PostMapping("/quizzes/{id}/delete")
    public String deleteQuiz(@PathVariable Long id) {
        Long courseId = quizManagementService.deleteQuiz(id);
        return "redirect:/admin/courses/" + courseId + "?quizDeleted";
    }

    @GetMapping("/quizzes/{quizId}/questions/new")
    public String newQuestionForm(@PathVariable Long quizId, Model model) {
        CourseQuiz quiz = quizManagementService.findQuiz(quizId);
        if (!model.containsAttribute("form")) {
            QuizQuestionForm form = new QuizQuestionForm();
            form.setCorrectOption(1);
            form.setOrderNumber(quiz.getQuestions().size() + 1);
            model.addAttribute("form", form);
        }
        model.addAttribute("quiz", quiz);
        model.addAttribute("course", quiz.getCourse());
        model.addAttribute("pageTitle", "Новый вопрос");
        model.addAttribute("submitLabel", "Создать вопрос");
        model.addAttribute("formAction", "/admin/quizzes/" + quizId + "/questions");
        return "admin/question-form";
    }

    @PostMapping("/quizzes/{quizId}/questions")
    public String createQuestion(
            @PathVariable Long quizId,
            @Valid @ModelAttribute("form") QuizQuestionForm form,
            BindingResult bindingResult,
            Model model
    ) {
        CourseQuiz quiz = quizManagementService.findQuiz(quizId);
        if (bindingResult.hasErrors()) {
            model.addAttribute("quiz", quiz);
            model.addAttribute("course", quiz.getCourse());
            model.addAttribute("pageTitle", "Новый вопрос");
            model.addAttribute("submitLabel", "Создать вопрос");
            model.addAttribute("formAction", "/admin/quizzes/" + quizId + "/questions");
            return "admin/question-form";
        }

        quizManagementService.createQuestion(quizId, form);
        return "redirect:/admin/quizzes/" + quizId + "?questionCreated";
    }

    @GetMapping("/questions/{id}/edit")
    public String editQuestionForm(@PathVariable Long id, Model model) {
        QuizQuestion question = quizManagementService.findQuestion(id);
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", quizManagementService.toQuestionForm(question));
        }
        model.addAttribute("question", question);
        model.addAttribute("quiz", question.getQuiz());
        model.addAttribute("course", question.getQuiz().getCourse());
        model.addAttribute("pageTitle", "Редактирование вопроса");
        model.addAttribute("submitLabel", "Сохранить вопрос");
        model.addAttribute("formAction", "/admin/questions/" + id);
        return "admin/question-form";
    }

    @PostMapping("/questions/{id}")
    public String updateQuestion(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") QuizQuestionForm form,
            BindingResult bindingResult,
            Model model
    ) {
        QuizQuestion question = quizManagementService.findQuestion(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("question", question);
            model.addAttribute("quiz", question.getQuiz());
            model.addAttribute("course", question.getQuiz().getCourse());
            model.addAttribute("pageTitle", "Редактирование вопроса");
            model.addAttribute("submitLabel", "Сохранить вопрос");
            model.addAttribute("formAction", "/admin/questions/" + id);
            return "admin/question-form";
        }

        quizManagementService.updateQuestion(id, form);
        return "redirect:/admin/quizzes/" + question.getQuiz().getId() + "?questionUpdated";
    }

    @PostMapping("/questions/{id}/delete")
    public String deleteQuestion(@PathVariable Long id) {
        Long quizId = quizManagementService.deleteQuestion(id);
        return "redirect:/admin/quizzes/" + quizId + "?questionDeleted";
    }
}
