package kz.aiu.learningplatform.service;

import kz.aiu.learningplatform.dto.QuizForm;
import kz.aiu.learningplatform.dto.QuizQuestionForm;
import kz.aiu.learningplatform.entity.Course;
import kz.aiu.learningplatform.entity.CourseQuiz;
import kz.aiu.learningplatform.entity.QuizQuestion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class QuizManagementServiceTests {

    @Autowired
    private CourseService courseService;

    @Autowired
    private QuizManagementService quizManagementService;

    @Test
    void createUpdateAndDeleteQuizWorks() {
        Course course = courseService.findAllCourses().stream()
                .filter(item -> "Spring Boot Web".equals(item.getTitle()))
                .findFirst()
                .orElseThrow();

        QuizForm createForm = new QuizForm();
        createForm.setTitle("Промежуточный тест");
        createForm.setDescription("Проверка после первых уроков");
        createForm.setPassingScorePercent(70);
        createForm.setOrderNumber(2);

        CourseQuiz quiz = quizManagementService.createQuiz(course.getId(), createForm);

        QuizQuestionForm questionForm = new QuizQuestionForm();
        questionForm.setText("Что делает аннотация @Controller?");
        questionForm.setOptionA("Создает базу данных");
        questionForm.setOptionB("Обрабатывает веб-запросы");
        questionForm.setOptionC("Шифрует пароль");
        questionForm.setOptionD("Создает Docker-образ");
        questionForm.setCorrectOption(2);
        questionForm.setOrderNumber(1);

        QuizQuestion question = quizManagementService.createQuestion(quiz.getId(), questionForm);

        QuizForm updateForm = new QuizForm();
        updateForm.setTitle("Обновленный тест");
        updateForm.setDescription("Новая формулировка");
        updateForm.setPassingScorePercent(80);
        updateForm.setOrderNumber(3);
        quizManagementService.updateQuiz(quiz.getId(), updateForm);

        QuizQuestionForm updateQuestionForm = new QuizQuestionForm();
        updateQuestionForm.setText("Какой слой обычно обрабатывает HTTP-запросы?");
        updateQuestionForm.setOptionA("Controller");
        updateQuestionForm.setOptionB("Repository");
        updateQuestionForm.setOptionC("Entity");
        updateQuestionForm.setOptionD("PasswordEncoder");
        updateQuestionForm.setCorrectOption(1);
        updateQuestionForm.setOrderNumber(2);
        quizManagementService.updateQuestion(question.getId(), updateQuestionForm);

        CourseQuiz updatedQuiz = quizManagementService.findQuiz(quiz.getId());
        QuizQuestion updatedQuestion = quizManagementService.findQuestion(question.getId());

        assertThat(updatedQuiz.getTitle()).isEqualTo("Обновленный тест");
        assertThat(updatedQuiz.getPassingScorePercent()).isEqualTo(80);
        assertThat(updatedQuiz.getQuestions()).hasSize(1);
        assertThat(updatedQuestion.getText()).contains("HTTP-запросы");
        assertThat(updatedQuestion.getCorrectOption()).isEqualTo(1);

        Long quizId = updatedQuiz.getId();
        quizManagementService.deleteQuestion(question.getId());
        assertThat(quizManagementService.findQuiz(quizId).getQuestions()).isEmpty();

        quizManagementService.deleteQuiz(quizId);
        assertQuizLookupFails(quizId);
    }

    private void assertQuizLookupFails(Long quizId) {
        try {
            quizManagementService.findQuiz(quizId);
        } catch (IllegalArgumentException ex) {
            assertThat(ex.getMessage()).contains("Quiz not found");
            return;
        }
        throw new AssertionError("Expected quiz lookup to fail after deletion");
    }
}
