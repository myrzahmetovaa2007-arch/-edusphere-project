package kz.aiu.learningplatform.service;

import kz.aiu.learningplatform.dto.QuizForm;
import kz.aiu.learningplatform.dto.QuizQuestionForm;
import kz.aiu.learningplatform.entity.Course;
import kz.aiu.learningplatform.entity.CourseQuiz;
import kz.aiu.learningplatform.entity.QuizQuestion;
import kz.aiu.learningplatform.repository.CourseQuizRepository;
import kz.aiu.learningplatform.repository.QuizAttemptRepository;
import kz.aiu.learningplatform.repository.QuizQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuizManagementService {

    private final CourseService courseService;
    private final CourseQuizRepository courseQuizRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public QuizManagementService(
            CourseService courseService,
            CourseQuizRepository courseQuizRepository,
            QuizQuestionRepository quizQuestionRepository,
            QuizAttemptRepository quizAttemptRepository
    ) {
        this.courseService = courseService;
        this.courseQuizRepository = courseQuizRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    @Transactional(readOnly = true)
    public CourseQuiz findQuiz(Long id) {
        return courseQuizRepository.findWithCourseAndQuestionsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found: " + id));
    }

    @Transactional(readOnly = true)
    public QuizQuestion findQuestion(Long id) {
        return quizQuestionRepository.findWithQuizById(id)
                .orElseThrow(() -> new IllegalArgumentException("Question not found: " + id));
    }

    public CourseQuiz createQuiz(Long courseId, QuizForm form) {
        Course course = courseService.findCourse(courseId);
        CourseQuiz quiz = new CourseQuiz(
                form.getTitle().trim(),
                form.getDescription().trim(),
                form.getPassingScorePercent(),
                form.getOrderNumber()
        );
        course.addQuiz(quiz);
        return courseQuizRepository.save(quiz);
    }

    public CourseQuiz updateQuiz(Long quizId, QuizForm form) {
        CourseQuiz quiz = findQuiz(quizId);
        quiz.setTitle(form.getTitle().trim());
        quiz.setDescription(form.getDescription().trim());
        quiz.setPassingScorePercent(form.getPassingScorePercent());
        quiz.setOrderNumber(form.getOrderNumber());
        return quiz;
    }

    public Long deleteQuiz(Long quizId) {
        CourseQuiz quiz = findQuiz(quizId);
        Long courseId = quiz.getCourse().getId();
        quizAttemptRepository.deleteAllByQuizId(quizId);
        quizQuestionRepository.deleteAllByQuizId(quizId);
        courseQuizRepository.delete(quiz);
        return courseId;
    }

    public QuizQuestion createQuestion(Long quizId, QuizQuestionForm form) {
        CourseQuiz quiz = findQuiz(quizId);
        QuizQuestion question = new QuizQuestion(
                form.getText().trim(),
                form.getOptionA().trim(),
                form.getOptionB().trim(),
                form.getOptionC().trim(),
                form.getOptionD().trim(),
                form.getCorrectOption(),
                form.getOrderNumber()
        );
        quiz.addQuestion(question);
        return quizQuestionRepository.save(question);
    }

    public QuizQuestion updateQuestion(Long questionId, QuizQuestionForm form) {
        QuizQuestion question = findQuestion(questionId);
        question.setText(form.getText().trim());
        question.setOptionA(form.getOptionA().trim());
        question.setOptionB(form.getOptionB().trim());
        question.setOptionC(form.getOptionC().trim());
        question.setOptionD(form.getOptionD().trim());
        question.setCorrectOption(form.getCorrectOption());
        question.setOrderNumber(form.getOrderNumber());
        return question;
    }

    public Long deleteQuestion(Long questionId) {
        QuizQuestion question = findQuestion(questionId);
        Long quizId = question.getQuiz().getId();
        question.getQuiz().getQuestions().remove(question);
        quizQuestionRepository.delete(question);
        return quizId;
    }

    @Transactional(readOnly = true)
    public long countAttempts(Long quizId) {
        return quizAttemptRepository.countByQuizId(quizId);
    }

    public QuizForm toQuizForm(CourseQuiz quiz) {
        QuizForm form = new QuizForm();
        form.setTitle(quiz.getTitle());
        form.setDescription(quiz.getDescription());
        form.setPassingScorePercent(quiz.getPassingScorePercent());
        form.setOrderNumber(quiz.getOrderNumber());
        return form;
    }

    public QuizQuestionForm toQuestionForm(QuizQuestion question) {
        QuizQuestionForm form = new QuizQuestionForm();
        form.setText(question.getText());
        form.setOptionA(question.getOptionA());
        form.setOptionB(question.getOptionB());
        form.setOptionC(question.getOptionC());
        form.setOptionD(question.getOptionD());
        form.setCorrectOption(question.getCorrectOption());
        form.setOrderNumber(question.getOrderNumber());
        return form;
    }
}
