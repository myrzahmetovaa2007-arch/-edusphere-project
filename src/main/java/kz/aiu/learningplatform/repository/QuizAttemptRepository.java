package kz.aiu.learningplatform.repository;

import java.util.List;
import java.util.Optional;
import kz.aiu.learningplatform.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    Optional<QuizAttempt> findTopByUserIdAndQuizIdOrderBySubmittedAtDesc(Long userId, Long quizId);

    List<QuizAttempt> findAllByUserIdAndQuizCourseIdOrderByQuizIdAscSubmittedAtDesc(Long userId, Long courseId);

    long countByQuizId(Long quizId);

    void deleteAllByQuizId(Long quizId);

    void deleteAllByQuizCourseId(Long courseId);
}
