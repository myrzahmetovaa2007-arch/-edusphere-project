package kz.aiu.learningplatform.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import kz.aiu.learningplatform.entity.CourseQuiz;
import kz.aiu.learningplatform.entity.QuizAttempt;
import kz.aiu.learningplatform.entity.QuizQuestion;
import kz.aiu.learningplatform.entity.UserAccount;
import kz.aiu.learningplatform.repository.CourseQuizRepository;
import kz.aiu.learningplatform.repository.QuizAttemptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuizService {

    private final CourseQuizRepository courseQuizRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final UserAccountService userAccountService;
    private final EnrollmentService enrollmentService;

    public QuizService(
            CourseQuizRepository courseQuizRepository,
            QuizAttemptRepository quizAttemptRepository,
            UserAccountService userAccountService,
            EnrollmentService enrollmentService
    ) {
        this.courseQuizRepository = courseQuizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.userAccountService = userAccountService;
        this.enrollmentService = enrollmentService;
    }

    @Transactional(readOnly = true)
    public CourseQuiz findQuiz(Long id) {
        return courseQuizRepository.findWithCourseAndQuestionsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<CourseQuiz> findCourseQuizzes(Long courseId) {
        return courseQuizRepository.findAllByCourseIdOrderByOrderNumberAsc(courseId);
    }

    @Transactional(readOnly = true)
    public Optional<QuizAttempt> findLatestAttempt(String email, Long quizId) {
        UserAccount user = userAccountService.findRequiredByEmail(email);
        return quizAttemptRepository.findTopByUserIdAndQuizIdOrderBySubmittedAtDesc(user.getId(), quizId);
    }

    @Transactional(readOnly = true)
    public Map<Long, QuizAttempt> findLatestAttemptsByCourse(String email, Long courseId) {
        UserAccount user = userAccountService.findRequiredByEmail(email);
        List<QuizAttempt> attempts = quizAttemptRepository.findAllByUserIdAndQuizCourseIdOrderByQuizIdAscSubmittedAtDesc(
                user.getId(),
                courseId
        );

        Map<Long, QuizAttempt> latestAttempts = new LinkedHashMap<>();
        for (QuizAttempt attempt : attempts) {
            latestAttempts.putIfAbsent(attempt.getQuiz().getId(), attempt);
        }
        return latestAttempts;
    }

    public QuizAttempt submitQuiz(String email, Long quizId, Map<Long, Integer> answersByQuestionId) {
        UserAccount user = userAccountService.findRequiredByEmail(email);
        CourseQuiz quiz = findQuiz(quizId);
        enrollmentService.findEnrollment(email, quiz.getCourse().getId());

        if (quiz.getQuestions().isEmpty()) {
            throw new IllegalStateException("Quiz has no questions.");
        }

        int correctAnswers = 0;
        for (QuizQuestion question : quiz.getQuestions()) {
            Integer selectedOption = answersByQuestionId.get(question.getId());
            if (selectedOption != null && selectedOption == question.getCorrectOption()) {
                correctAnswers++;
            }
        }

        int totalQuestions = quiz.getQuestions().size();
        int scorePercent = Math.round((correctAnswers * 100.0f) / totalQuestions);
        boolean passed = scorePercent >= quiz.getPassingScorePercent();

        QuizAttempt attempt = new QuizAttempt(user, quiz, correctAnswers, totalQuestions, scorePercent, passed);
        return quizAttemptRepository.save(attempt);
    }
}
