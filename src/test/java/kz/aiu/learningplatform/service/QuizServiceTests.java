package kz.aiu.learningplatform.service;

import java.util.HashMap;
import java.util.Map;
import kz.aiu.learningplatform.entity.Course;
import kz.aiu.learningplatform.entity.CourseQuiz;
import kz.aiu.learningplatform.entity.QuizAttempt;
import kz.aiu.learningplatform.entity.QuizQuestion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class QuizServiceTests {

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private QuizService quizService;

    @Test
    void submitQuizSavesPassingAttempt() {
        Course course = courseService.findAllCourses().stream()
                .filter(item -> "Основы Java".equals(item.getTitle()))
                .findFirst()
                .orElseThrow();
        enrollmentService.enroll("student@platform.local", course.getId());

        CourseQuiz quiz = quizService.findCourseQuizzes(course.getId()).get(0);
        Map<Long, Integer> answers = new HashMap<>();
        for (QuizQuestion question : quiz.getQuestions()) {
            answers.put(question.getId(), question.getCorrectOption());
        }

        QuizAttempt attempt = quizService.submitQuiz("student@platform.local", quiz.getId(), answers);

        assertThat(attempt.getScorePercent()).isEqualTo(100);
        assertThat(attempt.isPassed()).isTrue();
        assertThat(attempt.getCorrectAnswers()).isEqualTo(attempt.getTotalQuestions());
        assertThat(quizService.findLatestAttempt("student@platform.local", quiz.getId())).isPresent();
    }

    @Test
    void latestAttemptPerQuizUsesMostRecentSubmission() {
        Course course = courseService.findAllCourses().stream()
                .filter(item -> "Основы Java".equals(item.getTitle()))
                .findFirst()
                .orElseThrow();
        enrollmentService.enroll("student@platform.local", course.getId());

        CourseQuiz quiz = quizService.findCourseQuizzes(course.getId()).get(0);

        Map<Long, Integer> wrongAnswers = new HashMap<>();
        for (QuizQuestion question : quiz.getQuestions()) {
            wrongAnswers.put(question.getId(), question.getCorrectOption() == 1 ? 2 : 1);
        }
        quizService.submitQuiz("student@platform.local", quiz.getId(), wrongAnswers);

        Map<Long, Integer> correctAnswers = new HashMap<>();
        for (QuizQuestion question : quiz.getQuestions()) {
            correctAnswers.put(question.getId(), question.getCorrectOption());
        }
        quizService.submitQuiz("student@platform.local", quiz.getId(), correctAnswers);

        QuizAttempt latestAttempt = quizService.findLatestAttempt("student@platform.local", quiz.getId()).orElseThrow();
        Map<Long, QuizAttempt> latestByCourse = quizService.findLatestAttemptsByCourse("student@platform.local", course.getId());

        assertThat(latestAttempt.getScorePercent()).isEqualTo(100);
        assertThat(latestByCourse.get(quiz.getId()).getScorePercent()).isEqualTo(100);
        assertThat(latestByCourse.get(quiz.getId()).isPassed()).isTrue();
    }
}
