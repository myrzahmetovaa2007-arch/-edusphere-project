package kz.aiu.learningplatform.repository;

import java.util.Optional;
import kz.aiu.learningplatform.entity.QuizQuestion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    @EntityGraph(attributePaths = {"quiz", "quiz.course"})
    Optional<QuizQuestion> findWithQuizById(Long id);

    void deleteAllByQuizId(Long quizId);

    void deleteAllByQuizCourseId(Long courseId);
}
